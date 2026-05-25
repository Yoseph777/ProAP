// Dormitory location model for map visualization
package edu.university.compass.models;

public class DormLocation {
    private String buildingCode;
    private String buildingName;
    private double latitude;
    private double longitude;
    private int totalRooms;
    private int availableRooms;
    private String facilities;

    public DormLocation(String buildingCode, String buildingName,
                        double latitude, double longitude,
                        int totalRooms, int availableRooms) {
        this.buildingCode = buildingCode;
        this.buildingName = buildingName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
    }

    // Getters and setters...
    public String getBuildingCode() { return buildingCode; }
    public String getBuildingName() { return buildingName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getTotalRooms() { return totalRooms; }
    public int getAvailableRooms() { return availableRooms; }
}