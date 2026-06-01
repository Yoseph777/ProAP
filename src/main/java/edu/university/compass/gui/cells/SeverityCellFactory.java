package edu.university.compass.gui.cells;

import edu.university.compass.models.Complaint;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.util.Callback;

/**
 * Custom cell factory for severity column with color-coded indicators.
 */
public class SeverityCellFactory implements Callback<TableColumn<Complaint, String>, TableCell<Complaint, String>> {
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
                    Circle dot = new Circle(5);
                    Text text = new Text(" " + item.substring(0, 1).toUpperCase() + item.substring(1).toLowerCase());
                    text.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

                    switch (item.toLowerCase()) {
                        case "high" -> {
                            dot.setStyle("-fx-fill: #c62828;");
                            text.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-fill: #c62828;");
                        }
                        case "medium" -> {
                            dot.setStyle("-fx-fill: #e65100;");
                            text.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-fill: #e65100;");
                        }
                        case "low" -> {
                            dot.setStyle("-fx-fill: #2e7d32;");
                            text.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-fill: #2e7d32;");
                        }
                        default -> {
                            dot.setStyle("-fx-fill: #888;");
                            text.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-fill: #888;");
                        }
                    }

                    StackPane pane = new StackPane();
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(6, dot, text);
                    hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    setGraphic(hbox);
                }
            }
        };
    }
}
