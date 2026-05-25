// Dormitory location model for map visualization
package edu.university.compass.models;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;

public class DormLocation {
    private String buildingCode;
    private String buildingName;
    private double latitude;
    private double longitude;
    private int totalRooms;
    private int availableRooms;
    private String facilities;
    private String campusZone;

    public DormLocation() {
        // No-arg constructor for Spring/Jackson deserialization
    }

    public DormLocation(String buildingCode, String buildingName,
                        double latitude, double longitude,
                        int totalRooms, int availableRooms) {
        this.buildingCode = buildingCode;
        this.buildingName = buildingName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
        this.facilities = "";
        this.campusZone = "";
    }

    public DormLocation(String buildingCode, String buildingName,
                        double latitude, double longitude,
                        int totalRooms, int availableRooms,
                        String facilities, String campusZone) {
        this.buildingCode = buildingCode;
        this.buildingName = buildingName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
        this.facilities = facilities;
        this.campusZone = campusZone;
    }

    // Getters and setters
    public String getBuildingCode() { return buildingCode; }
    public String getBuildingName() { return buildingName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getTotalRooms() { return totalRooms; }
    public int getAvailableRooms() { return availableRooms; }
    public String getFacilities() { return facilities != null ? facilities : ""; }
    public String getCampusZone() { return campusZone != null ? campusZone : ""; }

    public void setBuildingCode(String buildingCode) { this.buildingCode = buildingCode; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }
    public void setAvailableRooms(int availableRooms) { this.availableRooms = availableRooms; }
    public void setFacilities(String facilities) { this.facilities = facilities; }
    public void setCampusZone(String campusZone) { this.campusZone = campusZone; }
}