package edu.university.compass.gui.controllers;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.database.LocationMetadataDAO;
import edu.university.compass.models.DormLocation;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;
import java.util.stream.Collectors;

public class MapController {

    @FXML private Canvas mapCanvas;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private ListView<String> dormListView;
    @FXML private Label tooltipLabel;

    private GraphicsContext gc;
    private Image campusMapImage;
    private List<DormLocation> dormLocations;
    private List<DormLocation> filteredLocations;

    // Coordinates mapping (lat/lon -> canvas x/y)
    private double scaleX, scaleY, offsetX, offsetY;

    // Zone color mapping for AASTU campus
    private static final String ZONE_ENGINEERING = "engineering";
    private static final String ZONE_NATURAL_SCIENCES = "natural_sciences";
    private static final String ZONE_SOCIAL_SCIENCES = "social_sciences";
    private static final String ZONE_RESIDENTIAL = "residential";
    private static final String ZONE_ADMIN = "admin";
    private static final String ZONE_RESEARCH = "research_coe";
    private static final String ZONE_LIBRARY = "library";

    @FXML
    public void initialize() {
        gc = mapCanvas.getGraphicsContext2D();

        // Try to load campus map image; if not found, draw blank background
        try {
            campusMapImage = new Image("/images/campus_map.png");
        } catch (Exception e) {
            campusMapImage = null;
        }

        // Setup canvas click handler
        mapCanvas.setOnMouseClicked(this::handleCanvasClick);
        mapCanvas.setOnMouseMoved(this::handleMouseMove);

        // Load data
        loadDormData();
        drawMap();

        // Listen to filter changes
        filterComboBox.setOnAction(e -> applyFilter());
    }

    private void loadDormData() {
        DormInventoryDAO inventoryDAO = new DormInventoryDAO();
        dormLocations = inventoryDAO.getAllDormLocations();
        filteredLocations = dormLocations;

        // Populate list view
        dormListView.getItems().setAll(
                dormLocations.stream()
                        .map(d -> d.getBuildingName() + " [" + d.getBuildingCode() + "] ("
                                + d.getAvailableRooms()
                                + "/" + d.getTotalRooms() + " available)")
                        .collect(Collectors.toList())
        );

        calculateMapTransforms();
    }

    private void calculateMapTransforms() {
        if (dormLocations.isEmpty()) return;

        double minLat = dormLocations.stream().mapToDouble(DormLocation::getLatitude).min().orElse(0);
        double maxLat = dormLocations.stream().mapToDouble(DormLocation::getLatitude).max().orElse(1);
        double minLon = dormLocations.stream().mapToDouble(DormLocation::getLongitude).min().orElse(0);
        double maxLon = dormLocations.stream().mapToDouble(DormLocation::getLongitude).max().orElse(1);

        double padding = 40;
        scaleX = (mapCanvas.getWidth() - 2 * padding) / (maxLon - minLon);
        scaleY = (mapCanvas.getHeight() - 2 * padding) / (maxLat - minLat);
        offsetX = padding - minLon * scaleX;
        offsetY = mapCanvas.getHeight() - padding + minLat * scaleY;
    }

    private void drawMap() {
        gc.clearRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());

        // Draw the campus map as background if available
        if (campusMapImage != null && !campusMapImage.isError()) {
            gc.drawImage(campusMapImage, 0, 0,
                    mapCanvas.getWidth(), mapCanvas.getHeight());
        } else {
            // Draw a subtle background for AASTU campus
            gc.setFill(Color.web("#E8F5E9"));
            gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());

            // Draw campus boundary outline
            gc.setStroke(Color.web("#BDBDBD"));
            gc.setLineWidth(1);
            gc.strokeRect(20, 20, mapCanvas.getWidth() - 40, mapCanvas.getHeight() - 40);

            // Campus label
            gc.setFill(Color.web("#757575"));
            gc.setFont(Font.font("Arial", 14));
            gc.fillText("AASTU Campus - Kilinto, Addis Ababa", 30, 40);
        }

        // Draw each building as an interactive marker
        for (DormLocation dorm : filteredLocations) {
            drawDormMarker(dorm);
        }
    }

    private Color getZoneColor(String campusZone) {
        if (campusZone == null) return Color.GRAY;
        return switch (campusZone) {
            case ZONE_ENGINEERING -> Color.web("#4CAF50");       // Green
            case ZONE_NATURAL_SCIENCES -> Color.web("#FF9800"); // Orange
            case ZONE_SOCIAL_SCIENCES -> Color.web("#9C27B0");  // Purple
            case ZONE_RESIDENTIAL -> Color.web("#795548");       // Brown
            case ZONE_ADMIN -> Color.web("#2196F3");             // Blue
            case ZONE_RESEARCH -> Color.web("#E91E63");          // Pink
            case ZONE_LIBRARY -> Color.web("#00BCD4");           // Cyan
            default -> Color.GRAY;
        };
    }

    private void drawDormMarker(DormLocation dorm) {
        double x = dorm.getLongitude() * scaleX + offsetX;
        double y = -dorm.getLatitude() * scaleY + offsetY;

        Color markerColor = getZoneColor(dorm.getCampusZone());

        // Draw pin shape
        gc.setFill(markerColor);
        gc.fillOval(x - 8, y - 22, 16, 16);

        // Draw pin point
        gc.fillPolygon(
                new double[]{x - 6, x, x + 6},
                new double[]{y - 8, y, y - 8},
                3
        );

        // Draw white inner circle
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 4, y - 18, 8, 8);

        // Draw building code label
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial Bold", 9));
        gc.fillText(dorm.getBuildingCode(), x - 14, y + 16);
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredLocations = dormLocations;
        } else {
            filteredLocations = dormLocations.stream()
                    .filter(d -> d.getBuildingName().toLowerCase().contains(query)
                            || d.getBuildingCode().toLowerCase().contains(query)
                            || d.getCampusZone().toLowerCase().contains(query))
                    .collect(Collectors.toList());
        }
        applyFilter();
    }

    private void applyFilter() {
        String campus = filterComboBox.getValue();
        if (campus != null && !"All".equals(campus)) {
            // Map display names to zone values for proper filtering
            String zoneValue = mapDisplayToZone(campus);
            if (zoneValue != null) {
                filteredLocations = filteredLocations.stream()
                        .filter(d -> zoneValue.equals(d.getCampusZone()))
                        .collect(Collectors.toList());
            }
        }
        drawMap();
        updateListView();
    }

    private String mapDisplayToZone(String displayName) {
        return switch (displayName) {
            case "Engineering Campus" -> ZONE_ENGINEERING;
            case "Natural Sciences Campus" -> ZONE_NATURAL_SCIENCES;
            case "Social Sciences Campus" -> ZONE_SOCIAL_SCIENCES;
            case "Residential Area" -> ZONE_RESIDENTIAL;
            case "Administration" -> ZONE_ADMIN;
            case "Research Centers" -> ZONE_RESEARCH;
            case "Library" -> ZONE_LIBRARY;
            default -> null;
        };
    }

    private void updateListView() {
        dormListView.getItems().setAll(
                filteredLocations.stream()
                        .map(d -> d.getBuildingName() + " [" + d.getBuildingCode() + "] ("
                                + d.getAvailableRooms()
                                + "/" + d.getTotalRooms() + " available)")
                        .collect(Collectors.toList())
        );
    }

    private void handleCanvasClick(MouseEvent event) {
        double clickX = event.getX();
        double clickY = event.getY();

        for (DormLocation dorm : filteredLocations) {
            double dx = dorm.getLongitude() * scaleX + offsetX;
            double dy = -dorm.getLatitude() * scaleY + offsetY;

            if (Math.hypot(clickX - dx, clickY - dy) < 12) {
                showDormInfo(dorm);
                return;
            }
        }
    }

    private void handleMouseMove(MouseEvent event) {
        // Show tooltip on hover
        for (DormLocation dorm : filteredLocations) {
            double dx = dorm.getLongitude() * scaleX + offsetX;
            double dy = -dorm.getLatitude() * scaleY + offsetY;

            if (Math.hypot(event.getX() - dx, event.getY() - dy) < 12) {
                tooltipLabel.setText(dorm.getBuildingName()
                        + "\nAvailable: " + dorm.getAvailableRooms()
                        + "/" + dorm.getTotalRooms()
                        + "\nZone: " + dorm.getCampusZone());
                tooltipLabel.setVisible(true);
                tooltipLabel.setLayoutX(event.getX() + 15);
                tooltipLabel.setLayoutY(event.getY() - 10);
                return;
            }
        }
        tooltipLabel.setVisible(false);
    }

    private void showDormInfo(DormLocation dorm) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Building Information");
        alert.setHeaderText(dorm.getBuildingName() + " [" + dorm.getBuildingCode() + "]");
        String facilities = dorm.getFacilities();
        alert.setContentText(
                "Campus Zone: " + formatZoneName(dorm.getCampusZone()) + "\n" +
                        "Total Rooms: " + dorm.getTotalRooms() + "\n" +
                        "Available: " + dorm.getAvailableRooms() + "\n" +
                        "Facilities: " + (facilities != null && !facilities.isEmpty() ? facilities : "N/A")
        );
        alert.showAndWait();
    }

    private String formatZoneName(String zone) {
        if (zone == null) return "N/A";
        return switch (zone) {
            case "engineering" -> "College of Engineering";
            case "natural_sciences" -> "College of Natural & Applied Sciences";
            case "social_sciences" -> "College of Social Sciences & Humanities";
            case "residential" -> "Residential Area";
            case "admin" -> "Administration";
            case "research_coe" -> "Center of Excellence";
            case "library" -> "Library";
            default -> zone;
        };
    }

    @FXML
    private void handleNavigate() {
        String selected = dormListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // Trigger navigation feature (opens map with route)
            System.out.println("Navigating to: " + selected);
        }
    }

    @FXML
    private void handleViewRooms() {
        // Show room-level details from database
    }

    public void refreshMap() {
        loadDormData();
        drawMap();
    }
}
