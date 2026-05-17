package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.model.MedicalRecord;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;

public class RecordsController implements Initializable {

    @FXML private TextField searchField;
    @FXML private TableView<MedicalRecord> table;
    @FXML private Label  paginationLabel;
    @FXML private Label  pageLabel;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;

    @FXML private TableColumn<MedicalRecord, String> colPatient;
    @FXML private TableColumn<MedicalRecord, String> colDoctor;
    @FXML private TableColumn<MedicalRecord, String> colDate;
    @FXML private TableColumn<MedicalRecord, String> colComplaint;
    @FXML private TableColumn<MedicalRecord, String> colDiagnosis;
    @FXML private TableColumn<MedicalRecord, String> colBp;
    @FXML private TableColumn<MedicalRecord, String> colFollowUp;
    @FXML private TableColumn<MedicalRecord, Void>   colActions;

    private final ObservableList<MedicalRecord> records = FXCollections.observableArrayList();
    private int currentPage = 1, totalPages = 1;
    private static final int PAGE_SIZE = 15;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        table.setItems(records);
        loadPage(1);
    }

    private void setupColumns() {
        colPatient.setCellValueFactory(c -> c.getValue().patientNameProperty());
        colDoctor.setCellValueFactory(c -> c.getValue().doctorNameProperty());
        colDate.setCellValueFactory(c -> c.getValue().visitDateProperty());
        colComplaint.setCellValueFactory(c -> c.getValue().chiefComplaintProperty());
        colDiagnosis.setCellValueFactory(c -> c.getValue().diagnosisProperty());
        colBp.setCellValueFactory(c -> c.getValue().bpProperty());
        colFollowUp.setCellValueFactory(c -> c.getValue().followUpProperty());

        // Allergy warning on patient name column
        colPatient.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) { setText(null); setStyle(""); return; }
                setText(name);
                setStyle("-fx-text-fill:#e8f4ff;");
            }
        });

        // Follow-up badge
        colFollowUp.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String fu, boolean empty) {
                super.updateItem(fu, empty);
                if (empty || fu == null || fu.isBlank()) { setGraphic(null); setText("—"); return; }
                Label badge = new Label(fu);
                badge.getStyleClass().add("badge-scheduled");
                setGraphic(badge); setText(null);
            }
        });

        // Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button viewBtn = new Button("View");
            final HBox box = new HBox(6, viewBtn);
            {
                viewBtn.getStyleClass().addAll("btn-ghost", "btn-sm");
                viewBtn.setOnAction(e -> showDetail(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadPage(int page) {
        currentPage = page;
        String q = searchField.getText().trim();
        String ep = "records.php?page=" + page + "&limit=" + PAGE_SIZE
                  + (q.isEmpty() ? "" : "&q=" + q);
        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get(ep);
            Platform.runLater(() -> {
                records.clear();
                if (!resp.hasData()) { updatePagination(0, 1); return; }
                try {
                    JsonObject data = resp.getData().getAsJsonObject();
                    int total = data.get("total").getAsInt();
                    totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
                    MedicalRecord[] rows = ApiClient.fromJsonArray(data.get("records"), MedicalRecord[].class);
                    if (rows != null) records.addAll(rows);
                    updatePagination(total, totalPages);
                } catch (Exception e) { e.printStackTrace(); }
            });
        });
        t.setDaemon(true); t.start();
    }

    private void updatePagination(int total, int pages) {
        paginationLabel.setText("Showing " + records.size() + " of " + total + " records");
        pageLabel.setText("Page " + currentPage + " / " + pages);
        prevBtn.setDisable(currentPage <= 1);
        nextBtn.setDisable(currentPage >= pages);
    }

    private void showDetail(MedicalRecord r) {
        Alert dlg = new Alert(Alert.AlertType.INFORMATION);
        dlg.setTitle("Medical Record #" + r.getId());
        dlg.setHeaderText(r.getPname() + "  (" + r.getPatientNo() + ")");
        dlg.setContentText(
            "Visit Date : " + r.getVisitDate() + "\n" +
            "Doctor     : " + r.getDname() + "\n\n" +
            "Complaint  : " + nvl(r.getChiefComplaint()) + "\n" +
            "Diagnosis  : " + nvl(r.getDiagnosis()) + "\n" +
            "Treatment  : " + nvl(r.getTreatment()) + "\n\n" +
            "Prescription:\n" + nvl(r.getPrescription()) + "\n\n" +
            "Vitals     : BP " + nvl(r.getBp()) +
                         "  Pulse " + (r.getPulse()>0 ? r.getPulse()+" bpm" : "—") +
                         "  Temp " + (r.getTemp()>0 ? r.getTemp()+"°C" : "—") +
                         "  Wt " + (r.getWeight()>0 ? r.getWeight()+" kg" : "—") + "\n\n" +
            "Follow-up  : " + nvl(r.getFollowUp()) + "\n" +
            "Notes      : " + nvl(r.getNotes())
        );
        dlg.getDialogPane().setPrefWidth(520);
        dlg.showAndWait();
    }

    @FXML private void handleAdd() {
        Thread t = new Thread(() -> {
            ApiResponse pResp = ApiClient.get("patients.php?limit=200");
            ApiResponse dResp = ApiClient.get("doctors.php?limit=100");
            Platform.runLater(() -> openAddDialog(pResp, dResp));
        });
        t.setDaemon(true); t.start();
    }

    private void openAddDialog(ApiResponse pResp, ApiResponse dResp) {
        Dialog<Map<String,String>> dialog = new Dialog<>();
        dialog.setTitle("New Medical Record");
        dialog.setHeaderText("Create Medical Record");
        ButtonType saveBtn = new ButtonType("Save Record", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color:#13203a;");
        dialog.getDialogPane().setPrefWidth(540);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(16));

        ComboBox<String> patientCb = new ComboBox<>();
        Map<String, Integer> pMap = new LinkedHashMap<>();
        if (pResp.hasData()) {
            try {
                com.medicore.model.Patient[] pts = ApiClient.fromJsonArray(
                    pResp.getData().getAsJsonObject().get("patients"),
                    com.medicore.model.Patient[].class);
                if (pts != null) for (var p : pts) {
                    String lbl = p.getName() + " (" + p.getPatientNo() + ")";
                    pMap.put(lbl, p.getId()); patientCb.getItems().add(lbl);
                }
            } catch (Exception ignored) {}
        }

        ComboBox<String> doctorCb = new ComboBox<>();
        Map<String, Integer> dMap = new LinkedHashMap<>();
        if (dResp.hasData()) {
            try {
                com.medicore.model.Doctor[] docs = ApiClient.fromJsonArray(
                    dResp.getData().getAsJsonObject().get("doctors"),
                    com.medicore.model.Doctor[].class);
                if (docs != null) for (var d : docs) {
                    String lbl = d.getName() + " — " + d.getSpecialty();
                    dMap.put(lbl, d.getId()); doctorCb.getItems().add(lbl);
                }
            } catch (Exception ignored) {}
        }

        styleCombo(patientCb); styleCombo(doctorCb);

        TextField visitF     = field(LocalDate.now().toString(), "YYYY-MM-DD");
        TextField followF    = field("", "YYYY-MM-DD (optional)");
        TextField complaintF = field("", "Patient's main complaint");
        TextField diagF      = field("", "e.g. Hypertension Stage 1 (ICD: I10)");
        TextArea  treatF     = area("Describe treatment plan…");
        TextArea  rxF        = area("Drug · Dose · Frequency · Duration");
        TextField bpF        = field("", "120/80");
        TextField pulseF     = field("", "bpm");
        TextField tempF      = field("", "°C");
        TextField weightF    = field("", "kg");
        TextArea  notesF     = area("Additional notes…");

        int r = 0;
        grid.add(lbl("Patient *"),    0, r); grid.add(patientCb,  1, r++);
        grid.add(lbl("Doctor *"),     0, r); grid.add(doctorCb,   1, r++);
        grid.add(lbl("Visit Date *"), 0, r); grid.add(visitF,     1, r++);
        grid.add(lbl("Follow-up"),    0, r); grid.add(followF,    1, r++);
        grid.add(lbl("Complaint *"),  0, r); grid.add(complaintF, 1, r++);
        grid.add(lbl("Diagnosis *"),  0, r); grid.add(diagF,      1, r++);
        grid.add(lbl("Treatment *"),  0, r); grid.add(treatF,     1, r++);
        grid.add(lbl("Prescription"), 0, r); grid.add(rxF,        1, r++);
        grid.add(lbl("Blood Press."), 0, r); grid.add(bpF,        1, r++);
        grid.add(lbl("Pulse (bpm)"),  0, r); grid.add(pulseF,     1, r++);
        grid.add(lbl("Temp (°C)"),    0, r); grid.add(tempF,      1, r++);
        grid.add(lbl("Weight (kg)"),  0, r); grid.add(weightF,    1, r++);
        grid.add(lbl("Notes"),        0, r); grid.add(notesF,     1, r++);

        GridPane.setHgrow(patientCb, Priority.ALWAYS);
        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:#13203a;-fx-background:transparent;");
        sp.setPrefHeight(480);
        dialog.getDialogPane().setContent(sp);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            Map<String,String> body = new HashMap<>();
            body.put("patient_id",      String.valueOf(pMap.getOrDefault(patientCb.getValue(),0)));
            body.put("doctor_id",       String.valueOf(dMap.getOrDefault(doctorCb.getValue(),0)));
            body.put("visit_date",      visitF.getText().trim());
            body.put("follow_up",       followF.getText().trim());
            body.put("chief_complaint", complaintF.getText().trim());
            body.put("diagnosis",       diagF.getText().trim());
            body.put("treatment",       treatF.getText().trim());
            body.put("prescription",    rxF.getText().trim());
            body.put("bp",              bpF.getText().trim());
            body.put("pulse",           pulseF.getText().trim());
            body.put("temp",            tempF.getText().trim());
            body.put("weight",          weightF.getText().trim());
            body.put("notes",           notesF.getText().trim());
            return body;
        });

        dialog.showAndWait().ifPresent(body -> {
            Thread t = new Thread(() -> {
                ApiResponse resp = ApiClient.post("records.php", body);
                Platform.runLater(() -> {
                    if (resp.isSuccess()) loadPage(currentPage);
                    else new Alert(Alert.AlertType.ERROR, resp.getMessage()).showAndWait();
                });
            });
            t.setDaemon(true); t.start();
        });
    }

    @FXML private void handleSearch() { loadPage(1); }
    @FXML private void handleClear()  { searchField.clear(); loadPage(1); }
    @FXML private void prevPage()     { if (currentPage > 1) loadPage(currentPage - 1); }
    @FXML private void nextPage()     { if (currentPage < totalPages) loadPage(currentPage + 1); }

    private String nvl(String s) { return (s == null || s.isBlank()) ? "—" : s; }

    private TextField field(String val, String prompt) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;-fx-border-radius:6;-fx-background-radius:6;-fx-padding:7 10;");
        return tf;
    }
    private TextArea area(String prompt) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(2);
        ta.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;-fx-border-radius:6;-fx-background-radius:6;-fx-padding:7 10;");
        return ta;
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