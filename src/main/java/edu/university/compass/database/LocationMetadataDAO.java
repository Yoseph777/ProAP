// Location Metadata DAO
package edu.university.compass.database;

import java.sql.*;

public class LocationMetadataDAO {
    private static final String DB_URL = "jdbc:sqlite:compass.db";

    public String getGeoJsonForBuilding(String buildingCode) {
        String sql = "SELECT geo_json FROM location_metadata WHERE building_code = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("geo_json");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateMapTilePosition(String buildingCode, int tileX, int tileY, int zoom) {
        String sql = """
            INSERT OR REPLACE INTO location_metadata
            (building_code, map_tile_x, map_tile_y, zoom_level)
            VALUES (?, ?, ?, ?)
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buildingCode);
            pstmt.setInt(2, tileX);
            pstmt.setInt(3, tileY);
            pstmt.setInt(4, zoom);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}