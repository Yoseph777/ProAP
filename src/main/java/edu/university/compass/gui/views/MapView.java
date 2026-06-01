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

    // Map configuration constants — AASTU Campus
    // Addis Ababa Science and Technology University
    // Kilinto, Akaki-Kality, Addis Ababa, Ethiopia
    public static final double DEFAULT_LATITUDE = 8.8872;
    public static final double DEFAULT_LONGITUDE = 38.8096;
    public static final int DEFAULT_ZOOM = 16;

    // Zone marker colors for AASTU campus
    public static final String COLOR_ENGINEERING = "#4CAF50";       // Green
    public static final String COLOR_NATURAL_SCIENCES = "#FF9800";  // Orange
    public static final String COLOR_SOCIAL_SCIENCES = "#9C27B0";   // Purple
    public static final String COLOR_RESIDENTIAL = "#795548";       // Brown
    public static final String COLOR_ADMIN = "#2196F3";              // Blue
    public static final String COLOR_RESEARCH = "#E91E63";           // Pink
    public static final String COLOR_LIBRARY = "#00BCD4";           // Cyan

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
