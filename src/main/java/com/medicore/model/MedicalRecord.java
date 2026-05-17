package com.medicore.model;

import javafx.beans.property.*;

/** MedicalRecord model — mirrors the PHP `medical_records` table. */
public class MedicalRecord {

    private int    id;
    private int    patient_id;
    private int    doctor_id;
    private String pname;
    private String patient_no;
    private String dname;
    private String visit_date;
    private String chief_complaint;
    private String diagnosis;
    private String treatment;
    private String prescription;
    private String bp;
    private int    pulse;
    private double temp;
    private double weight;
    private String notes;
    private String follow_up;
    private String created_at;

    // ── JavaFX Properties ─────────────────────────────────────────────────

    public IntegerProperty idProperty()              { return new SimpleIntegerProperty(id); }
    public StringProperty  patientNameProperty()     { return new SimpleStringProperty(pname); }
    public StringProperty  patientNoProperty()       { return new SimpleStringProperty(patient_no); }
    public StringProperty  doctorNameProperty()      { return new SimpleStringProperty(dname); }
    public StringProperty  visitDateProperty()       { return new SimpleStringProperty(visit_date); }
    public StringProperty  chiefComplaintProperty()  { return new SimpleStringProperty(chief_complaint); }
    public StringProperty  diagnosisProperty()       { return new SimpleStringProperty(diagnosis); }
    public StringProperty  bpProperty()              { return new SimpleStringProperty(bp); }
    public StringProperty  followUpProperty()        { return new SimpleStringProperty(follow_up); }

    // ── Plain getters ─────────────────────────────────────────────────────

    public int    getId()              { return id; }
    public int    getPatientId()       { return patient_id; }
    public int    getDoctorId()        { return doctor_id; }
    public String getPname()           { return pname; }
    public String getPatientNo()       { return patient_no; }
    public String getDname()           { return dname; }
    public String getVisitDate()       { return visit_date; }
    public String getChiefComplaint()  { return chief_complaint; }
    public String getDiagnosis()       { return diagnosis; }
    public String getTreatment()       { return treatment; }
    public String getPrescription()    { return prescription; }
    public String getBp()              { return bp; }
    public int    getPulse()           { return pulse; }
    public double getTemp()            { return temp; }
    public double getWeight()          { return weight; }
    public String getNotes()           { return notes; }
    public String getFollowUp()        { return follow_up; }
    public String getCreatedAt()       { return created_at; }

    @Override
    public String toString() { return diagnosis + " — " + pname; }
}
