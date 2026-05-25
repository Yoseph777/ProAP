package edu.university.compass.gui.views;

import edu.university.compass.gui.controllers.MapController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

/**
 * View class for the Map tab.
 * Contains configuration and pre-loading logic for the map view.
 */
public class MapView {

    private final Parent root;
    private final MapController controller;

    // Map configuration constants
    public static final double DEFAULT_LATITUDE = 40.7128;
    public static final double DEFAULT_LONGITUDE = -74.0060;
    public static final int DEFAULT_ZOOM = 15;

    // Dormitory marker colors
    public static final String COLOR_LOW_OCCUPANCY = "#4CAF50";   // Green
    public static final String COLOR_MEDIUM_OCCUPANCY = "#FF9800"; // Orange
    public static final String COLOR_HIGH_OCCUPANCY = "#f44336";   // Red

    public MapView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/MapView.fxml")
        );
        this.root = loader.load();
        this.controller = loader.getController();
    }

    public Parent getRoot() {
        return root;
    }

    public MapController getController() {
        return controller;
    }

    /**
     * Refresh the map data (called when tab is selected)
     */
    public void refresh() {
        if (controller != null) {
            controller.refreshMap();
        }
    }
}