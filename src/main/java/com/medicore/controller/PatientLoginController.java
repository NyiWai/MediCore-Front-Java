package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.App;
import com.medicore.api.PortalApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.util.PatientSession;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class PatientLoginController implements Initializable {

    @FXML private VBox  loginPanel;
    @FXML private VBox  registerPanel;
    @FXML private Button tabLoginBtn;
    @FXML private Button tabRegBtn;
    @FXML private Label errorLabel;

    // Login fields
    @FXML private TextField     loginEmail;
    @FXML private PasswordField loginPass;
    @FXML private ProgressIndicator loginLoading;

    // Register fields
    @FXML private TextField        regName;
    @FXML private TextField        regEmail;
    @FXML private TextField        regPhone;
    @FXML private TextField        regDob;
    @FXML private ComboBox<String> regGender;
    @FXML private ComboBox<String> regBlood;
    @FXML private PasswordField    regPass;
    @FXML private PasswordField    regPass2;
    @FXML private ProgressIndicator regLoading;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        regGender.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        regBlood.setItems(FXCollections.observableArrayList(
            "A+","A-","B+","B-","AB+","AB-","O+","O-"
        ));
        showLogin();
    }

    @FXML private void showLogin() {
        loginPanel.setVisible(true);   loginPanel.setManaged(true);
        registerPanel.setVisible(false); registerPanel.setManaged(false);
        setTabStyle(tabLoginBtn, true);
        setTabStyle(tabRegBtn, false);
        hideError();
    }

    @FXML private void showRegister() {
        loginPanel.setVisible(false);   loginPanel.setManaged(false);
        registerPanel.setVisible(true); registerPanel.setManaged(true);
        setTabStyle(tabRegBtn, true);
        setTabStyle(tabLoginBtn, false);
        hideError();
    }

    private void setTabStyle(Button b, boolean active) {
        b.setStyle(active
            ? "-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;"
            : "-fx-background-color:transparent;-fx-text-fill:#4a5f80;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;"
        );
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    @FXML private void handleLogin() {
        String email = loginEmail.getText().trim();
        String pass  = loginPass.getText().trim();

        if (email.isEmpty()) { showError("Please enter your email address."); return; }
        if (pass.isEmpty())  { showError("Please enter your password."); return; }

        setLoading(true, false);
        hideError();

        Map<String, String> body = new HashMap<>();
        body.put("action",   "login");
        body.put("email",    email);
        body.put("password", pass);

        Thread t = new Thread(() -> {
            try {
                ApiResponse resp = PortalApiClient.post("auth.php", body);
                Platform.runLater(() -> {
                    setLoading(false, false);
                    System.out.println("[LOGIN] success=" + resp.isSuccess() + " msg=" + resp.getMessage());
                    if (!resp.isSuccess()) {
                        showError(resp.getMessage());
                        return;
                    }
                    if (!storeSession(resp)) {
                        showError("Login succeeded but could not read user data. Check console.");
                        return;
                    }
                    App.showPatientPortal();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false, false);
                    showError("Connection error: " + e.getMessage());
                    e.printStackTrace();
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // ── REGISTER ──────────────────────────────────────────────────────────────

    @FXML private void handleRegister() {
        String name   = regName.getText().trim();
        String email  = regEmail.getText().trim();
        String phone  = regPhone.getText().trim();
        String dob    = regDob.getText().trim();
        String gender = regGender.getValue();
        String blood  = regBlood.getValue();
        String pass   = regPass.getText().trim();
        String pass2  = regPass2.getText().trim();

        // Client-side validation
        if (name.isEmpty())  { showError("Full name is required."); return; }
        if (email.isEmpty()) { showError("Email is required."); return; }
        if (phone.isEmpty()) { showError("Phone number is required."); return; }
        if (dob.isEmpty())   { showError("Date of birth is required (YYYY-MM-DD)."); return; }
        if (gender == null)  { showError("Please select your gender."); return; }
        if (blood == null)   { showError("Please select your blood type."); return; }
        if (pass.isEmpty())  { showError("Password is required."); return; }
        if (pass.length() < 6) { showError("Password must be at least 6 characters."); return; }
        if (!pass.equals(pass2)) { showError("Passwords do not match."); return; }

        // Basic DOB format check
        if (!dob.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date of birth must be in YYYY-MM-DD format (e.g. 1990-05-21).");
            return;
        }

        setLoading(false, true);
        hideError();

        Map<String, String> body = new HashMap<>();
        body.put("action",     "register");
        body.put("name",       name);
        body.put("email",      email);
        body.put("phone",      phone);
        body.put("dob",        dob);
        body.put("gender",     gender.equals("Male") ? "M" : gender.equals("Female") ? "F" : "Other");
        body.put("blood_type", blood);
        body.put("password",   pass);

        Thread t = new Thread(() -> {
            try {
                ApiResponse resp = PortalApiClient.post("auth.php", body);
                Platform.runLater(() -> {
                    setLoading(false, false);

                    // Print full response to NetBeans output for debugging
                    System.out.println("[REGISTER] success=" + resp.isSuccess());
                    System.out.println("[REGISTER] message=" + resp.getMessage());
                    System.out.println("[REGISTER] data="    + resp.getData());

                    if (!resp.isSuccess()) {
                        showError(resp.getMessage());
                        return;
                    }
                    if (resp.getData() == null || resp.getData().isJsonNull()) {
                        showError("Server returned success but no user data. Check PHP logs.");
                        return;
                    }
                    if (!storeSession(resp)) {
                        showError("Registered! But could not parse response. Try logging in.");
                        return;
                    }
                    App.showPatientPortal();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false, false);
                    showError("Connection error: " + e.getMessage());
                    System.err.println("[REGISTER ERROR] " + e.getMessage());
                    e.printStackTrace();
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Session ───────────────────────────────────────────────────────────────

    private boolean storeSession(ApiResponse resp) {
        try {
            JsonObject data    = resp.getData().getAsJsonObject();
            String token       = data.get("token").getAsString();
            JsonObject patient = data.getAsJsonObject("patient");

            PatientSession.getInstance().login(
                token,
                patient.get("id").getAsInt(),
                patient.get("name").getAsString(),
                patient.get("email").getAsString(),
                patient.get("patient_no").getAsString(),
                safeStr(patient, "dob"),
                safeStr(patient, "gender"),
                safeStr(patient, "blood_type"),
                safeStr(patient, "phone"),
                safeStr(patient, "allergies")
            );
            return true;
        } catch (Exception e) {
            System.err.println("[SESSION ERROR] " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String safeStr(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return "";
        return obj.get(key).getAsString();
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private void setLoading(boolean login, boolean reg) {
        loginLoading.setVisible(login); loginLoading.setManaged(login);
        regLoading.setVisible(reg);     regLoading.setManaged(reg);
    }

    private void showError(String msg) {
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}