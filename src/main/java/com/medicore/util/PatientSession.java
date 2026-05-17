package com.medicore.util;

public class PatientSession {

    private static PatientSession instance;

    private String token;
    private int    id;
    private String name;
    private String email;
    private String patientNo;
    private String dob;
    private String gender;
    private String bloodType;
    private String phone;
    private String allergies;

    private PatientSession() {}

    public static PatientSession getInstance() {
        if (instance == null) instance = new PatientSession();
        return instance;
    }

    public boolean isLoggedIn() { return token != null && !token.isBlank(); }

    public void login(String token, int id, String name, String email, String patientNo,
                      String dob, String gender, String bloodType, String phone, String allergies) {
        this.token      = token;
        this.id         = id;
        this.name       = name;
        this.email      = email;
        this.patientNo  = patientNo;
        this.dob        = dob;
        this.gender     = gender;
        this.bloodType  = bloodType;
        this.phone      = phone;
        this.allergies  = allergies;
    }

    public void logout() {
        token = null; id = 0; name = null; email = null;
        patientNo = null; dob = null; gender = null;
        bloodType = null; phone = null; allergies = null;
    }

    public String getInitials() {
        if (name == null) return "P";
        String[] p = name.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, p.length); i++)
            if (!p[i].isEmpty()) sb.append(p[i].charAt(0));
        return sb.toString().toUpperCase();
    }

    public String getFirstName() {
        if (name == null) return "";
        return name.split("\\s+")[0];
    }

    public String  getToken()     { return token; }
    public int     getId()        { return id; }
    public String  getName()      { return name; }
    public String  getEmail()     { return email; }
    public String  getPatientNo() { return patientNo; }
    public String  getDob()       { return dob; }
    public String  getGender()    { return gender; }
    public String  getBloodType() { return bloodType; }
    public String  getPhone()     { return phone; }
    public String  getAllergies()  { return allergies; }
}