package edu.university.compass.gui.controllers;

import edu.university.compass.fileprocessing.MaintenanceReportGenerator;
import edu.university.compass.models.Complaint;
import edu.university.compass.multithreading.BackgroundSyncService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;

public class StatusController {

    @FXML private TableView<Complaint> complaintTable;
    @FXML private TextField searchStatusField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label resultCount;

    private ObservableList<Complaint> allComplaints;
    private FilteredList<Complaint> filteredComplaints;
    private BackgroundSyncService syncService;

    @FXML
    public void initialize() {
        allComplaints = FXCollections.observableArrayList();
        filteredComplaints = new FilteredList<>(allComplaints, p -> true);

        // Load sample data (in real app, load from DB/service)
        loadSampleComplaints();

        // Setup filtering
        searchStatusField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, old, newVal) -> applyFilters());

        complaintTable.setItems(filteredComplaints);
        updateResultCount();

        // Setup sync service listener
        syncService = new BackgroundSyncService();
        syncService.setStatusListener(new BackgroundSyncService.StatusUpdateListener() {
            @Override
            public void onSyncComplete(int updatedCount) {
                Platform.runLater(() -> {
                    // Reload data after sync
                    loadFromRemote();
                });
            }

            @Override
            public void onSyncError(String error) {
                // Show error in status bar
            }
        });
    }

    private void loadSampleComplaints() {
        allComplaints.addAll(
                createComplaint("CMP-A1B2C3", "Anderson Hall", "A-204", "Plumbing",
                        "Leaking faucet in bathroom sink", "IN_PROGRESS"),
                createComplaint("CMP-D4E5F6", "Baker House", "B-312", "Electrical",
                        "Flickering lights in corridor", "SUBMITTED"),
                createComplaint("CMP-G7H8I9", "Collins Residence", "C-105", "HVAC",
                        "AC not cooling properly", "RESOLVED"),
                createComplaint("CMP-J1K2L3", "Davidson Dormitory", "D-401", "Furniture",
                        "Broken desk drawer", "SUBMITTED"),
                createComplaint("CMP-M4N5O6", "Edwards Hall", "E-218", "Internet",
                        "No WiFi connectivity", "IN_PROGRESS")
        );
    }

    private Complaint createComplaint(String id, String dorm, String room,
                                      String category, String desc, String status) {
        Complaint c = new Complaint(id, dorm, room, category, desc);
        c.setStatus(status);
        return c;
    }

    private void loadFromRemote() {
        // Fetch updated complaints from server
    }

    private void applyFilters() {
        String searchText = searchStatusField.getText().toLowerCase().trim();
        String statusFilterValue = statusFilter.getValue();

        Predicate<Complaint> predicate = complaint -> {
            boolean matchesSearch = searchText.isEmpty() ||
                    complaint.getId().toLowerCase().contains(searchText) ||
                    complaint.getDormName().toLowerCase().contains(searchText) ||
                    complaint.getRoomNumber().toLowerCase().contains(searchText);

            boolean matchesStatus = statusFilterValue == null ||
                    "All".equals(statusFilterValue) ||
                    complaint.getStatus().equalsIgnoreCase(statusFilterValue);

            return matchesSearch && matchesStatus;
        };

        filteredComplaints.setPredicate(predicate);
        updateResultCount();
    }

    private void updateResultCount() {
        resultCount.setText("Showing " + filteredComplaints.size() +
                " of " + allComplaints.size() + " complaints");
    }

    @FXML
    private void handleRefresh() {
        syncService.startPeriodicSync(0); // Immediate sync
    }

    @FXML
    private void handleExportCsv() {
        MaintenanceReportGenerator generator = new MaintenanceReportGenerator();
        Path reportPath = generator.generateReport(
                filteredComplaints.stream().toList(),
                MaintenanceReportGenerator.ReportFormat.CSV
        );

        if (reportPath != null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Complete");
            alert.setHeaderText("Report Generated");
            alert.setContentText("Report saved to:\n" + reportPath.toAbsolutePath());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleViewDetails() {
        Complaint selected = complaintTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a complaint first.");
            return;
        }

        // Show detail dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Complaint Details - " + selected.getId());
        dialog.setHeaderText("Complaint #" + selected.getId());

        DialogPane dialogPane = new DialogPane();
        dialogPane.setContent(createDetailView(selected));
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);

        dialog.setDialogPane(dialogPane);
        dialog.showAndWait();
    }

    private VBox createDetailView(Complaint c) {
        VBox content = new VBox(10);
        content.setPadding(new javafx.geometry.Insets(15));

        content.getChildren().addAll(
                createDetailRow("ID:", c.getId()),
                createDetailRow("Dormitory:", c.getDormName()),
                createDetailRow("Room:", c.getRoomNumber()),
                createDetailRow("Category:", c.getCategory()),
                createDetailRow("Status:", c.getStatus()),
                createDetailRow("Submitted:",
                        c.getSubmittedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))),
                new Separator(),
                new Label("Description:"),
                new TextArea(c.getDescription()) {{
                    setEditable(false);
                    setPrefRowCount(4);
                    setWrapText(true);
                }}
        );

        if (c.getPhotoPath() != null && !c.getPhotoPath().isEmpty()) {
            content.getChildren().add(
                    new Label("📷 Photo attached: " + c.getPhotoPath())
            );
        }

        return content;
    }

    private HBox createDetailRow(String label, String value) {
        HBox row = new HBox(10);
        row.getChildren().addAll(
                new Label(label) {{ setStyle("-fx-font-weight: bold;"); }},
                new Label(value)
        );
        return row;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

// Custom cell factory for status column with color coding
class StatusCellFactory implements Callback<TableColumn<Complaint, String>, TableCell<Complaint, String>> {
    @Override
    public TableCell<Complaint, String> call(TableColumn<Complaint, String> param) {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Text text = new Text(item);
                    switch (item) {
                        case "SUBMITTED" -> text.setFill(Color.ORANGE);
                        case "IN_PROGRESS" -> text.setFill(Color.BLUE);
                        case "RESOLVED" -> text.setFill(Color.GREEN);
                        case "REJECTED" -> text.setFill(Color.RED);
                        default -> text.setFill(Color.GRAY);
                    }
                    text.setStyle("-fx-font-weight: bold;");
                    setGraphic(text);
                }
            }
        };
    }
}

// Custom cell factory for action buttons
class ActionButtonCell implements Callback<TableColumn<Complaint, Void>, TableCell<Complaint, Void>> {
    @Override
    public TableCell<Complaint, Void> call(TableColumn<Complaint, Void> param) {
        return new TableCell<>() {
            private final Button viewBtn = new Button("👁 View");
            private final Button cancelBtn = new Button("✖ Cancel");

            {
                viewBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand;");
                cancelBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");

                viewBtn.setOnAction(e -> {
                    Complaint complaint = getTableView().getItems().get(getIndex());
                    // Show detail view
                });

                cancelBtn.setOnAction(e -> {
                    Complaint complaint = getTableView().getItems().get(getIndex());
                    // Cancel complaint logic
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, viewBtn, cancelBtn);
                    setGraphic(buttons);
                }
            }
        };
    }
}