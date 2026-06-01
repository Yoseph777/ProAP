package edu.university.compass.database;

import edu.university.compass.models.Complaint;
import edu.university.compass.models.DormLocation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DormInventoryDAO {
    private static final String DB_URL = "jdbc:sqlite:compass.db";

    public DormInventoryDAO() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS dormitories (
                    building_code TEXT PRIMARY KEY,
                    building_name TEXT NOT NULL,
                    latitude REAL NOT NULL,
                    longitude REAL NOT NULL,
                    total_rooms INTEGER DEFAULT 0,
                    available_rooms INTEGER DEFAULT 0,
                    facilities TEXT,
                    campus_zone TEXT CHECK(campus_zone IN (
                        'engineering', 'natural_sciences', 'social_sciences',
                        'residential', 'admin', 'research_coe', 'library'
                    )),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS room_inventory (
                    room_id TEXT PRIMARY KEY,
                    building_code TEXT NOT NULL,
                    room_number TEXT NOT NULL,
                    floor INTEGER,
                    room_type TEXT CHECK(room_type IN ('single', 'double', 'triple', 'suite', 'lab', 'office', 'lecture_hall')),
                    occupancy_status TEXT DEFAULT 'VACANT'
                        CHECK(occupancy_status IN ('OCCUPIED', 'VACANT', 'MAINTENANCE')),
                    last_inspected DATE,
                    FOREIGN KEY (building_code) REFERENCES dormitories(building_code)
                        ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS location_metadata (
                    building_code TEXT PRIMARY KEY,
                    geo_json TEXT,
                    map_tile_x INTEGER,
                    map_tile_y INTEGER,
                    zoom_level INTEGER DEFAULT 16,
                    pin_color TEXT DEFAULT '#2196F3',
                    FOREIGN KEY (building_code) REFERENCES dormitories(building_code)
                        ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS complaints (
                    id TEXT PRIMARY KEY,
                    dormitory_code TEXT NOT NULL,
                    room_number TEXT NOT NULL,
                    category TEXT NOT NULL,
                    description TEXT NOT NULL,
                    severity TEXT DEFAULT 'low' CHECK(severity IN ('low', 'medium', 'high')),
                    status TEXT DEFAULT 'SUBMITTED'
                        CHECK(status IN ('SUBMITTED', 'IN_PROGRESS', 'RESOLVED', 'REJECTED')),
                    photo_path TEXT,
                    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    resolved_at TIMESTAMP,
                    assigned_to TEXT,
                    FOREIGN KEY (dormitory_code) REFERENCES dormitories(building_code)
                )
            """);

            // Create indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_dorm_name ON dormitories(building_name)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_dorm_zone ON dormitories(campus_zone)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_complaint_status ON complaints(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_complaint_dorm ON complaints(dormitory_code)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_room_building ON room_inventory(building_code)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_room_status ON room_inventory(occupancy_status)");

        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    // ========== Dormitory Operations ==========

    public List<DormLocation> getAllDormLocations() {
        List<DormLocation> locations = new ArrayList<>();
        String sql = "SELECT * FROM dormitories";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DormLocation dorm = new DormLocation(
                        rs.getString("building_code"),
                        rs.getString("building_name"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude"),
                        rs.getInt("total_rooms"),
                        rs.getInt("available_rooms"),
                        rs.getString("facilities"),
                        rs.getString("campus_zone")
                );
                locations.add(dorm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }

    public DormLocation getDormByCode(String buildingCode) {
        String sql = "SELECT * FROM dormitories WHERE building_code = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new DormLocation(
                        rs.getString("building_code"),
                        rs.getString("building_name"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude"),
                        rs.getInt("total_rooms"),
                        rs.getInt("available_rooms"),
                        rs.getString("facilities"),
                        rs.getString("campus_zone")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getBuildingNameByCode(String buildingCode) {
        String sql = "SELECT building_name FROM dormitories WHERE building_code = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("building_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateRoomAvailability(String buildingCode, int change) {
        String sql = """
            UPDATE dormitories SET available_rooms = available_rooms + ?,
            updated_at = CURRENT_TIMESTAMP
            WHERE building_code = ?
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, change);
            pstmt.setString(2, buildingCode);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Get room inventory for a specific building.
     * Returns a list of maps, each representing a room with its details.
     */
    public List<Map<String, Object>> getRoomInventory(String buildingCode) {
        List<Map<String, Object>> rooms = new ArrayList<>();
        String sql = "SELECT * FROM room_inventory WHERE building_code = ? ORDER BY floor, room_number";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> room = new java.util.HashMap<>();
                room.put("roomId", rs.getString("room_id"));
                room.put("buildingCode", rs.getString("building_code"));
                room.put("roomNumber", rs.getString("room_number"));
                room.put("floor", rs.getInt("floor"));
                room.put("roomType", rs.getString("room_type"));
                room.put("occupancyStatus", rs.getString("occupancy_status"));
                room.put("lastInspected", rs.getDate("last_inspected"));
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    // ========== Complaint Operations ==========

    public boolean insertComplaint(Complaint complaint) {
        String sql = """
            INSERT INTO complaints (id, dormitory_code, room_number, category,
                description, severity, status, photo_path, submitted_at, assigned_to)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, complaint.getId());
            pstmt.setString(2, complaint.getDormitoryCode());
            pstmt.setString(3, complaint.getRoomNumber());
            pstmt.setString(4, complaint.getCategory());
            pstmt.setString(5, complaint.getDescription());
            pstmt.setString(6, complaint.getSeverity() != null ? complaint.getSeverity() : "low");
            pstmt.setString(7, complaint.getStatus() != null ? complaint.getStatus() : "SUBMITTED");
            pstmt.setString(8, complaint.getPhotoPath());
            pstmt.setString(9, complaint.getSubmittedAt() != null
                    ? complaint.getSubmittedAt().toString() : LocalDateTime.now().toString());
            pstmt.setString(10, complaint.getAssignedTo());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String sql = """
            SELECT c.*, d.building_name FROM complaints c
            LEFT JOIN dormitories d ON c.dormitory_code = d.building_code
            ORDER BY c.submitted_at DESC
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Complaint c = mapResultSetToComplaint(rs);
                c.setDormName(rs.getString("building_name"));
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public Complaint getComplaintById(String id) {
        String sql = """
            SELECT c.*, d.building_name FROM complaints c
            LEFT JOIN dormitories d ON c.dormitory_code = d.building_code
            WHERE c.id = ?
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Complaint c = mapResultSetToComplaint(rs);
                c.setDormName(rs.getString("building_name"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateComplaintStatus(String id, String newStatus) {
        String sql;
        if ("RESOLVED".equals(newStatus)) {
            sql = "UPDATE complaints SET status = ?, resolved_at = CURRENT_TIMESTAMP WHERE id = ?";
        } else {
            sql = "UPDATE complaints SET status = ? WHERE id = ?";
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateComplaintPhoto(String id, String photoPath) {
        String sql = "UPDATE complaints SET photo_path = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, photoPath);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteComplaint(String id) {
        String sql = "DELETE FROM complaints WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Complaint> getComplaintsByDormitory(String buildingCode) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = """
            SELECT c.*, d.building_name FROM complaints c
            LEFT JOIN dormitories d ON c.dormitory_code = d.building_code
            WHERE c.dormitory_code = ?
            ORDER BY c.submitted_at DESC
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Complaint c = mapResultSetToComplaint(rs);
                c.setDormName(rs.getString("building_name"));
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public List<Complaint> getComplaintsByStatus(String status) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = """
            SELECT c.*, d.building_name FROM complaints c
            LEFT JOIN dormitories d ON c.dormitory_code = d.building_code
            WHERE c.status = ?
            ORDER BY c.submitted_at DESC
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Complaint c = mapResultSetToComplaint(rs);
                c.setDormName(rs.getString("building_name"));
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setId(rs.getString("id"));
        c.setDormitoryCode(rs.getString("dormitory_code"));
        c.setRoomNumber(rs.getString("room_number"));
        c.setCategory(rs.getString("category"));
        c.setDescription(rs.getString("description"));
        c.setSeverity(rs.getString("severity"));
        c.setStatus(rs.getString("status"));
        c.setPhotoPath(rs.getString("photo_path"));

        String submittedAtStr = rs.getString("submitted_at");
        if (submittedAtStr != null && !submittedAtStr.isEmpty()) {
            try {
                c.setSubmittedAt(LocalDateTime.parse(submittedAtStr,
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                c.setSubmittedAt(LocalDateTime.parse(submittedAtStr));
            }
        }

        c.setAssignedTo(rs.getString("assigned_to"));
        return c;
    }
}
