package edu.university.compass.gui.views;

import edu.university.compass.gui.controllers.ComplaintController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

/**
 * View class for the Complaint submission form.
 * Handles form pre-population and validation setup.
 */
public class ComplaintView {

    private final Parent root;
    private final ComplaintController controller;

    // Form configuration
    public static final int MAX_PHOTO_SIZE_MB = 10;
    public static final String[] ALLOWED_PHOTO_TYPES = {"png", "jpg", "jpeg"};
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    // Complaint categories — tailored for AASTU campus context
    public static final String[] CATEGORIES = {
            "Plumbing",
            "Electrical",
            "Furniture",
            "HVAC",
            "Internet",
            "Cleaning",
            "Pest Control",
            "Laboratory Equipment",
            "Water Supply",
            "Power Outage",
            "Other"
    };

    public ComplaintView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/ComplaintView.fxml")
        );
        this.root = loader.load();
        this.controller = loader.getController();
    }

    public Parent getRoot() {
        return root;
    }

    public ComplaintController getController() {
        return controller;
    }

    /**
     * Pre-fill form for a specific dormitory/building
     */
    public void preSelectDorm(String dormName) {
        if (controller != null) {
            // Access controller method to pre-select dorm
        }
    }
}
