package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.model.Examination;
import com.medicore.util.SessionManager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExaminationsController implements Initializable {

    @FXML private TextField   searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Examination> table;
    @FXML private Label   paginationLabel;
    @FXML private Label   pageLabel;
    @FXML private Button  prevBtn;
    @FXML private Button  nextBtn;
    @FXML private Label   statAll;
    @FXML private Label   statToday;
    @FXML private Label   statScheduled;
    @FXML private Label   statCompleted;

    @FXML private TableColumn<Examination, String> colPatient;
    @FXML private TableColumn<Examination, String> colDoctor;
    @FXML private TableColumn<Examination, String> colType;
    @FXML private TableColumn<Examination, String> colScheduled;
    @FXML private TableColumn<Examination, String> colRoom;
    @FXML private TableColumn<Examination, String> colStatus;
    @FXML private TableColumn<Examination, Void>   colActions;

    private final ObservableList<Examination> exams = FXCollections.observableArrayList();
    private int currentPage = 1, totalPages = 1;
    private static final int PAGE_SIZE = 15;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        statusFilter.setItems(FXCollections.observableArrayList(
            "All", "Scheduled", "Completed", "Cancelled"
        ));
        statusFilter.setValue("All");
        statusFilter.setOnAction(e -> loadPage(1));
        setupColumns();
        table.setItems(exams);
        loadPage(1);
        loadStats();
    }

    private void setupColumns() {
        colPatient.setCellValueFactory(c -> c.getValue().patientNameProperty());
        colDoctor.setCellValueFactory(c -> c.getValue().doctorNameProperty());
        colType.setCellValueFactory(c -> c.getValue().typeProperty());
        colRoom.setCellValueFactory(c -> c.getValue().roomProperty());
        colScheduled.setCellValueFactory(c -> {
            String raw = c.getValue().getScheduledAt();
            if (raw == null) return new javafx.beans.property.SimpleStringProperty("—");
            try {
                LocalDateTime dt = LocalDateTime.parse(raw.replace(" ", "T"));
                return new javafx.beans.property.SimpleStringProperty(
                    dt.format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"))
                );
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty(raw);
            }
        });

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null); return;
                }
                String status = getTableRow().getItem().getStatus();
                if (status == null) { setGraphic(null); return; }
                Label badge = new Label(status.toUpperCase());
                badge.getStyleClass().add(switch (status) {
                    case "scheduled"  -> "badge-scheduled";
                    case "completed"  -> "badge-completed";
                    case "cancelled"  -> "badge-cancelled";
                    default           -> "badge-inactive";
                });
                setGraphic(badge);
            }
        });
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());

        colActions.setCellFactory(col -> new TableCell<>() {
            final Button doneBtn   = new Button("Complete");
            final Button cancelBtn = new Button("Cancel");
            final HBox   box       = new HBox(6, doneBtn, cancelBtn);
            {
                doneBtn.getStyleClass().addAll("btn-teal", "btn-sm");
                cancelBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                doneBtn.setOnAction(e -> updateStatus(
                    getTableView().getItems().get(getIndex()), "completed"
                ));
                cancelBtn.setOnAction(e -> updateStatus(
                    getTableView().getItems().get(getIndex()), "cancelled"
                ));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null); return;
                }
                String status = getTableRow().getItem().getStatus();
                doneBtn.setVisible("scheduled".equals(status));
                cancelBtn.setVisible("scheduled".equals(status));
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadPage(int page) {
        currentPage = page;
        String q      = searchField.getText().trim();
        String status = statusFilter.getValue();
        String ep = "examinations.php?page=" + page + "&limit=" + PAGE_SIZE
            + (q.isEmpty() ? "" : "&q=" + q)
            + ("All".equals(status) ? "" : "&status=" + status.toLowerCase());

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get(ep);
            Platform.runLater(() -> {
                exams.clear();
                if (!resp.hasData()) { updatePagination(0, 1); return; }
                try {
                    JsonObject data = resp.getData().getAsJsonObject();
                    int total = data.get("total").getAsInt();
                    totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
                    Examination[] rows = ApiClient.fromJsonArray(data.get("examinations"), Examination[].class);
                    if (rows != null) exams.addAll(rows);
                    updatePagination(total, totalPages);
                } catch (Exception e) { e.printStackTrace(); }
            });
        });
        t.setDaemon(true); t.start();
    }

    private void loadStats() {
        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get("examinations.php?stats=1");
            Platform.runLater(() -> {
                if (!resp.hasData()) return;
                try {
                    JsonObject d = resp.getData().getAsJsonObject();
                    if (statAll != null)       statAll.setText(String.valueOf(d.get("total").getAsInt()));
                    if (statToday != null)     statToday.setText(String.valueOf(d.get("today").getAsInt()));
                    if (statScheduled != null) statScheduled.setText(String.valueOf(d.get("scheduled").getAsInt()));
                    if (statCompleted != null) statCompleted.setText(String.valueOf(d.get("completed").getAsInt()));
                } catch (Exception ignored) {}
            });
        });
        t.setDaemon(true); t.start();
    }

    private void updateStatus(Examination ex, String newStatus) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Update Status");
        confirm.setHeaderText("Mark as " + newStatus + "?");
        confirm.setContentText(ex.getType() + " — " + ex.getPname());
        if (confirm.showAndWait().orElse(null) != ButtonType.OK) return;

        Map<String, String> body = new HashMap<>();
        body.put("status", newStatus);
        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.put("examinations.php?id=" + ex.getId(), body);
            Platform.runLater(() -> {
                if (resp.isSuccess()) { loadPage(currentPage); loadStats(); }
                else new Alert(Alert.AlertType.ERROR, resp.getMessage()).showAndWait();
            });
        });
        t.setDaemon(true); t.start();
    }

    @FXML private void handleAdd() { showForm(); }
    @FXML private void handleSearch() { loadPage(1); }
    @FXML private void handleClear()  { searchField.clear(); statusFilter.setValue("All"); loadPage(1); }
    @FXML private void prevPage()     { if (currentPage > 1) loadPage(currentPage - 1); }
    @FXML private void nextPage()     { if (currentPage < totalPages) loadPage(currentPage + 1); }

    private void updatePagination(int total, int pages) {
        paginationLabel.setText("Showing " + exams.size() + " of " + total + " examinations");
        pageLabel.setText("Page " + currentPage + " / " + pages);
        prevBtn.setDisable(currentPage <= 1);
        nextBtn.setDisable(currentPage >= pages);
    }

    private void showForm() {
        // Load patients and doctors first
        Thread t = new Thread(() -> {
            ApiResponse pResp = ApiClient.get("patients.php?limit=200");
            ApiResponse dResp = ApiClient.get("doctors.php?limit=100");
            Platform.runLater(() -> openFormDialog(pResp, dResp));
        });
        t.setDaemon(true); t.start();
    }

    private void openFormDialog(ApiResponse pResp, ApiResponse dResp) {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Schedule Examination");
        dialog.setHeaderText("Schedule New Examination");
        ButtonType saveBtn = new ButtonType("Schedule", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color:#13203a;");
        dialog.getDialogPane().setPrefWidth(500);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(16));

        // Patient dropdown
        ComboBox<String> patientCb = new ComboBox<>();
        Map<String, Integer> patientMap = new LinkedHashMap<>();
        if (pResp.hasData()) {
            try {
                com.medicore.model.Patient[] pts = ApiClient.fromJsonArray(
                    pResp.getData().getAsJsonObject().get("patients"),
                    com.medicore.model.Patient[].class
                );
                if (pts != null) for (var p : pts) {
                    String label = p.getName() + " (" + p.getPatientNo() + ")";
                    patientMap.put(label, p.getId());
                    patientCb.getItems().add(label);
                }
            } catch (Exception ignored) {}
        }

        // Doctor dropdown
        ComboBox<String> doctorCb = new ComboBox<>();
        Map<String, Integer> doctorMap = new LinkedHashMap<>();
        if (dResp.hasData()) {
            try {
                com.medicore.model.Doctor[] docs = ApiClient.fromJsonArray(
                    dResp.getData().getAsJsonObject().get("doctors"),
                    com.medicore.model.Doctor[].class
                );
                if (docs != null) for (var d : docs) {
                    String label = d.getName() + " — " + d.getSpecialty();
                    doctorMap.put(label, d.getId());
                    doctorCb.getItems().add(label);
                }
            } catch (Exception ignored) {}
        }

        ComboBox<String> typeCb = new ComboBox<>(FXCollections.observableArrayList(
            "Routine Checkup", "Follow-up Consultation", "New Patient Consultation",
            "ECG / Stress Test", "Ultrasound", "X-Ray", "CT Scan", "MRI",
            "Blood Work / Lab", "Surgery Consultation", "Pre-Operative Assessment",
            "Post-Operative Review", "Oncology Review", "Emergency Visit", "Other"
        ));
        typeCb.setValue("Routine Checkup");

        TextField dateF = field(LocalDate.now().plusDays(1).toString(), "YYYY-MM-DD");
        TextField timeF = field("09:00", "HH:MM");
        TextField roomF = field("", "e.g. A-301, ER-02");
        ComboBox<String> durCb = new ComboBox<>(FXCollections.observableArrayList(
            "15 minutes", "30 minutes", "45 minutes",
            "1 hour", "1.5 hours", "2 hours"
        ));
        durCb.setValue("30 minutes");
        TextField notesF = field("", "Special instructions (optional)");

        styleCombo(patientCb); styleCombo(doctorCb); styleCombo(typeCb); styleCombo(durCb);

        int r = 0;
        grid.add(lbl("Patient *"),  0, r); grid.add(patientCb, 1, r++);
        grid.add(lbl("Doctor *"),   0, r); grid.add(doctorCb,  1, r++);
        grid.add(lbl("Type *"),     0, r); grid.add(typeCb,    1, r++);
        grid.add(lbl("Date *"),     0, r); grid.add(dateF,     1, r++);
        grid.add(lbl("Time *"),     0, r); grid.add(timeF,     1, r++);
        grid.add(lbl("Room *"),     0, r); grid.add(roomF,     1, r++);
        grid.add(lbl("Duration"),   0, r); grid.add(durCb,     1, r++);
        grid.add(lbl("Notes"),      0, r); grid.add(notesF,    1, r++);

        GridPane.setHgrow(patientCb, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            Map<String, String> body = new HashMap<>();
            body.put("patient_id", String.valueOf(patientMap.getOrDefault(patientCb.getValue(), 0)));
            body.put("doctor_id",  String.valueOf(doctorMap.getOrDefault(doctorCb.getValue(), 0)));
            body.put("type",          typeCb.getValue());
            body.put("scheduled_at",  dateF.getText().trim() + " " + timeF.getText().trim() + ":00");
            body.put("room",          roomF.getText().trim());
            body.put("duration_min",  durCb.getValue().contains("15") ? "15" :
                                      durCb.getValue().contains("30") ? "30" :
                                      durCb.getValue().contains("45") ? "45" :
                                      durCb.getValue().contains("1.5") ? "90" :
                                      durCb.getValue().contains("2") ? "120" : "60");
            body.put("notes", notesF.getText().trim());
            return body;
        });

        dialog.showAndWait().ifPresent(body -> {
            Thread t = new Thread(() -> {
                ApiResponse resp = ApiClient.post("examinations.php", body);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) { loadPage(currentPage); loadStats(); }
                    else new Alert(Alert.AlertType.ERROR, resp.getMessage()).showAndWait();
                });
            });
            t.setDaemon(true); t.start();
        });
    }

    private TextField field(String val, String prompt) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;-fx-border-radius:6;-fx-background-radius:6;-fx-padding:7 10;");
        return tf;
    }
    private Label lbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:#8899bb;-fx-font-size:11px;-fx-font-weight:bold;");
        return l;
    }
    private void styleCombo(ComboBox<?> cb) {
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle("-fx-background-color:#0d1a2e;-fx-border-color:#1e3050;-fx-border-radius:6;-fx-background-radius:6;");
    }
}