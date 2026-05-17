package com.medicore.util;

/**
 * SessionManager — singleton that holds the authenticated user's state.
 * Stores the JWT token returned by PHP and user details across all screens.
 *
 * Usage:
 *   SessionManager.getInstance().setToken(token);
 *   String token = SessionManager.getInstance().getToken();
 *   boolean loggedIn = SessionManager.getInstance().isLoggedIn();
 */
public class SessionManager {

    private static SessionManager instance;

    // Auth token returned by PHP /api/auth.php
    private String token;

    // User fields mirroring PHP users table
    private int    userId;
    private String userName;
    private String userEmail;
    private String userRole;      // admin | doctor | nurse | receptionist
    private Integer doctorId;     // null unless role = doctor

    // Private constructor — use getInstance()
    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // ── Auth ─────────────────────────────────────────────────────────────────

    public boolean isLoggedIn() {
        return token != null && !token.isBlank();
    }

    /** Call this after a successful login response from PHP. */
    public void login(String token, int userId, String name, String email,
                      String role, Integer doctorId) {
        this.token    = token;
        this.userId   = userId;
        this.userName  = name;
        this.userEmail = email;
        this.userRole  = role;
        this.doctorId  = doctorId;
    }

    /** Wipe all session data on logout. */
    public void logout() {
        token     = null;
        userId    = 0;
        userName  = null;
        userEmail = null;
        userRole  = null;
        doctorId  = null;
    }

    // ── Role helpers ─────────────────────────────────────────────────────────

    public boolean isAdmin()         { return "admin".equals(userRole); }
    public boolean isDoctor()        { return "doctor".equals(userRole); }
    public boolean isNurse()         { return "nurse".equals(userRole); }
    public boolean isReceptionist()  { return "receptionist".equals(userRole); }

    public String getRoleLabel() {
        return switch (userRole == null ? "" : userRole) {
            case "admin"        -> "System Admin";
            case "doctor"       -> "Doctor";
            case "nurse"        -> "Nurse";
            case "receptionist" -> "Receptionist";
            default             -> "Unknown";
        };
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String  getToken()     { return token; }
    public int     getUserId()    { return userId; }
    public String  getUserName()  { return userName; }
    public String  getUserEmail() { return userEmail; }
    public String  getUserRole()  { return userRole; }
    public Integer getDoctorId()  { return doctorId; }

    public void setToken(String token) { this.token = token; }
}
