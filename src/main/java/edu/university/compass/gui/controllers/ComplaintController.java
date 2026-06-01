package edu.university.compass.gui.controllers;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.fileprocessing.PhotoUploadHandler;
import edu.university.compass.network.ReportService;
import edu.university.compass.models.Complaint;
import edu.university.compass.models.DormLocation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.UUID;

public class ComplaintController {

    @FXML private ComboBox<DormLocation> dormComboBox;
    @FXML private TextField roomField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private RadioButton lowRadio, mediumRadio, highRadio;
    @FXML private TextArea descriptionArea;
    @FXML private ImageView photoPreview;
    @FXML private Label photoName;
    @FXML private Label statusLabel;

    private File selectedPhotoFile;
    private PhotoUploadHandler photoHandler = new PhotoUploadHandler();
    private ReportService reportService = new ReportService();
    private DormInventoryDAO dormDAO = new DormInventoryDAO();

    @FXML
    public void initialize() {
        // Load dorm list from database dynamically
        loadDormsFromDatabase();
    }

    private void loadDormsFromDatabase() {
        List<DormLocation> dorms = dormDAO.getAllDormLocations();
        ObservableList<DormLocation> dormList = FXCollections.observableArrayList(dorms);

        // Set custom cell factory to show building name and code
        dormComboBox.setItems(dormList);
        dormComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(DormLocation dorm, boolean empty) {
                super.updateItem(dorm, empty);
                if (empty || dorm == null) {
                    setText(null);
                } else {
                    setText(dorm.getBuildingName() + " [" + dorm.getBuildingCode() + "]");
                }
            }
        });
        dormComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DormLocation dorm, boolean empty) {
                super.updateItem(dorm, empty);
                if (empty || dorm == null) {
                    setText(null);
                } else {
                    setText(dorm.getBuildingName() + " [" + dorm.getBuildingCode() + "]");
                }
            }
        });
    }

    @FXML
    private void handlePhotoUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Photo of Issue");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        selectedPhotoFile = fileChooser.showOpenDialog(
                photoPreview.getScene().getWindow()
        );

        if (selectedPhotoFile != null) {
            photoPreview.setImage(new Image(selectedPhotoFile.toURI().toString()));
            photoPreview.setVisible(true);
            photoName.setText(selectedPhotoFile.getName());
            photoName.setVisible(true);
        }
    }

    @FXML
    private void handleSubmit() {
        // Validate form
        if (!validateForm()) return;

        String complaintId = "CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        DormLocation selectedDorm = dormComboBox.getValue();
        String severity = getSelectedSeverity();

        Complaint complaint = new Complaint(
                complaintId,
                selectedDorm.getBuildingCode(),
                roomField.getText(),
                categoryComboBox.getValue(),
                descriptionArea.getText(),
                severity
        );
        // Set dorm name for display purposes
        complaint.setDormName(selectedDorm.getBuildingName());

        // Persist complaint to local SQLite database
        boolean dbSuccess = dormDAO.insertComplaint(complaint);

        // Upload photo in background thread
        if (selectedPhotoFile != null) {
            photoHandler.uploadPhoto(complaintId, selectedPhotoFile, complaint);
            // Update photo path in DB
            if (complaint.getPhotoPath() != null && !complaint.getPhotoPath().isEmpty()) {
                dormDAO.updateComplaintPhoto(complaintId, complaint.getPhotoPath());
            }
        }

        // Also submit complaint via network service (server sync)
        boolean netSuccess = reportService.submitComplaint(complaint);

        if (dbSuccess) {
            if (netSuccess) {
                showStatus("✅ Complaint submitted & synced! ID: " + complaintId, "success");
            } else {
                showStatus("✅ Complaint saved locally! ID: " + complaintId + " (will sync when online)", "success");
            }
            handleClear();
        } else {
            showStatus("❌ Submission failed. Please try again.", "error");
        }
    }

    private boolean validateForm() {
        if (dormComboBox.getValue() == null) {
            showStatus("⚠ Please select a building/dormitory.", "warning");
            return false;
        }
        if (roomField.getText().trim().isEmpty()) {
            showStatus("⚠ Please enter room number.", "warning");
            return false;
        }
        if (categoryComboBox.getValue() == null) {
            showStatus("⚠ Please select a category.", "warning");
            return false;
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            showStatus("⚠ Please describe the issue.", "warning");
            return false;
        }
        return true;
    }

    private String getSelectedSeverity() {
        if (highRadio != null && highRadio.isSelected()) return "high";
        if (mediumRadio != null && mediumRadio.isSelected()) return "medium";
        return "low";
    }

    @FXML
    private void handleSaveDraft() {
        // Save draft complaint to local SQLite with SUBMITTED status
        if (dormComboBox.getValue() == null && roomField.getText().trim().isEmpty()
                && descriptionArea.getText().trim().isEmpty()) {
            showStatus("⚠ Nothing to save.", "warning");
            return;
        }

        String complaintId = "DRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        DormLocation selectedDorm = dormComboBox.getValue();
        String severity = getSelectedSeverity();

        Complaint draft = new Complaint(
                complaintId,
                selectedDorm != null ? selectedDorm.getBuildingCode() : "",
                roomField.getText(),
                categoryComboBox.getValue() != null ? categoryComboBox.getValue() : "",
                descriptionArea.getText(),
                severity
        );
        if (selectedDorm != null) {
            draft.setDormName(selectedDorm.getBuildingName());
        }

        boolean success = dormDAO.insertComplaint(draft);

        if (success) {
            showStatus("💾 Draft saved locally! ID: " + complaintId, "info");
        } else {
            showStatus("❌ Failed to save draft.", "error");
        }
    }

    @FXML
    private void handleClear() {
        dormComboBox.setValue(null);
        roomField.clear();
        categoryComboBox.setValue(null);
        descriptionArea.clear();
        if (lowRadio != null) lowRadio.setSelected(true);
        photoPreview.setVisible(false);
        photoName.setVisible(false);
        selectedPhotoFile = null;
        statusLabel.setVisible(false);
    }

    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().setAll("status-message", "status-" + type);
        statusLabel.setVisible(true);
    }
}
