package com.medicore.api;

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
    @FXML private TextField     regName;
    @FXML private TextField     regEmail;
    @FXML private TextField     regPhone;
    @FXML private TextField     regDob;
    @FXML private ComboBox<String> regGender;
    @FXML private ComboBox<String> regBlood;
    @FXML private PasswordField regPass;
    @FXML private PasswordField regPass2;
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
        tabLoginBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;");
        tabRegBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#4a5f80;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;");
        hideError();
    }

    @FXML private void showRegister() {
        loginPanel.setVisible(false);   loginPanel.setManaged(false);
        registerPanel.setVisible(true); registerPanel.setManaged(true);
        tabRegBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;");
        tabLoginBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#4a5f80;-fx-background-radius:8;-fx-padding:8 0;-fx-cursor:hand;");
        hideError();
    }

    @FXML private void handleLogin() {
        String email = loginEmail.getText().trim();
        String pass  = loginPass.getText().trim();
        if (email.isEmpty() || pass.isEmpty()) { showError("Please enter email and password."); return; }

        setLoading(true, false);
        hideError();
        Map<String, String> body = new HashMap<>();
        body.put("action", "login");
        body.put("email",  email);
        body.put("password", pass);

        new Thread(() -> {
            ApiResponse resp = PortalApiClient.post("auth.php", body);
            Platform.runLater(() -> {
                setLoading(false, false);
                if (!resp.isSuccess()) { showError(resp.getMessage()); return; }
                storeSession(resp);
                App.showPatientPortal();
            });
        }).start();
    }

    @FXML private void handleRegister() {
        String name   = regName.getText().trim();
        String email  = regEmail.getText().trim();
        String phone  = regPhone.getText().trim();
        String dob    = regDob.getText().trim();
        String gender = regGender.getValue() == null ? "" : regGender.getValue();
        String blood  = regBlood.getValue()  == null ? "" : regBlood.getValue();
        String pass   = regPass.getText().trim();
        String pass2  = regPass2.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || dob.isEmpty() ||
            gender.isEmpty() || blood.isEmpty() || pass.isEmpty()) {
            showError("Please fill in all required fields."); return;
        }
        if (pass.length() < 6) { showError("Password must be at least 6 characters."); return; }
        if (!pass.equals(pass2)) { showError("Passwords do not match."); return; }

        setLoading(false, true);
        hideError();
        Map<String, String> body = new HashMap<>();
        body.put("action", "register");
        body.put("name", name); body.put("email", email); body.put("phone", phone);
        body.put("dob", dob); body.put("gender", gender.equals("Male") ? "M" : gender.equals("Female") ? "F" : "Other");
        body.put("blood_type", blood); body.put("password", pass);

        new Thread(() -> {
            ApiResponse resp = PortalApiClient.post("auth.php", body);
            Platform.runLater(() -> {
                setLoading(false, false);
                if (!resp.isSuccess()) { showError(resp.getMessage()); return; }
                storeSession(resp);
                App.showPatientPortal();
            });
        }).start();
    }

    private void storeSession(ApiResponse resp) {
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
                patient.has("dob")        && !patient.get("dob").isJsonNull()        ? patient.get("dob").getAsString()        : "",
                patient.has("gender")     && !patient.get("gender").isJsonNull()     ? patient.get("gender").getAsString()     : "",
                patient.has("blood_type") && !patient.get("blood_type").isJsonNull() ? patient.get("blood_type").getAsString() : "",
                patient.has("phone")      && !patient.get("phone").isJsonNull()      ? patient.get("phone").getAsString()      : "",
                patient.has("allergies")  && !patient.get("allergies").isJsonNull()  ? patient.get("allergies").getAsString()  : "None"
            );
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setLoading(boolean login, boolean reg) {
        loginLoading.setVisible(login); loginLoading.setManaged(login);
        regLoading.setVisible(reg);     regLoading.setManaged(reg);
    }
    private void showError(String msg) {
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true); errorLabel.setManaged(true);
    }
    private void hideError() {
        errorLabel.setVisible(false); errorLabel.setManaged(false);
    }
}