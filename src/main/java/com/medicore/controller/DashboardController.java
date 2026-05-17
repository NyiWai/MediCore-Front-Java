package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.App;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label     pageTitle;
    @FXML private Label     topbarUserLabel;
    @FXML private Label     userNameLabel;
    @FXML private Label     userRoleLabel;
    @FXML private Label     userInitials;

    @FXML private Button navDashboard;
    @FXML private Button navPatients;
    @FXML private Button navDoctors;
    @FXML private Button navExaminations;
    @FXML private Button navRecords;
    @FXML private Button navDepartments;

    private List<Button> navButtons;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        navButtons = List.of(navDashboard, navPatients, navDoctors,
                             navExaminations, navRecords, navDepartments);

        SessionManager sm = SessionManager.getInstance();
        userNameLabel.setText(sm.getUserName());
        userRoleLabel.setText(sm.getRoleLabel());
        topbarUserLabel.setText(sm.getUserName() + "  ·  " + sm.getRoleLabel());

        String[] parts = sm.getUserName().split("\\s+");
        StringBuilder ini = new StringBuilder();
        for (int i = 0; i < Math.min(2, parts.length); i++)
            if (!parts[i].isEmpty()) ini.append(parts[i].charAt(0));
        userInitials.setText(ini.toString().toUpperCase());

        showDashboardView();
    }

    @FXML public void showDashboardView()  { setActive(navDashboard, "Dashboard");       loadHome(); }
    @FXML public void showPatients()       { setActive(navPatients, "Patient Registry");  loadView("patients.fxml"); }
    @FXML public void showDoctors()        { setActive(navDoctors, "Doctors");            loadView("doctors.fxml"); }
    @FXML public void showExaminations()   { setActive(navExaminations, "Examinations");  loadView("examinations.fxml"); }
    @FXML public void showRecords()        { setActive(navRecords, "Medical Records");    loadView("records.fxml"); }
    @FXML public void showDepartments()    { setActive(navDepartments, "Departments");    loadView("departments.fxml"); }

    @FXML
    public void handleLogout() {
        Thread t = new Thread(() -> ApiClient.delete("auth.php"));
        t.setDaemon(true); t.start();
        SessionManager.getInstance().logout();
        App.showLogin();
    }

    private void setActive(Button btn, String title) {
        navButtons.forEach(b -> b.getStyleClass().remove("nav-btn-active"));
        btn.getStyleClass().add("nav-btn-active");
        pageTitle.setText(title);
    }

    private void loadView(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            Label ph = new Label(pageTitle.getText() + " — coming soon");
            ph.setStyle("-fx-font-size:15px;-fx-text-fill:#4a5f80;");
            contentArea.getChildren().setAll(ph);
        }
    }

    private void loadHome() {
        Label loading = new Label("Loading…");
        loading.setStyle("-fx-text-fill:#4a5f80;");
        contentArea.getChildren().setAll(loading);

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get("dashboard.php");
            Platform.runLater(() -> buildHome(resp));
        });
        t.setDaemon(true); t.start();
    }

    private void buildHome(ApiResponse resp) {
        SessionManager sm = SessionManager.getInstance();

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;");

        VBox root = new VBox(24);
        root.setPadding(new Insets(4, 0, 24, 0));

        // Welcome
        VBox welcome = new VBox(4);
        Label wLabel = new Label("Welcome back, " + sm.getUserName() + "! 👋");
        wLabel.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#e8f4ff;");
        Label wSub = new Label("Here's an overview of MediCore Hospital today.");
        wSub.setStyle("-fx-font-size:13px;-fx-text-fill:#4a5f80;");
        welcome.getChildren().addAll(wLabel, wSub);

        // Stats
        int[] vals = {0, 0, 0, 0};
        String[] lbls  = {"Active Patients", "Active Doctors", "Exams Today", "Medical Records"};
        String[] clrs  = {"#00c6b8", "#38bdf8", "#e05c7a", "#f0a500"};
        String[] icons = {"👥", "🩺", "📅", "📋"};

        if (resp.hasData()) {
            try {
                JsonObject d = resp.getData().getAsJsonObject();
                vals[0] = d.has("patients")    ? d.get("patients").getAsInt()    : 0;
                vals[1] = d.has("doctors")     ? d.get("doctors").getAsInt()     : 0;
                vals[2] = d.has("exams_today") ? d.get("exams_today").getAsInt() : 0;
                vals[3] = d.has("records")     ? d.get("records").getAsInt()     : 0;
            } catch (Exception ignored) {}
        }

        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(16);
        for (int i = 0; i < 4; i++) {
            VBox card = statCard(icons[i], String.valueOf(vals[i]), lbls[i], clrs[i]);
            grid.add(card, i % 2, i / 2);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        // Quick actions
        Label qaLabel = new Label("Quick Actions");
        qaLabel.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:#8899bb;");

        HBox actions = new HBox(12);
        actions.getChildren().addAll(
            quickBtn("+ Register Patient",  "#00c6b8", this::showPatients),
            quickBtn("+ Schedule Exam",     "#38bdf8", this::showExaminations),
            quickBtn("+ Medical Record",    "#e05c7a", this::showRecords),
            quickBtn("View Doctors",        "#f0a500", this::showDoctors)
        );

        // Role badge
        String roleColor = switch (sm.getUserRole()) {
            case "admin"   -> "#e05c7a";
            case "doctor"  -> "#00c6b8";
            case "nurse"   -> "#38bdf8";
            default        -> "#f0a500";
        };
        HBox roleBadge = new HBox(8);
        roleBadge.setAlignment(Pos.CENTER_LEFT);
        Label rl = new Label("Logged in as:");
        rl.setStyle("-fx-font-size:12px;-fx-text-fill:#4a5f80;");
        Label rv = new Label(sm.getRoleLabel().toUpperCase());
        rv.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + roleColor +
                    ";-fx-background-color:" + roleColor + "22;-fx-background-radius:20;" +
                    "-fx-padding:3 10 3 10;");
        roleBadge.getChildren().addAll(rl, rv);

        root.getChildren().addAll(welcome, grid, roleBadge, qaLabel, actions);
        scroll.setContent(root);
        contentArea.getChildren().setAll(scroll);
    }

    private VBox statCard(String icon, String value, String label, String color) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinWidth(200);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size:22px;");
        Label val = new Label(value);
        val.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:" + color + ";");
        top.getChildren().addAll(ic, val);

        Label lbl = new Label(label.toUpperCase());
        lbl.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:#4a5f80;");

        card.getChildren().addAll(top, lbl);
        return card;
    }

    private Button quickBtn(String text, String color, Runnable action) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color:" + color + "22;" +
            "-fx-text-fill:" + color + ";" +
            "-fx-border-color:" + color + "55;" +
            "-fx-border-radius:10;" +
            "-fx-background-radius:10;" +
            "-fx-padding:10 18;" +
            "-fx-font-size:12px;" +
            "-fx-font-weight:bold;" +
            "-fx-cursor:hand;"
        );
        btn.setOnAction(e -> action.run());
        return btn;
    }
}