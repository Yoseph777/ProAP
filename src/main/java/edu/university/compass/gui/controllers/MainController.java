package edu.university.compass.gui.controllers;

import edu.university.compass.multithreading.BackgroundSyncService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private BorderPane rootPane;
    @FXML private TabPane mainTabPane;
    @FXML private Label connectionStatus;
    @FXML private Label lastSyncLabel;
    @FXML private Label syncIndicator;
    @FXML private ProgressIndicator syncProgress;
    @FXML private Label userInfo;
    @FXML private ImageView logoImage;

    private BackgroundSyncService syncService;
    private MapController mapController;
    private ComplaintController complaintController;

    @FXML
    public void initialize() {
        // Initialize background sync service
        syncService = new BackgroundSyncService();
        syncService.setStatusListener(new BackgroundSyncService.StatusUpdateListener() {
            @Override
            public void onSyncComplete(int updatedCount) {
                Platform.runLater(() -> {
                    syncIndicator.setText("✅ Synced " + updatedCount + " records");
                    lastSyncLabel.setText("Last sync: " +
                            LocalDateTime.now().format(
                                    DateTimeFormatter.ofPattern("HH:mm:ss")));
                    syncProgress.setVisible(false);
                    connectionStatus.setText("🟢 Connected");
                });
            }

            @Override
            public void onSyncError(String error) {
                Platform.runLater(() -> {
                    syncIndicator.setText("⚠ Sync error");
                    syncProgress.setVisible(false);
                    connectionStatus.setText("🔴 Offline");
                });
            }
        });

        // Start periodic sync every 30 seconds
        syncService.startPeriodicSync(30);

        // Listen for tab changes to refresh data
        mainTabPane.getSelectionModel().selectedIndexProperty().addListener(
                (obs, oldTab, newTab) -> handleTabSwitch(newTab.intValue())
        );

        // Initial sync animation
        syncProgress.setVisible(true);
        syncIndicator.setText("🔄 Initializing sync...");
    }

    private void handleTabSwitch(int tabIndex) {
        switch (tabIndex) {
            case 0: // Map tab
                if (mapController != null) {
                    mapController.refreshMap();
                }
                break;
            case 1: // Complaint tab
                // Reset form or load drafts
                break;
            case 2: // Status tab
                // Refresh status list
                break;
        }
    }

    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Reports");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
                new FileChooser.ExtensionFilter("HTML Files", "*.html"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        fileChooser.setInitialFileName("compass_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        File file = fileChooser.showSaveDialog(rootPane.getScene().getWindow());
        if (file != null) {
            // Trigger report generation
            System.out.println("Exporting to: " + file.getAbsolutePath());
        }
    }

    @FXML
    private void handleExit() {
        syncService.stopSync();
        Platform.exit();
        System.exit(0);
    }

    @FXML
    private void handleRefreshMap() {
        if (mapController != null) {
            mapController.refreshMap();
            syncIndicator.setText("🔄 Map refreshed");
        }
    }

    @FXML
    private void handleToggleTheme() {
        Scene scene = rootPane.getScene();
        if (scene.getStylesheets().isEmpty()) {
            scene.getStylesheets().add(
                    getClass().getResource("/styles/compass.css").toExternalForm()
            );
        } else {
            scene.getStylesheets().clear();
            // Could toggle between light/dark themes
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About AASTU COMPASS");
        alert.setHeaderText("AASTU COMPASS v1.0");
        alert.setContentText("""
            AASTU COMPASS - Complaint, Pathway, And Support Services

            A comprehensive campus facility management system for
            Addis Ababa Science & Technology University.

            Campus Zones:
            • College of Engineering
            • College of Natural Sciences
            • College of Social Sciences
            • Residential Area
            • Administration
            • Research Centers of Excellence
            • Library

            Features:
            • Interactive Campus Map with Building Locations
            • Real-time Complaint Submission & Tracking
            • Photo Upload & Maintenance Reports
            • Background Status Synchronization
            • Zone-based Navigation & Filtering

            © 2024 AASTU COMPASS Project
            Addis Ababa Science & Technology University
            Kilinto, Akaki-Kality, Addis Ababa
            """);
        alert.showAndWait();
    }

    // Called after FXML loading to inject nested controllers
    public void setMapController(MapController controller) {
        this.mapController = controller;
    }

    public void setComplaintController(ComplaintController controller) {
        this.complaintController = controller;
    }
}