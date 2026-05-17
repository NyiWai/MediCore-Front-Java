package com.medicore.controller;

import com.google.gson.JsonObject;
import com.medicore.api.ApiClient;
import com.medicore.api.ApiResponse;
import com.medicore.model.Doctor;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/** DoctorsController — lists doctors, shows status badges, handles delete. */
public class DoctorsController implements Initializable {

    @FXML private TextField  searchField;
    @FXML private TableView<Doctor> table;
    @FXML private Label      paginationLabel;
    @FXML private Label      pageLabel;
    @FXML private Button     prevBtn;
    @FXML private Button     nextBtn;

    @FXML private TableColumn<Doctor, String> colName;
    @FXML private TableColumn<Doctor, String> colLicense;
    @FXML private TableColumn<Doctor, String> colSpecialty;
    @FXML private TableColumn<Doctor, String> colDept;
    @FXML private TableColumn<Doctor, String> colPhone;
    @FXML private TableColumn<Doctor, String> colJoined;
    @FXML private TableColumn<Doctor, String> colStatus;
    @FXML private TableColumn<Doctor, Void>   colActions;

    private final ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private int currentPage = 1;
    private int totalPages  = 1;
    private static final int PAGE_SIZE = 15;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        table.setItems(doctors);
        loadPage(1);
    }

    private void setupColumns() {
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colLicense.setCellValueFactory(c -> c.getValue().licenseNoProperty());
        colSpecialty.setCellValueFactory(c -> c.getValue().specialtyProperty());
        colDept.setCellValueFactory(c -> c.getValue().deptNameProperty());
        colPhone.setCellValueFactory(c -> c.getValue().phoneProperty());
        colJoined.setCellValueFactory(c -> c.getValue().joinedDateProperty());
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());

        // Status badge
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s.replace("_", " ").toUpperCase());
                String cls = switch (s) {
                    case "active"   -> "badge-active";
                    case "on_leave" -> "badge-scheduled";
                    default         -> "badge-inactive";
                };
                badge.getStyleClass().add(cls);
                setGraphic(badge);
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            final Button delBtn = new Button("Remove");
            final HBox   box    = new HBox(6, delBtn);
            {
                delBtn.getStyleClass().addAll("btn-danger", "btn-sm");
                delBtn.setOnAction(e -> handleDelete(
                    getTableView().getItems().get(getIndex())
                ));
            }
            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadPage(int page) {
        currentPage = page;
        String q = searchField.getText().trim();
        String url = "doctors.php?page=" + page + "&limit=" + PAGE_SIZE
                   + (q.isEmpty() ? "" : "&q=" + q);

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.get(url);
            Platform.runLater(() -> {
                doctors.clear();
                if (!resp.hasData()) { updatePagination(0, 1); return; }
                try {
                    JsonObject data = resp.getData().getAsJsonObject();
                    int total = data.get("total").getAsInt();
                    totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
                    Doctor[] rows = ApiClient.fromJsonArray(data.get("doctors"), Doctor[].class);
                    if (rows != null) doctors.addAll(rows);
                    updatePagination(total, totalPages);
                } catch (Exception e) { e.printStackTrace(); }
            });
        });
        t.setDaemon(true);
        t.start();
    }

    private void updatePagination(int total, int pages) {
        paginationLabel.setText("Showing " + doctors.size() + " of " + total + " doctors");
        pageLabel.setText("Page " + currentPage + " / " + pages);
        prevBtn.setDisable(currentPage <= 1);
        nextBtn.setDisable(currentPage >= pages);
    }

    private void handleDelete(Doctor d) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Remove Doctor");
        confirm.setHeaderText("Remove " + d.getName() + "?");
        confirm.setContentText("This will unlink the doctor from all examinations.");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        Thread t = new Thread(() -> {
            ApiResponse resp = ApiClient.delete("doctors.php?id=" + d.getId());
            Platform.runLater(() -> {
                if (resp.isSuccess()) loadPage(currentPage);
                else new Alert(Alert.AlertType.ERROR, resp.getMessage()).showAndWait();
            });
        });
        t.setDaemon(true);
        t.start();
    }

    @FXML private void handleSearch() { loadPage(1); }
    @FXML private void handleClear()  { searchField.clear(); loadPage(1); }
    @FXML private void prevPage()     { if (currentPage > 1) loadPage(currentPage - 1); }
    @FXML private void nextPage()     { if (currentPage < totalPages) loadPage(currentPage + 1); }
}
