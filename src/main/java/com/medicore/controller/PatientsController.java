package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.model.Patient;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * PatientsController — shows the patient list, handles search, add, and delete.
 */
public class PatientsController implements Initializable {

    @FXML private TextField  searchField;
    @FXML private TableView<Patient> table;
    @FXML private Label      paginationLabel;
    @FXML private Label      pageLabel;
    @FXML private Button     prevBtn;
    @FXML private Button     nextBtn;
    @FXML private Button     addBtn;

    // Table columns
    @FXML private TableColumn<Patient, String>  colNo;
    @FXML private TableColumn<Patient, String>  colName;
    @FXML private TableColumn<Patient, String>  colDob;
    @FXML private TableColumn<Patient, String>  colGender;
    @FXML private TableColumn<Patient, String>  colBlood;
    @FXML private TableColumn<Patient, String>  colPhone;
    @FXML private TableColumn<Patient, String>  colAllergy;
    @FXML private TableColumn<Patient, String>  colStatus;
    @FXML private TableColumn<Patient, Void>    colActions;

    private final ObservableList<Patient> patients = FXCollections.observableArrayList();
    private int currentPage = 1;
    private int totalPages  = 1;
    private int totalCount  = 0;
    private static final int PAGE_SIZE = 15;

    // ── Init ──────────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        table.setItems(patients);
        loadPage(1);
    }

    private void setupColumns() {
        colNo.setCellValueFactory(c -> c.getValue().patientNoProperty());
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colDob.setCellValueFactory(c -> c.getValue().dobProperty());
        colGender.setCellValueFactory(c -> c.getValue().genderProperty());
        colBlood.setCellValueFactory(c -> c.getValue().bloodTypeProperty());
        colPhone.setCellValueFactory(c -> c.getValue().phoneProperty());
        colAllergy.setCellValueFactory(c -> c.getValue().allergiesProperty());
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());

        // Style the status column with colored labels
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setGraphic(null); return; }
                Label badge = new Label(status.toUpperCase());
                badge.getStyleClass().add(
                    "active".equals(status) ? "badge-active" : "badge-inactive"
                );
                setGraphic(badge);
            }
        });

        // Action buttons column
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button viewBtn   = new Button("View");
            final Button deleteBtn = new Button("Delete");
            final HBox   box       = new HBox(6, viewBtn, deleteBtn);

            {
                viewBtn.getStyleClass().addAll("btn-ghost", "btn-sm");
                deleteBtn.getStyleClass().addAll("btn-danger", "btn-sm");

                viewBtn.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    showPatientDetail(p);
                });
                deleteBtn.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    handleDelete(p);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // ── Data loading ──────────────────────────────────────────────────────

    private void loadPage(int page) {
        currentPage = page;
        table.setPlaceholder(new Label("Loading…"));

        String query = searchField.getText().trim();
        String endpoint = "patients.php?page=" + page
                        + "&limit=" + PAGE_SIZE
                        + (query.isEmpty() ? "" : "&q=" + query);

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get(endpoint);
            Platform.runLater(() -> applyResponse(resp));
        });
        t.setDaemon(true);
        t.start();
    }

    private void applyResponse(ApiResponse resp) {
        patients.clear();
        if (!resp.hasData()) {
            table.setPlaceholder(new Label("No patients found."));
            updatePagination(0, 1);
            return;
        }

        try {
            JsonObject data = resp.getData().getAsJsonObject();
            totalCount = data.get("total").getAsInt();
            totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

            Patient[] rows = ApiClient.fromJsonArray(
                data.get("patients"), Patient[].class
            );
            if (rows != null) {
                patients.addAll(rows);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        updatePagination(totalCount, totalPages);
        table.setPlaceholder(new Label("No patients found."));
    }

    private void updatePagination(int total, int pages) {
        paginationLabel.setText("Showing " + patients.size() + " of " + total + " patients");
        pageLabel.setText("Page " + currentPage + " / " + pages);
        prevBtn.setDisable(currentPage <= 1);
        nextBtn.setDisable(currentPage >= pages);
    }

    // ── Actions ───────────────────────────────────────────────────────────

    @FXML private void handleSearch() { loadPage(1); }
    @FXML private void handleClear()  { searchField.clear(); loadPage(1); }
    @FXML private void prevPage()     { if (currentPage > 1) loadPage(currentPage - 1); }
    @FXML private void nextPage()     { if (currentPage < totalPages) loadPage(currentPage + 1); }

    @FXML
    private void handleAdd() {
        showPatientForm(null);
    }

    private void handleDelete(Patient p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Patient");
        confirm.setHeaderText("Delete " + p.getName() + "?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.delete("patients.php?id=" + p.getId());
            Platform.runLater(() -> {
                if (resp.isSuccess()) {
                    loadPage(currentPage);
                } else {
                    showAlert("Delete Failed", resp.getMessage(), Alert.AlertType.ERROR);
                }
            });
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Patient detail dialog ─────────────────────────────────────────────

    private void showPatientDetail(Patient p) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Patient Detail");
        dialog.setHeaderText(p.getName() + "  (" + p.getPatientNo() + ")");
        dialog.setContentText(
            "DOB: " + p.getDob() + "\n" +
            "Gender: " + p.getGender() + "   Blood: " + p.getBloodType() + "\n" +
            "Phone: " + p.getPhone() + "\n" +
            "Email: " + (p.getEmail() != null ? p.getEmail() : "—") + "\n" +
            "Address: " + p.getAddress() + "\n" +
            "Emergency: " + p.getEmergencyContact() + "  " + p.getEmergencyPhone() + "\n" +
            "Allergies: " + p.getAllergies() + "\n" +
            "Status: " + p.getStatus()
        );
        dialog.showAndWait();
    }

    // ── Add / Edit patient form dialog ────────────────────────────────────

    private void showPatientForm(Patient existing) {
        boolean isEdit = (existing != null);

        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Edit Patient" : "Register New Patient");
        dialog.setHeaderText(isEdit ? "Edit: " + existing.getName() : "Register New Patient");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color:#13203a;");

        // Form fields
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField nameF  = field(isEdit ? existing.getName()  : "", "Full name");
        TextField dobF   = field(isEdit ? existing.getDob()   : "", "YYYY-MM-DD");
        ComboBox<String> genderCb = combo("M", "F", "Other");
        ComboBox<String> bloodCb  = combo("A+","A-","B+","B-","AB+","AB-","O+","O-");
        TextField phoneF = field(isEdit ? existing.getPhone() : "", "0812-xxxx-xxxx");
        TextField emailF = field(isEdit ? (existing.getEmail()!=null?existing.getEmail():"") : "", "email@domain.com");
        TextField addrF  = field(isEdit ? existing.getAddress() : "", "Full address");
        TextField ecF    = field(isEdit ? existing.getEmergencyContact() : "", "Contact name");
        TextField epF    = field(isEdit ? existing.getEmergencyPhone()   : "", "0812-xxxx-xxxx");
        TextField allerF = field(isEdit ? existing.getAllergies() : "None", "e.g. Penicillin or None");

        if (isEdit) {
            genderCb.setValue(existing.getGender());
            bloodCb.setValue(existing.getBloodType());
        }

        int r = 0;
        grid.add(lbl("Full Name *"),        0, r); grid.add(nameF,    1, r++);
        grid.add(lbl("Date of Birth *"),    0, r); grid.add(dobF,     1, r++);
        grid.add(lbl("Gender *"),           0, r); grid.add(genderCb, 1, r++);
        grid.add(lbl("Blood Type *"),       0, r); grid.add(bloodCb,  1, r++);
        grid.add(lbl("Phone *"),            0, r); grid.add(phoneF,   1, r++);
        grid.add(lbl("Email"),              0, r); grid.add(emailF,   1, r++);
        grid.add(lbl("Address *"),          0, r); grid.add(addrF,    1, r++);
        grid.add(lbl("Emergency Contact *"),0, r); grid.add(ecF,      1, r++);
        grid.add(lbl("Emergency Phone *"),  0, r); grid.add(epF,      1, r++);
        grid.add(lbl("Allergies *"),        0, r); grid.add(allerF,   1, r++);

        GridPane.setHgrow(nameF, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(520);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                Patient result = new Patient();
                result.setName(nameF.getText().trim());
                result.setDob(dobF.getText().trim());
                result.setGender(genderCb.getValue());
                result.setBloodType(bloodCb.getValue());
                result.setPhone(phoneF.getText().trim());
                result.setEmail(emailF.getText().trim());
                result.setAddress(addrF.getText().trim());
                result.setEmergencyContact(ecF.getText().trim());
                result.setEmergencyPhone(epF.getText().trim());
                result.setAllergies(allerF.getText().trim());
                return result;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> savePatient(p, isEdit ? existing.getId() : -1));
    }

    private void savePatient(Patient p, int id) {
        Thread t = new Thread(() -> {
            ApiResponse resp = (id > 0)
                ? ApiClient.put("patients.php?id=" + id, p)
                : ApiClient.post("patients.php", p);

            Platform.runLater(() -> {
                if (resp.isSuccess()) {
                    loadPage(currentPage);
                } else {
                    showAlert("Save Failed", resp.getMessage(), Alert.AlertType.ERROR);
                }
            });
        });
        t.setDaemon(true);
        t.start();
    }

    // ── Form helpers ──────────────────────────────────────────────────────

    private TextField field(String value, String prompt) {
        TextField tf = new TextField(value);
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;-fx-border-radius:6;-fx-background-radius:6;-fx-padding:7 10;");
        return tf;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:#8899bb;-fx-font-size:11px;-fx-font-weight:bold;");
        return l;
    }

    @SafeVarargs
    private <T> ComboBox<T> combo(T... items) {
        ComboBox<T> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setStyle("-fx-background-color:#0d1a2e;-fx-border-color:#1e3050;-fx-border-radius:6;");
        if (items.length > 0) cb.setValue(items[0]);
        return cb;
    }

    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
