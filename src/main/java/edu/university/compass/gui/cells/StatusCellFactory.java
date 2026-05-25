package edu.university.compass.gui.cells;

import edu.university.compass.models.Complaint;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Callback;

/**
 * Custom cell factory for status column with color coding.
 */
public class StatusCellFactory implements Callback<TableColumn<Complaint, String>, TableCell<Complaint, String>> {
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
