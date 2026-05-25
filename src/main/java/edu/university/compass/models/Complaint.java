package edu.university.compass.models;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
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

    // JavaFX Property accessors
    public StringProperty idProperty() { return id; }
    public StringProperty dormNameProperty() { return dormName; }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public StringProperty categoryProperty() { return category; }
    public StringProperty descriptionProperty() { return description; }
    public StringProperty photoPathProperty() { return photoPath; }
    public ObjectProperty<LocalDateTime> submittedAtProperty() { return submittedAt; }
    public StringProperty statusProperty() { return status; }

    // Standard getters (required by PropertyValueFactory, ReportService, WebController)
    @JsonGetter("id")
    public String getId() { return id.get(); }
    @JsonGetter("dormName")
    public String getDormName() { return dormName.get(); }
    @JsonGetter("roomNumber")
    public String getRoomNumber() { return roomNumber.get(); }
    @JsonGetter("category")
    public String getCategory() { return category.get(); }
    @JsonGetter("description")
    public String getDescription() { return description.get(); }
    @JsonGetter("photoPath")
    public String getPhotoPath() { return photoPath.get(); }
    @JsonGetter("submittedAt")
    public LocalDateTime getSubmittedAt() { return submittedAt.get(); }
    @JsonGetter("status")
    public String getStatus() { return status.get(); }

    // Standard setters (required by StatusController, WebController, PhotoUploadHandler)
    @JsonSetter("id")
    public void setId(String value) { id.set(value); }
    @JsonSetter("dormName")
    public void setDormName(String value) { dormName.set(value); }
    @JsonSetter("roomNumber")
    public void setRoomNumber(String value) { roomNumber.set(value); }
    @JsonSetter("category")
    public void setCategory(String value) { category.set(value); }
    @JsonSetter("description")
    public void setDescription(String value) { description.set(value); }
    @JsonSetter("photoPath")
    public void setPhotoPath(String value) { photoPath.set(value); }
    @JsonSetter("submittedAt")
    public void setSubmittedAt(LocalDateTime value) { submittedAt.set(value); }
    @JsonSetter("status")
    public void setStatus(String value) { status.set(value); }

    // No-arg constructor required by Spring/Jackson deserialization
    public Complaint() {
        this.id = new SimpleStringProperty();
        this.dormName = new SimpleStringProperty();
        this.roomNumber = new SimpleStringProperty();
        this.category = new SimpleStringProperty();
        this.description = new SimpleStringProperty();
        this.photoPath = new SimpleStringProperty();
        this.submittedAt = new SimpleObjectProperty<>();
        this.status = new SimpleStringProperty("SUBMITTED");
    }
}

