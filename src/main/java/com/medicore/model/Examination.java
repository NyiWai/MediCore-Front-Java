package com.medicore.model;

import javafx.beans.property.*;

/** Examination model — mirrors the PHP `examinations` table. */
public class Examination {

    private int    id;
    private int    patient_id;
    private int    doctor_id;
    private String pname;        // joined patient name
    private String patient_no;   // joined
    private String dname;        // joined doctor name
    private String scheduled_at;
    private int    duration_min;
    private String type;
    private String room;
    private String status;       // scheduled | completed | cancelled
    private String notes;
    private String created_at;

    // ── JavaFX Properties ─────────────────────────────────────────────────

    public IntegerProperty idProperty()          { return new SimpleIntegerProperty(id); }
    public StringProperty  patientNameProperty() { return new SimpleStringProperty(pname); }
    public StringProperty  patientNoProperty()   { return new SimpleStringProperty(patient_no); }
    public StringProperty  doctorNameProperty()  { return new SimpleStringProperty(dname); }
    public StringProperty  scheduledAtProperty() { return new SimpleStringProperty(scheduled_at); }
    public StringProperty  typeProperty()        { return new SimpleStringProperty(type); }
    public StringProperty  roomProperty()        { return new SimpleStringProperty(room); }
    public StringProperty  statusProperty()      { return new SimpleStringProperty(status); }
    public IntegerProperty durationProperty()    { return new SimpleIntegerProperty(duration_min); }

    // ── Plain getters ─────────────────────────────────────────────────────

    public int    getId()           { return id; }
    public int    getPatientId()    { return patient_id; }
    public int    getDoctorId()     { return doctor_id; }
    public String getPname()        { return pname; }
    public String getPatientNo()    { return patient_no; }
    public String getDname()        { return dname; }
    public String getScheduledAt()  { return scheduled_at; }
    public int    getDurationMin()  { return duration_min; }
    public String getType()         { return type; }
    public String getRoom()         { return room; }
    public String getStatus()       { return status; }
    public String getNotes()        { return notes; }
    public String getCreatedAt()    { return created_at; }

    @Override
    public String toString() { return type + " — " + pname; }
}
