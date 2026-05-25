package edu.university.compass.gui.views;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * View class for the main application window.
 * Acts as a loader/helper for MainView.fxml
 */
public class MainView {

    private final Parent root;
    private final Scene scene;

    public MainView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/MainView.fxml")
        );
        this.root = loader.load();
        this.scene = new Scene(root, 1200, 800);

        // Apply stylesheet
        String cssPath = getClass()
                .getResource("/fxml/styles/compass.css")
                .toExternalForm();
        scene.getStylesheets().add(cssPath);
    }

    public Parent getRoot() {
        return root;
    }

    public Scene getScene() {
        return scene;
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        stage.setTitle("COMPASS - Complaint, Pathway, And Support Services");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }
}