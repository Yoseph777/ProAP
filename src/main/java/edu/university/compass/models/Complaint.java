package edu.university.compass.models;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDateTime;

public class Complaint {
    private final StringProperty id;
    private final StringProperty dormitoryCode;
    private final StringProperty dormName;
    private final StringProperty roomNumber;
    private final StringProperty category;
    private final StringProperty description;
    private final StringProperty severity;
    private final StringProperty photoPath;
    private final ObjectProperty<LocalDateTime> submittedAt;
    private final StringProperty status;
    private final StringProperty assignedTo;

    public Complaint(String id, String dormitoryCode, String roomNumber,
                     String category, String description, String severity) {
        this.id = new SimpleStringProperty(id);
        this.dormitoryCode = new SimpleStringProperty(dormitoryCode);
        this.dormName = new SimpleStringProperty();
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.category = new SimpleStringProperty(category);
        this.description = new SimpleStringProperty(description);
        this.severity = new SimpleStringProperty(severity != null ? severity : "low");
        this.photoPath = new SimpleStringProperty("");
        this.submittedAt = new SimpleObjectProperty<>(LocalDateTime.now());
        this.status = new SimpleStringProperty("SUBMITTED");
        this.assignedTo = new SimpleStringProperty();
    }

    // Convenience constructor for backward compatibility
    public Complaint(String id, String dormName, String roomNumber,
                     String category, String description) {
        this(id, (String) null, roomNumber, category, description, "low");
        this.dormName.set(dormName);
    }

    // No-arg constructor required by Spring/Jackson deserialization
    public Complaint() {
        this.id = new SimpleStringProperty();
        this.dormitoryCode = new SimpleStringProperty();
        this.dormName = new SimpleStringProperty();
        this.roomNumber = new SimpleStringProperty();
        this.category = new SimpleStringProperty();
        this.description = new SimpleStringProperty();
        this.severity = new SimpleStringProperty("low");
        this.photoPath = new SimpleStringProperty();
        this.submittedAt = new SimpleObjectProperty<>();
        this.status = new SimpleStringProperty("SUBMITTED");
        this.assignedTo = new SimpleStringProperty();
    }

    // JavaFX Property accessors
    public StringProperty idProperty() { return id; }
    public StringProperty dormitoryCodeProperty() { return dormitoryCode; }
    public StringProperty dormNameProperty() { return dormName; }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public StringProperty categoryProperty() { return category; }
    public StringProperty descriptionProperty() { return description; }
    public StringProperty severityProperty() { return severity; }
    public StringProperty photoPathProperty() { return photoPath; }
    public ObjectProperty<LocalDateTime> submittedAtProperty() { return submittedAt; }
    public StringProperty statusProperty() { return status; }
    public StringProperty assignedToProperty() { return assignedTo; }

    // Standard getters (required by PropertyValueFactory, ReportService, WebController)
    @JsonGetter("id")
    public String getId() { return id.get(); }
    @JsonGetter("dormitoryCode")
    public String getDormitoryCode() { return dormitoryCode.get(); }
    @JsonGetter("dormName")
    public String getDormName() { return dormName.get(); }
    @JsonGetter("roomNumber")
    public String getRoomNumber() { return roomNumber.get(); }
    @JsonGetter("category")
    public String getCategory() { return category.get(); }
    @JsonGetter("description")
    public String getDescription() { return description.get(); }
    @JsonGetter("severity")
    public String getSeverity() { return severity.get(); }
    @JsonGetter("photoPath")
    public String getPhotoPath() { return photoPath.get(); }
    @JsonGetter("submittedAt")
    public LocalDateTime getSubmittedAt() { return submittedAt.get(); }
    @JsonGetter("status")
    public String getStatus() { return status.get(); }
    @JsonGetter("assignedTo")
    public String getAssignedTo() { return assignedTo.get(); }

    // Standard setters (required by StatusController, WebController, PhotoUploadHandler)
    @JsonSetter("id")
    public void setId(String value) { id.set(value); }
    @JsonSetter("dormitoryCode")
    public void setDormitoryCode(String value) { dormitoryCode.set(value); }
    @JsonSetter("dormName")
    public void setDormName(String value) { dormName.set(value); }
    @JsonSetter("roomNumber")
    public void setRoomNumber(String value) { roomNumber.set(value); }
    @JsonSetter("category")
    public void setCategory(String value) { category.set(value); }
    @JsonSetter("description")
    public void setDescription(String value) { description.set(value); }
    @JsonSetter("severity")
    public void setSeverity(String value) { severity.set(value); }
    @JsonSetter("photoPath")
    public void setPhotoPath(String value) { photoPath.set(value); }
    @JsonSetter("submittedAt")
    public void setSubmittedAt(LocalDateTime value) { submittedAt.set(value); }
    @JsonSetter("status")
    public void setStatus(String value) { status.set(value); }
    @JsonSetter("assignedTo")
    public void setAssignedTo(String value) { assignedTo.set(value); }
}
