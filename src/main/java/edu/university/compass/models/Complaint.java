package edu.university.compass.models;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Complaint {
    private final StringProperty id;
    private final StringProperty dormName;
    private final StringProperty roomNumber;
    private final StringProperty category;
    private final StringProperty description;
    private final StringProperty photoPath;
    private final ObjectProperty<LocalDateTime> submittedAt;
    private final StringProperty status;

    public Complaint(String id, String dormName, String roomNumber,
                     String category, String description) {
        this.id = new SimpleStringProperty(id);
        this.dormName = new SimpleStringProperty(dormName);
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.category = new SimpleStringProperty(category);
        this.description = new SimpleStringProperty(description);
        this.photoPath = new SimpleStringProperty("");
        this.submittedAt = new SimpleObjectProperty<>(LocalDateTime.now());
        this.status = new SimpleStringProperty("SUBMITTED");
    }

    // JavaFX Properties (getters omitted for brevity)
    public StringProperty idProperty() { return id; }
    public StringProperty dormNameProperty() { return dormName; }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public StringProperty categoryProperty() { return category; }
    public StringProperty descriptionProperty() { return description; }
    public StringProperty photoPathProperty() { return photoPath; }
    public ObjectProperty<LocalDateTime> submittedAtProperty() { return submittedAt; }
    public StringProperty statusProperty() { return status; }
}

