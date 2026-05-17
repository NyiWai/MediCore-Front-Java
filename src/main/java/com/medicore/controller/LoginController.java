package com.medicore.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.medicore.App;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.HashMap;
import java.util.Map;

/**
 * LoginController — handles authentication against PHP /api/auth.php.
 *
 * Flow:
 *   1. User fills email + password and clicks Sign In
 *   2. POST request sent to PHP (runs on background thread)
 *   3. On success: JWT stored in SessionManager → dashboard opens
 *   4. On failure: error label shown
 */
public class LoginController {

    @FXML private TextField         emailField;
    @FXML private PasswordField     passwordField;
    @FXML private Button            loginBtn;
    @FXML private Label             errorLabel;
    @FXML private ProgressIndicator loadingIndicator;

    // ── Actions ───────────────────────────────────────────────────────────

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        // Basic client-side validation
        if (email.isEmpty()) {
            showError("Please enter your email address.");
            emailField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password.");
            passwordField.requestFocus();
            return;
        }

        setLoading(true);
        hideError();

        // Run HTTP call off the UI thread
        Thread thread = new Thread(() -> {
            Map<String, String> body = new HashMap<>();
            body.put("email",    email);
            body.put("password", password);

            ApiResponse response = ApiClient.post("auth.php", body);

            // Update UI back on FX thread
            Platform.runLater(() -> {
                setLoading(false);
                handleLoginResponse(response);
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void handleLoginResponse(ApiResponse response) {
        if (!response.isSuccess()) {
            showError(response.getMessage());
            passwordField.clear();
            passwordField.requestFocus();
            return;
        }

        // Parse the returned data object
        try {
            JsonObject data = response.getData().getAsJsonObject();
            String token    = data.get("token").getAsString();
            JsonObject user = data.getAsJsonObject("user");

            int    userId   = user.get("id").getAsInt();
            String name     = user.get("name").getAsString();
            String email    = user.get("email").getAsString();
            String role     = user.get("role").getAsString();
            Integer docId   = user.get("doctor_id").isJsonNull()
                              ? null : user.get("doctor_id").getAsInt();

            // Persist in SessionManager
            SessionManager.getInstance().login(token, userId, name, email, role, docId);

            // Open dashboard
            App.showDashboard();

        } catch (Exception e) {
            showError("Login failed: could not parse server response.");
            e.printStackTrace();
        }
    }

    // ── Demo fill helpers ─────────────────────────────────────────────────

    @FXML private void fillAdmin()     { fill("admin@hospital.id"); }
    @FXML private void fillDoctor()    { fill("w.hart@hospital.id"); }
    @FXML private void fillNurse()     { fill("nurse@hospital.id"); }
    @FXML private void fillReception() { fill("reception@hospital.id"); }

    private void fill(String email) {
        emailField.setText(email);
        passwordField.setText("password123");
        emailField.requestFocus();
    }

    // ── UI helpers ────────────────────────────────────────────────────────

    private void setLoading(boolean loading) {
        loginBtn.setDisable(loading);
        loadingIndicator.setVisible(loading);
        loadingIndicator.setManaged(loading);
    }

    private void showError(String message) {
        errorLabel.setText("⚠  " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
