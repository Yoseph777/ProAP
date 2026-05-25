package edu.university.compass.database;

import edu.university.compass.models.DormLocation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
                    campus_zone TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS room_inventory (
                    room_id TEXT PRIMARY KEY,
                    building_code TEXT,
                    room_number TEXT NOT NULL,
                    floor INTEGER,
                    room_type TEXT,
                    occupancy_status TEXT DEFAULT 'VACANT',
                    last_inspected DATE,
                    FOREIGN KEY (building_code) REFERENCES dormitories(building_code)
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
                )
            """);

        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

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
                        rs.getInt("available_rooms")
                );
                locations.add(dorm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }

    public void updateRoomAvailability(String buildingCode, int change) {
        String sql = """
            UPDATE dormitories SET available_rooms = available_rooms + ?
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
}