package com.medicore.model;

import javafx.beans.property.*;

/**
 * Patient model — mirrors the PHP `patients` table.
 * Uses JavaFX Properties so rows bind directly to TableView columns.
 */
public class Patient {

    // Raw fields (Gson fills these from JSON)
    private int    id;
    private String patient_no;
    private String name;
    private String dob;
    private String gender;
    private String blood_type;
    private String phone;
    private String email;
    private String address;
    private String emergency_contact;
    private String emergency_phone;
    private String allergies;
    private String status;
    private String registered_at;

    // ── JavaFX Property wrappers (lazy, for TableView binding) ────────────

    public IntegerProperty idProperty() {
        return new SimpleIntegerProperty(id);
    }
    public StringProperty patientNoProperty() {
        return new SimpleStringProperty(patient_no);
    }
    public StringProperty nameProperty() {
        return new SimpleStringProperty(name);
    }
    public StringProperty dobProperty() {
        return new SimpleStringProperty(dob);
    }
    public StringProperty genderProperty() {
        return new SimpleStringProperty(
            "M".equals(gender) ? "Male" : "F".equals(gender) ? "Female" : gender
        );
    }
    public StringProperty bloodTypeProperty() {
        return new SimpleStringProperty(blood_type);
    }
    public StringProperty phoneProperty() {
        return new SimpleStringProperty(phone);
    }
    public StringProperty emailProperty() {
        return new SimpleStringProperty(email);
    }
    public StringProperty allergiesProperty() {
        return new SimpleStringProperty(allergies);
    }
    public StringProperty statusProperty() {
        return new SimpleStringProperty(status);
    }
    public StringProperty registeredAtProperty() {
        return new SimpleStringProperty(registered_at);
    }

    // ── Plain getters (for forms / editing) ──────────────────────────────

    public int    getId()               { return id; }
    public String getPatientNo()        { return patient_no; }
    public String getName()             { return name; }
    public String getDob()              { return dob; }
    public String getGender()           { return gender; }
    public String getBloodType()        { return blood_type; }
    public String getPhone()            { return phone; }
    public String getEmail()            { return email; }
    public String getAddress()          { return address; }
    public String getEmergencyContact() { return emergency_contact; }
    public String getEmergencyPhone()   { return emergency_phone; }
    public String getAllergies()        { return allergies; }
    public String getStatus()           { return status; }
    public String getRegisteredAt()     { return registered_at; }

    // ── Setters (for edit form) ───────────────────────────────────────────

    public void setName(String name)                       { this.name = name; }
    public void setDob(String dob)                         { this.dob = dob; }
    public void setGender(String gender)                   { this.gender = gender; }
    public void setBloodType(String blood_type)            { this.blood_type = blood_type; }
    public void setPhone(String phone)                     { this.phone = phone; }
    public void setEmail(String email)                     { this.email = email; }
    public void setAddress(String address)                 { this.address = address; }
    public void setEmergencyContact(String ec)             { this.emergency_contact = ec; }
    public void setEmergencyPhone(String ep)               { this.emergency_phone = ep; }
    public void setAllergies(String allergies)             { this.allergies = allergies; }

    @Override
    public String toString() {
        return name + " (" + patient_no + ")";
    }
}
