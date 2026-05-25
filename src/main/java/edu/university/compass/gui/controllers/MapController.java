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

    @FXML
    public void initialize() {
        gc = mapCanvas.getGraphicsContext2D();
        campusMapImage = new Image("/images/campus_map.png");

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
                        .map(d -> d.getBuildingName() + " (" + d.getAvailableRooms()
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

        // Draw the campus map as background
        gc.drawImage(campusMapImage, 0, 0,
                mapCanvas.getWidth(), mapCanvas.getHeight());

        // Draw each dormitory as an interactive marker
        for (DormLocation dorm : filteredLocations) {
            drawDormMarker(dorm);
        }
    }

    private void drawDormMarker(DormLocation dorm) {
        double x = dorm.getLongitude() * scaleX + offsetX;
        double y = -dorm.getLatitude() * scaleY + offsetY;

        // Color based on availability (guard against division by zero)
        int total = dorm.getTotalRooms();
        double occupancyRate = total > 0
                ? 1.0 - (double) dorm.getAvailableRooms() / total
                : 0.0;
        Color markerColor;
        if (occupancyRate < 0.5) {
            markerColor = Color.GREEN;
        } else if (occupancyRate < 0.8) {
            markerColor = Color.ORANGE;
        } else {
            markerColor = Color.RED;
        }

        // Draw pin shape
        gc.setFill(markerColor);
        gc.fillOval(x - 8, y - 22, 16, 16);
        gc.fillPolygon(
                new double[]{x - 6, x, x + 6},
                new double[]{y - 8, y, y - 8},
                3
        );

        // Draw building code label
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial Bold", 10));
        gc.fillText(dorm.getBuildingCode(), x - 12, y + 18);

        // Store x,y on the model for hit detection
        // (simplified - in real code use a map or property)
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredLocations = dormLocations;
        } else {
            filteredLocations = dormLocations.stream()
                    .filter(d -> d.getBuildingName().toLowerCase().contains(query)
                            || d.getBuildingCode().toLowerCase().contains(query))
                    .collect(Collectors.toList());
        }
        applyFilter();
    }

    private void applyFilter() {
        String campus = filterComboBox.getValue();
        if (campus != null && !"All".equals(campus)) {
            // Filter by campus region (simplified)
            filteredLocations = filteredLocations.stream()
                    .filter(d -> d.getBuildingName().contains(campus))
                    .collect(Collectors.toList());
        }
        drawMap();
        updateListView();
    }

    private void updateListView() {
        dormListView.getItems().setAll(
                filteredLocations.stream()
                        .map(d -> d.getBuildingName() + " (" + d.getAvailableRooms()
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
                        + "/" + dorm.getTotalRooms());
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
        alert.setTitle("Dormitory Information");
        alert.setHeaderText(dorm.getBuildingName() + " [" + dorm.getBuildingCode() + "]");
        String facilities = dorm.getFacilities();
        alert.setContentText(
                "Total Rooms: " + dorm.getTotalRooms() + "\n" +
                        "Available: " + dorm.getAvailableRooms() + "\n" +
                        "Facilities: " + (facilities != null && !facilities.isEmpty() ? facilities : "N/A")
        );
        alert.showAndWait();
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