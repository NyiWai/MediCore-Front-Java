package com.medicore.model;

/** Mirrors the PHP `users` table row returned by /api/auth.php */
public class User {
    private int     id;
    private String  name;
    private String  email;
    private String  role;       // admin | doctor | nurse | receptionist
    private Integer doctor_id; // null unless role=doctor
    private String  last_login;

    // ── Getters ───────────────────────────────────────────────────────────
    public int     getId()        { return id; }
    public String  getName()      { return name; }
    public String  getEmail()     { return email; }
    public String  getRole()      { return role; }
    public Integer getDoctorId()  { return doctor_id; }
    public String  getLastLogin() { return last_login; }

    public String getRoleLabel() {
        return switch (role == null ? "" : role) {
            case "admin"        -> "System Admin";
            case "doctor"       -> "Doctor";
            case "nurse"        -> "Nurse";
            case "receptionist" -> "Receptionist";
            default             -> role;
        };
    }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}
