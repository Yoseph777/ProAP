package edu.university.compass.gui.views;

import edu.university.compass.gui.controllers.StatusController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

/**
 * View class for the Status tracking tab.
 * Manages complaint list display and filtering configuration.
 */
public class StatusView {

    private final Parent root;
    private final StatusController controller;

    // Status configuration
    public static final String[] STATUS_FILTERS = {
            "All",
            "SUBMITTED",
            "IN_PROGRESS",
            "RESOLVED",
            "REJECTED"
    };

    // Table column widths
    public static final double COL_ID_WIDTH = 100;
    public static final double COL_DORM_WIDTH = 150;
    public static final double COL_ROOM_WIDTH = 80;
    public static final double COL_CATEGORY_WIDTH = 120;
    public static final double COL_STATUS_WIDTH = 120;
    public static final double COL_DATE_WIDTH = 160;
    public static final double COL_ACTIONS_WIDTH = 100;

    public StatusView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/StatusView.fxml")
        );
        this.root = loader.load();
        this.controller = loader.getController();
    }

    public Parent getRoot() {
        return root;
    }

    public StatusController getController() {
        return controller;
    }

    /**
     * Force refresh the complaint list
     */
    public void refreshData() {
        if (controller != null) {
            // Trigger data refresh in controller
        }
    }
}