package edu.university.compass.gui.controllers;

import edu.university.compass.fileprocessing.PhotoUploadHandler;
import edu.university.compass.network.ReportService;
import edu.university.compass.models.Complaint;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.UUID;

public class ComplaintController {

    @FXML private ComboBox<String> dormComboBox;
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

    @FXML
    public void initialize() {
        // Load dorm list from database
        dormComboBox.getItems().addAll(
                "Anderson Hall", "Baker House", "Collins Residence",
                "Davidson Dormitory", "Edwards Hall", "Franklin House"
        );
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

        Complaint complaint = new Complaint(
                complaintId,
                dormComboBox.getValue(),
                roomField.getText(),
                categoryComboBox.getValue(),
                descriptionArea.getText()
        );

        // Upload photo in background thread
        if (selectedPhotoFile != null) {
            photoHandler.uploadPhoto(complaintId, selectedPhotoFile, complaint);
        }

        // Submit complaint via network service
        boolean success = reportService.submitComplaint(complaint);

        if (success) {
            showStatus("✅ Complaint submitted successfully! ID: " + complaintId, "success");
            handleClear();
        } else {
            showStatus("❌ Submission failed. Please try again.", "error");
        }
    }

    private boolean validateForm() {
        if (dormComboBox.getValue() == null) {
            showStatus("⚠ Please select a dormitory.", "warning");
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

    @FXML
    private void handleSaveDraft() {
        // Save as draft (local storage or DB)
        showStatus("💾 Draft saved.", "info");
    }

    @FXML
    private void handleClear() {
        dormComboBox.setValue(null);
        roomField.clear();
        categoryComboBox.setValue(null);
        descriptionArea.clear();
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