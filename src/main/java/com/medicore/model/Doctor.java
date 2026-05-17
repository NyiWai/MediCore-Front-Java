package com.medicore.model;

import javafx.beans.property.*;

/** Doctor model — mirrors the PHP `doctors` table. */
public class Doctor {

    private int    id;
    private String name;
    private String specialty;
    private int    department_id;
    private String dept_name;    // joined from departments
    private String email;
    private String phone;
    private String license_no;
    private String status;       // active | on_leave | inactive
    private String joined_date;

    // ── JavaFX Properties ─────────────────────────────────────────────────

    public IntegerProperty idProperty()        { return new SimpleIntegerProperty(id); }
    public StringProperty  nameProperty()      { return new SimpleStringProperty(name); }
    public StringProperty  specialtyProperty() { return new SimpleStringProperty(specialty); }
    public StringProperty  deptNameProperty()  { return new SimpleStringProperty(dept_name); }
    public StringProperty  emailProperty()     { return new SimpleStringProperty(email); }
    public StringProperty  phoneProperty()     { return new SimpleStringProperty(phone); }
    public StringProperty  licenseNoProperty() { return new SimpleStringProperty(license_no); }
    public StringProperty  statusProperty()    { return new SimpleStringProperty(status); }
    public StringProperty  joinedDateProperty(){ return new SimpleStringProperty(joined_date); }

    // ── Plain getters ─────────────────────────────────────────────────────

    public int    getId()           { return id; }
    public String getName()         { return name; }
    public String getSpecialty()    { return specialty; }
    public int    getDepartmentId() { return department_id; }
    public String getDeptName()     { return dept_name; }
    public String getEmail()        { return email; }
    public String getPhone()        { return phone; }
    public String getLicenseNo()    { return license_no; }
    public String getStatus()       { return status; }
    public String getJoinedDate()   { return joined_date; }

    public String getStatusLabel() {
        return switch (status == null ? "" : status) {
            case "active"   -> "Active";
            case "on_leave" -> "On Leave";
            case "inactive" -> "Inactive";
            default         -> status;
        };
    }

    @Override
    public String toString() { return name; }
}
