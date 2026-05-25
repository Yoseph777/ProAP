package edu.university.compass.gui.cells;

import edu.university.compass.models.Complaint;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

/**
 * Custom cell factory for action buttons column.
 */
public class ActionButtonCell implements Callback<TableColumn<Complaint, Void>, TableCell<Complaint, Void>> {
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
                    // Show detail view - could delegate to a callback
                    System.out.println("View complaint: " + complaint.getId());
                });

                cancelBtn.setOnAction(e -> {
                    Complaint complaint = getTableView().getItems().get(getIndex());
                    // Cancel complaint logic - could delegate to a callback
                    System.out.println("Cancel complaint: " + complaint.getId());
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
