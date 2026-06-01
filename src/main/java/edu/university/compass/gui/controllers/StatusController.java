package edu.university.compass.gui.controllers;

import edu.university.compass.database.DormInventoryDAO;
import edu.university.compass.fileprocessing.MaintenanceReportGenerator;
import edu.university.compass.gui.cells.ActionButtonCell;
import edu.university.compass.gui.cells.SeverityCellFactory;
import edu.university.compass.gui.cells.StatusCellFactory;
import edu.university.compass.models.Complaint;
import edu.university.compass.multithreading.BackgroundSyncService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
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
    private DormInventoryDAO dormDAO;

    @FXML
    public void initialize() {
        dormDAO = new DormInventoryDAO();
        allComplaints = FXCollections.observableArrayList();
        filteredComplaints = new FilteredList<>(allComplaints, p -> true);

        // Load complaints from database
        loadComplaintsFromDatabase();

        // Setup filtering
        searchStatusField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, old, newVal) -> applyFilters());

        complaintTable.setItems(filteredComplaints);

        // Setup custom cell factories for status and actions columns
        for (TableColumn<Complaint, ?> column : complaintTable.getColumns()) {
            if ("Status".equals(column.getText())) {
                @SuppressWarnings("unchecked")
                TableColumn<Complaint, String> statusCol = (TableColumn<Complaint, String>) column;
                statusCol.setCellFactory(new StatusCellFactory());
            } else if ("Severity".equals(column.getText())) {
                @SuppressWarnings("unchecked")
                TableColumn<Complaint, String> severityCol = (TableColumn<Complaint, String>) column;
                severityCol.setCellFactory(new SeverityCellFactory());
            } else if ("Actions".equals(column.getText())) {
                @SuppressWarnings("unchecked")
                TableColumn<Complaint, Void> actionsCol = (TableColumn<Complaint, Void>) column;
                actionsCol.setCellFactory(new ActionButtonCell());
            }
        }

        updateResultCount();

        // Setup sync service listener
        syncService = new BackgroundSyncService();
        syncService.setStatusListener(new BackgroundSyncService.StatusUpdateListener() {
            @Override
            public void onSyncComplete(int updatedCount) {
                Platform.runLater(() -> {
                    // Reload data after sync
                    loadComplaintsFromDatabase();
                });
            }

            @Override
            public void onSyncError(String error) {
                // Show error in status bar
            }
        });
    }

    private void loadComplaintsFromDatabase() {
        List<Complaint> complaints = dormDAO.getAllComplaints();
        allComplaints.setAll(complaints);
        updateResultCount();
    }

    private void applyFilters() {
        String searchText = searchStatusField.getText().toLowerCase().trim();
        String statusFilterValue = statusFilter.getValue();

        Predicate<Complaint> predicate = complaint -> {
            boolean matchesSearch = searchText.isEmpty() ||
                    complaint.getId().toLowerCase().contains(searchText) ||
                    (complaint.getDormName() != null && complaint.getDormName().toLowerCase().contains(searchText)) ||
                    complaint.getRoomNumber().toLowerCase().contains(searchText) ||
                    complaint.getCategory().toLowerCase().contains(searchText);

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
        loadComplaintsFromDatabase();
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
        content.setPadding(new Insets(15));

        content.getChildren().addAll(
                createDetailRow("ID:", c.getId()),
                createDetailRow("Building:", c.getDormName() != null ? c.getDormName() : c.getDormitoryCode()),
                createDetailRow("Room:", c.getRoomNumber()),
                createDetailRow("Category:", c.getCategory()),
                createDetailRow("Severity:", c.getSeverity() != null ? c.getSeverity() : "low"),
                createDetailRow("Status:", c.getStatus()),
                createDetailRow("Assigned To:", c.getAssignedTo() != null && !c.getAssignedTo().isEmpty()
                        ? c.getAssignedTo() : "Unassigned"),
                createDetailRow("Submitted:",
                        c.getSubmittedAt() != null
                                ? c.getSubmittedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                                : "N/A"),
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
