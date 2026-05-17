package com.medicore.controller;

import com.google.gson.*;
import com.medicore.App;
import com.medicore.api.ApiResponse;
import com.medicore.api.PortalApiClient;
import com.medicore.util.PatientSession;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PatientPortalController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label     userInitials;
    @FXML private Label     userNameLabel;
    @FXML private Label     patientNoLabel;
    @FXML private Button    navHome;
    @FXML private Button    navService;
    @FXML private Button    navDoctors;
    @FXML private Button    navAppt;
    @FXML private Button    navRecords;
    @FXML private Button    navAccount;

    private List<Button> navBtns;

    // ── Hospital identity ─────────────────────────────────────────────────────
    private static final String HOSPITAL_NAME    = "MediCore General Hospital";
    private static final String HOSPITAL_TAGLINE = "Caring for Your Health, Every Step of the Way";
    private static final String HOSPITAL_ADDRESS = "Jl. Kesehatan No. 1, Jakarta Pusat 10110";
    private static final String HOSPITAL_PHONE   = "(021) 5500-1000";
    private static final String HOSPITAL_EMAIL   = "info@medicore.id";
    private static final String HOSPITAL_HOURS   = "Mon–Fri 07:00–21:00  ·  Sat–Sun 08:00–18:00  ·  Emergency 24/7";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        navBtns = List.of(navHome, navService, navDoctors, navAppt, navRecords, navAccount);
        PatientSession ps = PatientSession.getInstance();
        userInitials.setText(ps.getInitials());
        userNameLabel.setText(ps.getName());
        patientNoLabel.setText(ps.getPatientNo());
        goHome();
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    @FXML public void goHome()         { setNav(navHome);    buildHome(); }
    @FXML public void goServices()     { setNav(navService); buildServices(); }
    @FXML public void goDoctors()      { setNav(navDoctors); buildDoctors(null); }
    @FXML public void goAppointments() { setNav(navAppt);    buildAppointments(); }
    @FXML public void goRecords()      { setNav(navRecords); buildRecords(); }
    @FXML public void goAccount()      { setNav(navAccount); buildAccount(); }

    @FXML public void handleLogout() {
        new Thread(() -> PortalApiClient.delete("auth.php")).start();
        PatientSession.getInstance().logout();
        App.showPatientLogin();
    }

    private void setNav(Button active) {
        String off = "-fx-background-color:transparent;-fx-text-fill:#8899bb;-fx-background-radius:8;-fx-padding:8 16;-fx-font-size:13px;-fx-cursor:hand;-fx-border-color:transparent;";
        String on  = "-fx-background-color:rgba(0,198,184,.12);-fx-text-fill:#00c6b8;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 16;-fx-font-size:13px;-fx-cursor:hand;-fx-border-color:transparent;";
        navBtns.forEach(b -> b.setStyle(b == active ? on : off));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // HOME
    // ══════════════════════════════════════════════════════════════════════════
    private void buildHome() {
        PatientSession ps = PatientSession.getInstance();
        VBox root = new VBox(28);

        // ── Hero ──────────────────────────────────────────────────────────────
        VBox hero = new VBox(10);
        hero.setStyle("-fx-background-color:linear-gradient(to bottom right, #0d2137, #0d2a30);" +
                      "-fx-background-radius:20;-fx-border-color:#00c6b844;" +
                      "-fx-border-radius:20;-fx-padding:44 40;");
        Label greet  = label("Hello, " + ps.getFirstName() + "! 👋", 28, "#e8f4ff", true);
        Label tagline = label(HOSPITAL_TAGLINE, 14, "#00c6b8", false);
        Label hosp   = label("🏥  " + HOSPITAL_NAME, 13, "#8899bb", false);
        HBox heroBtns = new HBox(14);
        heroBtns.setStyle("-fx-padding:16 0 0 0;");
        heroBtns.getChildren().addAll(
            heroBtn("📅  Book Appointment", "#00c6b8", this::goDoctors),
            heroBtn("📋  My Appointments",  "#38bdf8", this::goAppointments),
            heroBtn("🩺  My Records",       "#e05c7a", this::goRecords),
            heroBtn("🏥  Our Services",     "#f0a500", this::goServices)
        );
        hero.getChildren().addAll(greet, tagline, hosp, heroBtns);

        // ── Hospital info strip ───────────────────────────────────────────────
        HBox infoStrip = new HBox(0);
        infoStrip.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:14;" +
                           "-fx-border-color:#1e3050;-fx-border-radius:14;");
        infoStrip.getChildren().addAll(
            infoTile("📍 Address",  HOSPITAL_ADDRESS, false),
            infoDivider(),
            infoTile("📞 Phone",    HOSPITAL_PHONE, false),
            infoDivider(),
            infoTile("✉ Email",    HOSPITAL_EMAIL, false),
            infoDivider(),
            infoTile("🕐 Hours",    HOSPITAL_HOURS, false)
        );

        // ── Patient health chips ──────────────────────────────────────────────
        HBox chips = new HBox(14);
        chips.getChildren().addAll(
            infoChip("🩸 Blood Type", nvl(ps.getBloodType(), "Not set"),    "#e05c7a"),
            infoChip("⚕ Allergies",  nvl(ps.getAllergies(),  "None known"), "#f0a500"),
            infoChip("📱 Phone",      nvl(ps.getPhone(),      "Not set"),    "#38bdf8"),
            infoChip("🆔 Patient No", ps.getPatientNo(),                     "#00c6b8")
        );

        // ── Why Choose Us ─────────────────────────────────────────────────────
        Label whyTitle = label("Why Choose MediCore?", 18, "#e8f4ff", true);
        FlowPane whyCards = new FlowPane(16, 16);
        String[][] whyItems = {
            {"🏆", "Accredited Facility",    "JCI-accredited with ISO 9001 quality certification"},
            {"👨‍⚕", "Expert Specialists",    "Over 60 board-certified doctors across 12 departments"},
            {"⚡", "Fast Service",           "Average wait time under 20 minutes for outpatient visits"},
            {"💻", "Digital Health",         "Online booking, e-prescriptions, and digital medical records"},
            {"🚑", "24/7 Emergency",         "Round-the-clock emergency and trauma care"},
            {"💊", "In-house Pharmacy",      "Fully stocked pharmacy open daily from 07:00 to 22:00"},
        };
        for (String[] w : whyItems) whyCards.getChildren().add(whyChip(w[0], w[1], w[2]));

        // ── Services preview ──────────────────────────────────────────────────
        HBox servHead = new HBox();
        servHead.setAlignment(Pos.CENTER_LEFT);
        Label servTitle = label("Our Departments", 18, "#e8f4ff", true);
        Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
        servHead.getChildren().addAll(servTitle, gap, linkBtn("See all →", this::goServices));

        VBox servPreview = new VBox(12);
        Label loading = label("Loading departments…", 13, "#4a5f80", false);
        servPreview.getChildren().add(loading);
        new Thread(() -> {
            ApiResponse resp = PortalApiClient.get("services.php");
            Platform.runLater(() -> {
                servPreview.getChildren().clear();
                if (!resp.hasData()) return;
                try {
                    JsonArray depts = resp.getData().getAsJsonArray();
                    FlowPane fp = new FlowPane(14, 14);
                    for (int i = 0; i < Math.min(6, depts.size()); i++)
                        fp.getChildren().add(smallServiceCard(depts.get(i).getAsJsonObject()));
                    servPreview.getChildren().add(fp);
                } catch (Exception ignored) {}
            });
        }).start();

        // ── Testimonials / trust strip ────────────────────────────────────────
        Label trustTitle = label("Trusted by Thousands", 18, "#e8f4ff", true);
        HBox trustRow = new HBox(16);
        trustRow.getChildren().addAll(
            trustCard("⭐⭐⭐⭐⭐", "\"The doctors here are incredibly thorough and the online booking made everything so easy.\"", "— Budi S., Cardiology Patient"),
            trustCard("⭐⭐⭐⭐⭐", "\"Quick, professional, and the digital records mean I always have my history with me.\"",    "— Dewi R., Pediatrics"),
            trustCard("⭐⭐⭐⭐⭐", "\"Best hospital experience I have had. Clean, modern, and the staff genuinely cares.\"",     "— Ahmad F., Orthopedics")
        );

        root.getChildren().addAll(hero, infoStrip, chips, whyTitle, whyCards,
                                   servHead, servPreview, trustTitle, trustRow);
        setContent(root);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SERVICES  — real data from DB
    // ══════════════════════════════════════════════════════════════════════════
    private void buildServices() {
        VBox root = new VBox(24);

        VBox header = new VBox(8);
        header.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16;-fx-padding:28 28 24 28;");
        header.getChildren().addAll(
            label("Our Hospital Services", 24, "#e8f4ff", true),
            label("Browse our departments, see who treats what, and book directly with a specialist.", 13, "#8899bb", false)
        );

        // Stats — will be updated from real DB counts
        HBox stats = new HBox(16);
        Label docStatLbl  = label("…", 22, "#00c6b8", true);
        Label deptStatLbl = label("…", 22, "#38bdf8", true);
        stats.getChildren().addAll(
            buildStatPillWithLabel(docStatLbl,  "Active Doctors"),
            buildStatPillWithLabel(deptStatLbl, "Departments"),
            statPill("200+", "Beds Available"),
            statPill("24/7", "Emergency Care"),
            statPill("10K+", "Patients Served")
        );

        Label deptTitle = label("Departments & Specialists", 16, "#e8f4ff", true);
        VBox deptArea   = new VBox(20);
        Label loading   = label("Loading from database…", 13, "#4a5f80", false);
        deptArea.getChildren().add(loading);

        new Thread(() -> {
            ApiResponse resp = PortalApiClient.get("services.php");
            Platform.runLater(() -> {
                deptArea.getChildren().clear();
                if (!resp.hasData()) {
                    deptArea.getChildren().add(label("Could not load departments.", 13, "#e05c7a", false));
                    return;
                }
                try {
                    JsonArray depts = resp.getData().getAsJsonArray();

                    // Update real stats
                    int totalDocs = 0;
                    for (JsonElement el : depts)
                        totalDocs += el.getAsJsonObject().get("doctor_count").getAsInt();
                    docStatLbl.setText(String.valueOf(totalDocs));
                    deptStatLbl.setText(String.valueOf(depts.size()));

                    for (JsonElement el : depts) {
                        deptArea.getChildren().add(deptSection(el.getAsJsonObject()));
                    }
                } catch (Exception e) { e.printStackTrace(); }
            });
        }).start();

        // Health tips
        Label tipsTitle = label("Health & Wellness Tips", 16, "#e8f4ff", true);
        FlowPane tips   = new FlowPane(16, 16);
        String[][] tipData = {
            {"💧","Stay Hydrated","Drink at least 8 glasses of water daily to support organ function."},
            {"🥗","Balanced Nutrition","Include vegetables, protein, and whole grains in every meal."},
            {"🏃","Regular Exercise","30 minutes of moderate activity 5 days a week reduces disease risk."},
            {"😴","Quality Sleep","7–9 hours of sleep per night is essential for immune health."},
            {"🧘","Manage Stress","Chronic stress weakens immunity. Try meditation or deep breathing."},
            {"🩺","Regular Check-ups","Annual health screening catches issues early when treatment is easiest."},
        };
        for (String[] t : tipData) tips.getChildren().add(tipCard(t[0], t[1], t[2]));

        root.getChildren().addAll(header, stats, deptTitle, deptArea, tipsTitle, tips);
        setContent(root);
    }

    /** One full department section: header + conditions + doctor list */
    private Node deptSection(JsonObject d) {
        VBox card = new VBox(14);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;-fx-border-color:#1e3050;" +
                      "-fx-border-radius:16;-fx-border-width:1;-fx-padding:22;");

        String icon = safeStr(d, "icon", "🏥");
        String name = safeStr(d, "name", "Department");
        String desc = safeStr(d, "description", "");
        int docCount = d.has("doctor_count") ? d.get("doctor_count").getAsInt() : 0;

        // Header row
        HBox hdr = new HBox(12);
        hdr.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size:28px;-fx-background-color:#00c6b820;" +
                         "-fx-background-radius:10;-fx-padding:8 10;");
        VBox hdrText = new VBox(3);
        hdrText.getChildren().addAll(
            label(name, 17, "#e8f4ff", true),
            label(docCount + " specialist" + (docCount != 1 ? "s" : "") + " available", 12, "#00c6b8", false)
        );
        Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
        Button findBtn = new Button("Find Doctor →");
        findBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;" +
                         "-fx-background-radius:8;-fx-padding:7 16;-fx-cursor:hand;-fx-font-size:12px;");
        int deptId = d.has("id") ? d.get("id").getAsInt() : 0;
        findBtn.setOnAction(e -> { setNav(navDoctors); buildDoctors(deptId > 0 ? deptId : null); });
        hdr.getChildren().addAll(iconLbl, hdrText, gap, findBtn);
        card.getChildren().add(hdr);

        // Description
        if (!desc.isBlank()) card.getChildren().add(label(desc, 13, "#8899bb", false));

        // Conditions tags
        if (d.has("conditions") && d.get("conditions").isJsonArray()) {
            FlowPane tags = new FlowPane(6, 6);
            tags.getChildren().add(label("Treats:", 11, "#4a5f80", true));
            for (JsonElement c : d.get("conditions").getAsJsonArray()) {
                Label tag = new Label(c.getAsString().trim());
                tag.setStyle("-fx-background-color:#1e3050;-fx-text-fill:#8899bb;" +
                             "-fx-background-radius:20;-fx-padding:3 10;-fx-font-size:11px;");
                tags.getChildren().add(tag);
            }
            card.getChildren().add(tags);
        }

        // Real doctor list from DB
        if (d.has("doctors") && d.get("doctors").isJsonArray()) {
            JsonArray docs = d.get("doctors").getAsJsonArray();
            if (docs.size() > 0) {
                Separator sep = new Separator();
                sep.setStyle("-fx-background-color:#1e3050;");
                card.getChildren().add(sep);
                card.getChildren().add(label("Our Specialists", 12, "#4a5f80", true));

                FlowPane docRow = new FlowPane(10, 10);
                for (JsonElement el : docs) {
                    JsonObject doc = el.getAsJsonObject();
                    docRow.getChildren().add(miniDoctorChip(doc));
                }
                card.getChildren().add(docRow);
            }
        }

        return card;
    }

    /** Small inline doctor chip shown inside dept section */
    private Node miniDoctorChip(JsonObject doc) {
        HBox chip = new HBox(8);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:10;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:10;-fx-padding:8 14;-fx-cursor:hand;");

        String initials = safeStr(doc, "initials", "DR");
        StackPane av = new StackPane();
        av.setMinSize(32, 32); av.setMaxSize(32, 32);
        av.setStyle("-fx-background-color:#1e3050;-fx-background-radius:50%;");
        av.getChildren().add(label(initials.substring(0, Math.min(2, initials.length())), 11, "#00c6b8", true));

        VBox info = new VBox(2);
        info.getChildren().addAll(
            label(safeStr(doc, "name", "Doctor"), 12, "#e8f4ff", true),
            label(safeStr(doc, "specialty", ""), 10, "#4a5f80", false)
        );
        chip.getChildren().addAll(av, info);

        // Click chip → book
        int docId = doc.has("id") ? doc.get("id").getAsInt() : 0;
        String docName = safeStr(doc, "name", "Doctor");
        String docSpec = safeStr(doc, "specialty", "");
        chip.setOnMouseClicked(e -> openBookingDialog(docId, docName, docSpec));
        chip.setOnMouseEntered(e -> chip.setStyle(chip.getStyle().replace("#0d1a2e", "#13203a")));
        chip.setOnMouseExited(e  -> chip.setStyle(chip.getStyle().replace("#13203a", "#0d1a2e")));

        return chip;
    }

    private Node buildStatPillWithLabel(Label valueLbl, String caption) {
        VBox v = new VBox(2);
        v.setAlignment(Pos.CENTER);
        v.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:12;" +
                   "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:14 20;");
        HBox.setHgrow(v, Priority.ALWAYS);
        Label cap = label(caption, 11, "#4a5f80", false);
        v.getChildren().addAll(valueLbl, cap);
        return v;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // FIND A DOCTOR
    // ══════════════════════════════════════════════════════════════════════════
    private void buildDoctors(Integer filterDeptId) {
        VBox root = new VBox(20);

        VBox header = new VBox(6);
        header.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16;-fx-padding:22 24;");
        header.getChildren().addAll(
            label("Find a Doctor", 22, "#e8f4ff", true),
            label("Search by name, specialty, or department and book directly online.", 13, "#8899bb", false)
        );

        // Search toolbar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        TextField search = styledField("Search by name or specialty…", 300);

        ComboBox<String> specFilter = new ComboBox<>();
        specFilter.setPromptText("All Specialties");
        styleCombo(specFilter, 200);

        Button searchBtn = tealBtn("Search");
        Button clearBtn  = ghostBtn("Clear");
        toolbar.getChildren().addAll(search, specFilter, searchBtn, clearBtn);

        FlowPane cards = new FlowPane(18, 18);
        Label status = label("Loading doctors…", 13, "#4a5f80", false);
        root.getChildren().addAll(header, toolbar, status);

        Runnable load = () -> {
            String q    = search.getText().trim();
            String spec = specFilter.getValue() != null && !specFilter.getValue().equals("All Specialties")
                          ? specFilter.getValue() : "";
            String ep   = "doctors.php?q=" + q + "&specialty=" + spec
                        + (filterDeptId != null ? "&dept_id=" + filterDeptId : "");
            new Thread(() -> {
                ApiResponse resp = PortalApiClient.get(ep);
                Platform.runLater(() -> {
                    root.getChildren().remove(status);
                    root.getChildren().remove(cards);
                    cards.getChildren().clear();
                    if (!resp.hasData()) {
                        root.getChildren().add(label("No doctors found.", 13, "#4a5f80", false));
                        return;
                    }
                    try {
                        JsonObject data = resp.getData().getAsJsonObject();
                        if (specFilter.getItems().isEmpty()) {
                            specFilter.getItems().add("All Specialties");
                            for (JsonElement s : data.get("specialties").getAsJsonArray())
                                specFilter.getItems().add(s.getAsString());
                        }
                        for (JsonElement el : data.get("doctors").getAsJsonArray())
                            cards.getChildren().add(doctorCard(el.getAsJsonObject()));
                        if (cards.getChildren().isEmpty())
                            root.getChildren().add(label("No doctors match your search.", 13, "#4a5f80", false));
                        else
                            root.getChildren().add(cards);
                    } catch (Exception ignored) {}
                });
            }).start();
        };

        searchBtn.setOnAction(e -> load.run());
        clearBtn.setOnAction(e -> { search.clear(); specFilter.setValue(null); load.run(); });
        load.run();
        setContent(root);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // BOOKING DIALOG  ← fixed notes + DatePicker
    // ══════════════════════════════════════════════════════════════════════════
    private void openBookingDialog(int doctorId, String doctorName, String specialty) {
        Dialog<Map<String, String>> dlg = new Dialog<>();
        dlg.setTitle("Book Appointment");
        dlg.setHeaderText(null);
        dlg.getDialogPane().setStyle("-fx-background-color:#13203a;");
        dlg.getDialogPane().setPrefWidth(500);

        ButtonType bookBtn = new ButtonType("Confirm Booking", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(bookBtn, ButtonType.CANCEL);

        // Style the Confirm button
        Platform.runLater(() -> {
            Button confirmBtn = (Button) dlg.getDialogPane().lookupButton(bookBtn);
            if (confirmBtn != null)
                confirmBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;" +
                                    "-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:9 20;");
        });

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color:#13203a;");

        // Doctor info banner
        HBox docBanner = new HBox(14);
        docBanner.setAlignment(Pos.CENTER_LEFT);
        docBanner.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:12;-fx-padding:14 16;");

        // Avatar
        StackPane av = new StackPane();
        av.setMinSize(48, 48); av.setMaxSize(48, 48);
        av.setStyle("-fx-background-color:#1e3050;-fx-background-radius:50%;");
        String ini = Arrays.stream(doctorName.split("\\s+"))
                           .filter(w -> !w.isEmpty())
                           .map(w -> String.valueOf(w.charAt(0)))
                           .limit(2).reduce("", String::concat).toUpperCase();
        Label avLbl = label(ini, 16, "#00c6b8", true);
        av.getChildren().add(avLbl);

        VBox docInfo = new VBox(3);
        docInfo.getChildren().addAll(
            label(doctorName, 14, "#e8f4ff", true),
            label(specialty, 12, "#00c6b8", false),
            label("🏥  " + HOSPITAL_NAME, 11, "#4a5f80", false)
        );
        docBanner.getChildren().addAll(av, docInfo);

        // Visit Type
        VBox typeBox = new VBox(6);
        typeBox.getChildren().add(fl("Visit Type *"));
        ComboBox<String> typeCb = new ComboBox<>(FXCollections.observableArrayList(
            "General Consultation",
            "Routine Checkup / Health Screening",
            "Follow-up Visit",
            "New Patient Visit",
            "Second Opinion",
            "Specialist Referral",
            "Pre-operative Assessment",
            "Post-operative Review",
            "Emergency Consultation",
            "Vaccination / Immunisation",
            "Lab Result Discussion",
            "Prescription Renewal"
        ));
        typeCb.setValue("General Consultation");
        typeCb.setMaxWidth(Double.MAX_VALUE);
        styleCombo(typeCb, -1);
        typeBox.getChildren().add(typeCb);

        // Date picker  ← proper DatePicker replacing TextField
        VBox dateBox = new VBox(6);
        dateBox.getChildren().add(fl("Preferred Date *"));
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                // Disable past dates and dates more than 60 days ahead
                setDisable(empty || date.isBefore(LocalDate.now().plusDays(1))
                           || date.isAfter(LocalDate.now().plusDays(60)));
            }
        });
        datePicker.setStyle(
            "-fx-background-color:#0d1a2e;" +
            "-fx-border-color:#1e3050;" +
            "-fx-border-radius:8;" +
            "-fx-background-radius:8;"
        );
        // Make the text field inside dark
        datePicker.getEditor().setStyle(
            "-fx-background-color:#0d1a2e;" +
            "-fx-text-fill:#e8f4ff;" +
            "-fx-prompt-text-fill:#4a5f80;" +
            "-fx-padding:8 10;" +
            "-fx-border-color:transparent;"
        );
        dateBox.getChildren().add(datePicker);

        // Time slot
        VBox timeBox = new VBox(6);
        timeBox.getChildren().add(fl("Preferred Time *"));
        ComboBox<String> timeCb = new ComboBox<>(FXCollections.observableArrayList(
            "07:00 — Early Morning",
            "07:30 — Early Morning",
            "08:00 — Morning",
            "08:30 — Morning",
            "09:00 — Morning",
            "09:30 — Morning",
            "10:00 — Morning",
            "10:30 — Morning",
            "11:00 — Late Morning",
            "11:30 — Late Morning",
            "13:00 — Afternoon",
            "13:30 — Afternoon",
            "14:00 — Afternoon",
            "14:30 — Afternoon",
            "15:00 — Afternoon",
            "15:30 — Late Afternoon",
            "16:00 — Late Afternoon",
            "16:30 — Late Afternoon"
        ));
        timeCb.setValue("09:00 — Morning");
        timeCb.setMaxWidth(Double.MAX_VALUE);
        styleCombo(timeCb, -1);
        timeBox.getChildren().add(timeCb);

        // Date and time in one row
        HBox dateTimeRow = new HBox(12);
        HBox.setHgrow(dateBox, Priority.ALWAYS);
        HBox.setHgrow(timeBox, Priority.ALWAYS);
        dateTimeRow.getChildren().addAll(dateBox, timeBox);

        // Insurance
        VBox insBox = new VBox(6);
        insBox.getChildren().add(fl("Payment / Insurance"));
        ComboBox<String> insCb = new ComboBox<>(FXCollections.observableArrayList(
            "Self Pay / Cash",
            "BPJS Kesehatan",
            "Mandiri Inhealth",
            "Asuransi Sinarmas",
            "Prudential",
            "AXA Mandiri",
            "Allianz",
            "Other Insurance"
        ));
        insCb.setValue("Self Pay / Cash");
        insCb.setMaxWidth(Double.MAX_VALUE);
        styleCombo(insCb, -1);
        insBox.getChildren().add(insCb);

        // Notes / symptoms  ← FIXED: dark background, light text
        VBox notesBox = new VBox(6);
        notesBox.getChildren().add(fl("Symptoms / Reason for Visit"));
        TextArea notesField = new TextArea();
        notesField.setPromptText("Describe your main symptoms or reason for visiting…\n\ne.g. I have been experiencing chest pain for 3 days, especially after exercise.");
        notesField.setPrefRowCount(4);
        notesField.setWrapText(true);
        notesField.setStyle(
            "-fx-background-color:#0d1a2e;" +
            "-fx-control-inner-background:#0d1a2e;" +
            "-fx-text-fill:#e8f4ff;" +
            "-fx-prompt-text-fill:#2a3f60;" +
            "-fx-border-color:#1e3050;" +
            "-fx-border-radius:8;" +
            "-fx-background-radius:8;" +
            "-fx-padding:10 12;" +
            "-fx-font-size:13px;"
        );
        notesBox.getChildren().add(notesField);

        // Notice label
        Label notice = new Label("⚕  For medical emergencies, please call " + HOSPITAL_PHONE + " or visit Emergency directly.");
        notice.setWrapText(true);
        notice.setStyle("-fx-text-fill:#4a5f80;-fx-font-size:11px;-fx-font-style:italic;" +
                        "-fx-background-color:#0d1a2e;-fx-background-radius:8;-fx-padding:10 12;");

        content.getChildren().addAll(docBanner, typeBox, dateTimeRow, insBox, notesBox, notice);
        dlg.getDialogPane().setContent(content);

        dlg.setResultConverter(btn -> {
            if (btn != bookBtn) return null;
            if (datePicker.getValue() == null) {
                showBookingError(dlg, "Please select a date.");
                return null;
            }
            Map<String, String> body = new HashMap<>();
            body.put("doctor_id",       String.valueOf(doctorId));
            body.put("type",             typeCb.getValue());
            body.put("scheduled_date",   datePicker.getValue().toString());
            // Extract time portion (before " —")
            String timeVal = timeCb.getValue().contains(" — ")
                             ? timeCb.getValue().split(" — ")[0]
                             : timeCb.getValue();
            body.put("scheduled_time",   timeVal);
            body.put("insurance",        insCb.getValue());
            body.put("notes",            notesField.getText().trim());
            return body;
        });

        dlg.showAndWait().ifPresent(body -> {
            if (body == null) return;
            new Thread(() -> {
                ApiResponse resp = PortalApiClient.post("appointments.php", body);
                Platform.runLater(() -> {
                    Alert result = new Alert(
                        resp.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR
                    );
                    result.setTitle(resp.isSuccess() ? "Booking Confirmed! ✅" : "Booking Failed");
                    result.setHeaderText(null);
                    result.setContentText(resp.isSuccess()
                        ? resp.getMessage() + "\n\nYour appointment has been scheduled. " +
                          "Please arrive 15 minutes early and bring your patient ID."
                        : resp.getMessage()
                    );
                    result.showAndWait();
                    if (resp.isSuccess()) { setNav(navAppt); buildAppointments(); }
                });
            }).start();
        });
    }

    private void showBookingError(Dialog<?> dlg, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MY APPOINTMENTS
    // ══════════════════════════════════════════════════════════════════════════
    private void buildAppointments() {
        VBox root = new VBox(20);

        VBox header = new VBox(6);
        header.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16;-fx-padding:22 24;");
        header.getChildren().addAll(
            label("My Appointments", 22, "#e8f4ff", true),
            label("View, manage, and cancel your scheduled visits.", 13, "#8899bb", false)
        );

        HBox tabs = new HBox(8);
        Button[] tabBtns = { tabBtn("📅  Upcoming"), tabBtn("🕐  Past"), tabBtn("📋  All") };
        tabs.getChildren().addAll(tabBtns);

        VBox listArea = new VBox(14);
        String[] filters = {"upcoming", "past", "all"};
        int[] activeTab  = {0};
        Runnable[] loaders = new Runnable[1];

        loaders[0] = () -> {
            listArea.getChildren().setAll(label("Loading…", 13, "#4a5f80", false));
            new Thread(() -> {
                ApiResponse resp = PortalApiClient.get("appointments.php?filter=" + filters[activeTab[0]]);
                Platform.runLater(() -> {
                    listArea.getChildren().clear();
                    if (!resp.hasData()) {
                        listArea.getChildren().add(emptyState(
                            activeTab[0] == 0 ? "No upcoming appointments.\nBook one by visiting Find a Doctor." :
                            "No past appointments found."
                        ));
                        return;
                    }
                    try {
                        JsonArray arr = resp.getData().getAsJsonArray();
                        if (arr.size() == 0) {
                            listArea.getChildren().add(emptyState(
                                activeTab[0] == 0 ? "No upcoming appointments.\nFind a doctor and book now!" :
                                "No past appointments found."
                            ));
                        } else {
                            for (JsonElement el : arr)
                                listArea.getChildren().add(appointmentCard(el.getAsJsonObject(), loaders[0]));
                        }
                    } catch (Exception ignored) {}
                });
            }).start();
        };

        for (int i = 0; i < tabBtns.length; i++) {
            final int idx = i;
            tabBtns[i].setOnAction(e -> {
                activeTab[0] = idx;
                for (Button b : tabBtns) b.setStyle(tabOffStyle());
                tabBtns[idx].setStyle(tabOnStyle());
                loaders[0].run();
            });
        }
        tabBtns[0].setStyle(tabOnStyle());
        loaders[0].run();

        root.getChildren().addAll(header, tabs, listArea);
        setContent(root);
    }

    private Node appointmentCard(JsonObject a, Runnable reload) {
        HBox card = new HBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:14;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:14;-fx-padding:18 20;");

        String raw = a.has("scheduled_at") ? a.get("scheduled_at").getAsString() : "";
        String dateStr = "—", timeStr = "", dayStr = "";
        try {
            LocalDateTime dt = LocalDateTime.parse(raw.replace(" ", "T"));
            dateStr = dt.format(DateTimeFormatter.ofPattern("dd MMM"));
            timeStr = dt.format(DateTimeFormatter.ofPattern("HH:mm"));
            dayStr  = dt.format(DateTimeFormatter.ofPattern("EEEE"));
        } catch (Exception ignored) {}

        VBox dateBox = new VBox(2);
        dateBox.setAlignment(Pos.CENTER);
        dateBox.setMinWidth(80); dateBox.setMaxWidth(80);
        dateBox.setStyle("-fx-background-color:#1e3050;-fx-background-radius:10;-fx-padding:10 8;");
        dateBox.getChildren().addAll(
            label(dateStr, 16, "#e8f4ff", true),
            label(timeStr, 12, "#00c6b8", true),
            label(dayStr,  10, "#4a5f80", false)
        );

        VBox info = new VBox(4);
        HBox.setHgrow(info, Priority.ALWAYS);
        String deptIcon = a.has("dept_icon") && !a.get("dept_icon").isJsonNull() ? a.get("dept_icon").getAsString() : "🏥";
        String doctor   = a.has("doctor_name") ? a.get("doctor_name").getAsString() : "—";
        String type     = a.has("type")        ? a.get("type").getAsString()        : "—";
        String dept     = a.has("dept_name")   && !a.get("dept_name").isJsonNull()  ? a.get("dept_name").getAsString() : "";
        String room     = a.has("room")        ? a.get("room").getAsString()        : "";
        info.getChildren().addAll(
            label(type, 14, "#e8f4ff", true),
            label("👨‍⚕  " + doctor, 12, "#8899bb", false),
            label(deptIcon + "  " + dept + (room.isBlank() || "TBA".equals(room) ? "" : "  ·  Room " + room), 11, "#4a5f80", false),
            label("🏥  " + HOSPITAL_NAME, 11, "#4a5f80", false)
        );

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        String status = a.has("status") ? a.get("status").getAsString() : "";
        Label badge = new Label(status.toUpperCase().replace("_", " "));
        badge.setStyle("-fx-background-radius:20;-fx-padding:4 12;-fx-font-size:11px;-fx-font-weight:bold;" +
            switch (status) {
                case "scheduled"  -> "-fx-background-color:rgba(56,189,248,.15);-fx-text-fill:#38bdf8;";
                case "completed"  -> "-fx-background-color:rgba(0,198,184,.15);-fx-text-fill:#00c6b8;";
                case "cancelled"  -> "-fx-background-color:rgba(224,92,122,.15);-fx-text-fill:#e05c7a;";
                default           -> "-fx-background-color:#1e3050;-fx-text-fill:#8899bb;";
            });
        right.getChildren().add(badge);

        if ("scheduled".equals(status)) {
            int apptId = a.get("id").getAsInt();
            Button cancelBtn = new Button("Cancel");
            cancelBtn.setStyle("-fx-background-color:transparent;-fx-text-fill:#e05c7a;" +
                               "-fx-border-color:#e05c7a44;-fx-border-radius:8;" +
                               "-fx-background-radius:8;-fx-padding:5 12;-fx-font-size:11px;-fx-cursor:hand;");
            cancelBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Cancel this appointment with " + doctor + "?\nThis action cannot be undone.",
                    ButtonType.YES, ButtonType.NO);
                confirm.setHeaderText("Cancel Appointment");
                confirm.showAndWait().ifPresent(bt -> {
                    if (bt == ButtonType.YES) new Thread(() -> {
                        PortalApiClient.delete("appointments.php?id=" + apptId);
                        Platform.runLater(reload);
                    }).start();
                });
            });
            right.getChildren().add(cancelBtn);
        }

        card.getChildren().addAll(dateBox, info, right);
        return card;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MY RECORDS
    // ══════════════════════════════════════════════════════════════════════════
    private void buildRecords() {
        VBox root = new VBox(20);

        VBox header = new VBox(6);
        header.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16;-fx-padding:22 24;");
        header.getChildren().addAll(
            label("My Medical Records", 22, "#e8f4ff", true),
            label("Your complete visit history at " + HOSPITAL_NAME + ".", 13, "#8899bb", false)
        );

        PatientSession ps = PatientSession.getInstance();
        if (ps.getAllergies() != null && !ps.getAllergies().isBlank() && !"None".equalsIgnoreCase(ps.getAllergies())) {
            Label allergyWarn = new Label("⚠  Known Allergies: " + ps.getAllergies() +
                                          " — Please inform your doctor before any procedure.");
            allergyWarn.setWrapText(true);
            allergyWarn.setStyle("-fx-text-fill:#e05c7a;-fx-font-size:12px;" +
                                 "-fx-background-color:rgba(224,92,122,.1);" +
                                 "-fx-background-radius:8;-fx-padding:10 14;");
            root.getChildren().addAll(header, allergyWarn);
        } else {
            root.getChildren().add(header);
        }

        Label loading = label("Loading records…", 13, "#4a5f80", false);
        root.getChildren().add(loading);

        new Thread(() -> {
            ApiResponse resp = PortalApiClient.get("records.php");
            Platform.runLater(() -> {
                root.getChildren().remove(loading);
                if (!resp.hasData()) { root.getChildren().add(emptyState("No medical records found.")); return; }
                try {
                    JsonArray arr = resp.getData().getAsJsonArray();
                    if (arr.size() == 0) {
                        root.getChildren().add(emptyState("No records yet.\nYour visit history will appear here after your first appointment."));
                    } else {
                        for (JsonElement el : arr) root.getChildren().add(recordCard(el.getAsJsonObject()));
                    }
                } catch (Exception ignored) {}
            });
        }).start();

        setContent(root);
    }

    private Node recordCard(JsonObject r) {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:14;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:14;-fx-padding:20;");

        String date   = r.has("visit_date")      ? r.get("visit_date").getAsString()      : "—";
        String doctor = r.has("doctor_name")     ? r.get("doctor_name").getAsString()     : "—";
        String spec   = r.has("specialty")       ? r.get("specialty").getAsString()       : "";
        String diag   = r.has("diagnosis")       ? r.get("diagnosis").getAsString()       : "—";
        String comp   = r.has("chief_complaint") ? r.get("chief_complaint").getAsString() : "";
        String treat  = r.has("treatment")       ? r.get("treatment").getAsString()       : "";
        String rx     = r.has("prescription")    ? r.get("prescription").getAsString()    : "";
        String fu     = r.has("follow_up") && !r.get("follow_up").isJsonNull() ? r.get("follow_up").getAsString() : "";

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox dateBox = new VBox(2);
        dateBox.setStyle("-fx-background-color:#1e3050;-fx-background-radius:8;-fx-padding:8 12;");
        dateBox.getChildren().addAll(label(date, 13, "#e8f4ff", true), label("Visit Date", 10, "#4a5f80", false));

        VBox diagBox = new VBox(2);
        HBox.setHgrow(diagBox, Priority.ALWAYS);
        diagBox.getChildren().addAll(label(diag, 15, "#00c6b8", true), label(spec, 11, "#4a5f80", false));

        Label docLbl = label("👨‍⚕  " + doctor, 12, "#8899bb", false);
        headerRow.getChildren().addAll(dateBox, diagBox, docLbl);
        card.getChildren().add(headerRow);

        if (!comp.isBlank())  card.getChildren().add(infoRow("Chief Complaint",  comp));
        if (!treat.isBlank()) card.getChildren().add(infoRow("Treatment Plan",   treat));
        if (!rx.isBlank())    card.getChildren().add(infoRow("Prescription (Rx)", rx));

        // Vitals
        HBox vitals = new HBox(16);
        vitals.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:8;-fx-padding:10 14;");
        String bp = r.has("bp") ? r.get("bp").getAsString() : "";
        if (!bp.isBlank()) vitals.getChildren().add(vitalChip("BP", bp + " mmHg"));
        JsonElement pulse = r.get("pulse"); if (pulse != null && !pulse.isJsonNull() && pulse.getAsInt() > 0) vitals.getChildren().add(vitalChip("Pulse",  pulse.getAsInt() + " bpm"));
        JsonElement temp  = r.get("temp");  if (temp  != null && !temp.isJsonNull()  && temp.getAsDouble()  > 0) vitals.getChildren().add(vitalChip("Temp",   temp.getAsDouble()  + " °C"));
        JsonElement wt    = r.get("weight");if (wt    != null && !wt.isJsonNull()    && wt.getAsDouble()    > 0) vitals.getChildren().add(vitalChip("Weight", wt.getAsDouble()    + " kg"));
        if (!vitals.getChildren().isEmpty()) card.getChildren().add(vitals);

        if (!fu.isBlank()) {
            Label fuLbl = new Label("📅  Follow-up scheduled: " + fu + "  —  Please make sure to keep this appointment.");
            fuLbl.setWrapText(true);
            fuLbl.setStyle("-fx-text-fill:#38bdf8;-fx-font-size:12px;" +
                           "-fx-background-color:rgba(56,189,248,.1);" +
                           "-fx-background-radius:8;-fx-padding:8 12;");
            card.getChildren().add(fuLbl);
        }

        return card;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MY ACCOUNT — view & edit profile, change password
    // ══════════════════════════════════════════════════════════════════════════
    private void buildAccount() {
        VBox root = new VBox(22);

        VBox header = new VBox(6);
        header.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16;-fx-padding:22 24;");
        header.getChildren().addAll(
            label("My Account", 22, "#e8f4ff", true),
            label("View your profile details, update contact information, and change your password.", 13, "#8899bb", false)
        );
        root.getChildren().add(header);

        Label loading = label("Loading profile…", 13, "#4a5f80", false);
        root.getChildren().add(loading);

        new Thread(() -> {
            ApiResponse resp = PortalApiClient.get("profile.php");
            Platform.runLater(() -> {
                root.getChildren().remove(loading);
                if (!resp.hasData()) {
                    root.getChildren().add(label("Could not load profile.", 13, "#e05c7a", false));
                    return;
                }
                try {
                    com.google.gson.JsonObject p = resp.getData().getAsJsonObject();
                    root.getChildren().addAll(
                        buildProfileCard(p),
                        buildEditForm(p),
                        buildPasswordForm()
                    );
                } catch (Exception e) { e.printStackTrace(); }
            });
        }).start();

        setContent(root);
    }

    private Node buildProfileCard(com.google.gson.JsonObject p) {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:16;-fx-padding:0;");

        // Top banner with avatar
        HBox banner = new HBox(18);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:16 16 0 0;-fx-padding:22 24;");

        PatientSession ps = PatientSession.getInstance();
        StackPane av = new StackPane();
        av.setMinSize(64, 64); av.setMaxSize(64, 64);
        av.setStyle("-fx-background-color:#00c6b8;-fx-background-radius:50%;");
        av.getChildren().add(label(ps.getInitials(), 22, "#0a1628", true));

        VBox avInfo = new VBox(4);
        avInfo.getChildren().addAll(
            label(safeStr(p, "name", "Patient"), 18, "#e8f4ff", true),
            label(safeStr(p, "patient_no", ""), 12, "#00c6b8", false),
            label("Member since " + safeStr(p, "registered_at", "").substring(0, Math.min(10, safeStr(p,"registered_at","").length())), 11, "#4a5f80", false)
        );
        banner.getChildren().addAll(av, avInfo);

        // Stat chips row
        HBox statsRow = new HBox(0);
        int appts   = p.has("appointment_count") ? p.get("appointment_count").getAsInt() : 0;
        int records = p.has("record_count")       ? p.get("record_count").getAsInt()       : 0;
        statsRow.getChildren().addAll(
            acctStatChip(String.valueOf(appts),   "Total Appointments", true),
            acctStatChip(String.valueOf(records), "Medical Records",    false)
        );

        // Info grid
        GridPane info = new GridPane();
        info.setHgap(24); info.setVgap(14);
        info.setPadding(new Insets(20, 24, 22, 24));

        String[][] fields = {
            {"Date of Birth",    safeStr(p, "dob",        "—")},
            {"Gender",           safeStr(p, "gender",     "—").equals("M") ? "Male" : safeStr(p,"gender","—").equals("F") ? "Female" : safeStr(p,"gender","—")},
            {"Blood Type",       safeStr(p, "blood_type", "—")},
            {"Email",            safeStr(p, "email",      "—")},
            {"Phone",            safeStr(p, "phone",      "—")},
            {"Allergies",        safeStr(p, "allergies",  "None")},
            {"Emergency Contact",safeStr(p, "emergency_contact", "—")},
            {"Emergency Phone",  safeStr(p, "emergency_phone",   "—")},
        };
        for (int i = 0; i < fields.length; i++) {
            VBox cell = new VBox(3);
            cell.getChildren().addAll(
                label(fields[i][0].toUpperCase(), 10, "#4a5f80", true),
                label(fields[i][1], 13, "#e8f4ff", false)
            );
            info.add(cell, i % 2, i / 2);
        }

        // Address full width
        VBox addrCell = new VBox(3);
        addrCell.getChildren().addAll(
            label("ADDRESS", 10, "#4a5f80", true),
            label(safeStr(p, "address", "—"), 13, "#e8f4ff", false)
        );
        GridPane.setColumnSpan(addrCell, 2);
        info.add(addrCell, 0, 4);

        card.getChildren().addAll(banner, statsRow, info);
        return card;
    }

    private Node acctStatChip(String value, String caption, boolean border) {
        VBox v = new VBox(3);
        v.setAlignment(Pos.CENTER);
        v.setStyle("-fx-padding:16 0;-fx-min-width:180;" +
                   (border ? "-fx-border-color:transparent #1e3050 transparent transparent;-fx-border-width:0 1 0 0;" : ""));
        HBox.setHgrow(v, Priority.ALWAYS);
        v.getChildren().addAll(label(value, 26, "#00c6b8", true), label(caption, 11, "#4a5f80", false));
        return v;
    }

    private Node buildEditForm(com.google.gson.JsonObject p) {
        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:16;-fx-padding:22 24;");
        card.getChildren().add(label("Edit Contact Information", 16, "#e8f4ff", true));
        card.getChildren().add(label("You can update your contact details and allergy information below.", 12, "#8899bb", false));

        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(12);

        TextField phoneF = editField(safeStr(p, "phone", ""), "e.g. 0812-1234-5678");
        TextField ecF    = editField(safeStr(p, "emergency_contact", ""), "Emergency contact name");
        TextField epF    = editField(safeStr(p, "emergency_phone", ""), "e.g. 0812-xxxx-xxxx");
        TextField allerF = editField(safeStr(p, "allergies", "None"), "e.g. Penicillin, Aspirin or None");
        TextArea  addrF  = new TextArea(safeStr(p, "address", ""));
        addrF.setPromptText("Your full residential address");
        addrF.setPrefRowCount(2);
        addrF.setWrapText(true);
        addrF.setStyle("-fx-background-color:#0d1a2e;-fx-control-inner-background:#0d1a2e;" +
                       "-fx-text-fill:#e8f4ff;-fx-prompt-text-fill:#2a3f60;" +
                       "-fx-border-color:#1e3050;-fx-border-radius:8;-fx-background-radius:8;-fx-padding:9 12;");

        int r = 0;
        grid.add(fl2("Phone *"),             0, r); grid.add(phoneF, 1, r++);
        grid.add(fl2("Emergency Contact *"), 0, r); grid.add(ecF,    1, r++);
        grid.add(fl2("Emergency Phone *"),   0, r); grid.add(epF,    1, r++);
        grid.add(fl2("Known Allergies *"),   0, r); grid.add(allerF, 1, r++);
        grid.add(fl2("Address *"),           0, r); grid.add(addrF,  1, r++);
        GridPane.setHgrow(phoneF, Priority.ALWAYS);
        GridPane.setHgrow(addrF,  Priority.ALWAYS);

        Label feedback = label("", 12, "#00c6b8", false);
        feedback.setVisible(false);

        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;" +
                         "-fx-background-radius:10;-fx-padding:10 24;-fx-cursor:hand;");
        saveBtn.setOnAction(e -> {
            String phone = phoneF.getText().trim();
            String addr  = addrF.getText().trim();
            String ec    = ecF.getText().trim();
            String ep    = epF.getText().trim();
            String aller = allerF.getText().trim();

            if (phone.isEmpty() || addr.isEmpty() || ec.isEmpty() || ep.isEmpty()) {
                feedback.setText("⚠  Please fill in all required fields.");
                feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#e05c7a;");
                feedback.setVisible(true);
                return;
            }
            saveBtn.setDisable(true);
            feedback.setText("Saving…"); feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#4a5f80;"); feedback.setVisible(true);

            Map<String, String> body = new HashMap<>();
            body.put("phone", phone); body.put("address", addr);
            body.put("emergency_contact", ec); body.put("emergency_phone", ep);
            body.put("allergies", aller);

            new Thread(() -> {
                ApiResponse resp = PortalApiClient.put("profile.php", body);
                Platform.runLater(() -> {
                    saveBtn.setDisable(false);
                    if (resp.isSuccess()) {
                        feedback.setText("✅  " + resp.getMessage());
                        feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#00c6b8;");
                        // Update session phone
                        PatientSession.getInstance().login(
                            PatientSession.getInstance().getToken(),
                            PatientSession.getInstance().getId(),
                            PatientSession.getInstance().getName(),
                            PatientSession.getInstance().getEmail(),
                            PatientSession.getInstance().getPatientNo(),
                            PatientSession.getInstance().getDob(),
                            PatientSession.getInstance().getGender(),
                            PatientSession.getInstance().getBloodType(),
                            phone,
                            aller
                        );
                    } else {
                        feedback.setText("⚠  " + resp.getMessage());
                        feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#e05c7a;");
                    }
                    feedback.setVisible(true);
                });
            }).start();
        });

        card.getChildren().addAll(grid, feedback, saveBtn);
        return card;
    }

    private Node buildPasswordForm() {
        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:16;-fx-padding:22 24;");
        card.getChildren().add(label("Change Password", 16, "#e8f4ff", true));
        card.getChildren().add(label("Choose a strong password of at least 6 characters.", 12, "#8899bb", false));

        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(12);

        PasswordField currF  = passField("Current password");
        PasswordField newF   = passField("New password (min 6 characters)");
        PasswordField confF  = passField("Confirm new password");

        grid.add(fl2("Current Password *"), 0, 0); grid.add(currF, 1, 0);
        grid.add(fl2("New Password *"),     0, 1); grid.add(newF,  1, 1);
        grid.add(fl2("Confirm Password *"), 0, 2); grid.add(confF, 1, 2);
        GridPane.setHgrow(currF, Priority.ALWAYS);

        Label feedback = label("", 12, "#e05c7a", false);
        feedback.setVisible(false);

        Button changeBtn = new Button("Change Password");
        changeBtn.setStyle("-fx-background-color:#e05c7a;-fx-text-fill:#ffffff;-fx-font-weight:bold;" +
                           "-fx-background-radius:10;-fx-padding:10 24;-fx-cursor:hand;");
        changeBtn.setOnAction(e -> {
            String curr = currF.getText().trim();
            String np   = newF.getText().trim();
            String cf   = confF.getText().trim();
            if (curr.isEmpty() || np.isEmpty() || cf.isEmpty()) {
                feedback.setText("⚠  All password fields are required."); feedback.setVisible(true); return;
            }
            if (np.length() < 6) {
                feedback.setText("⚠  New password must be at least 6 characters."); feedback.setVisible(true); return;
            }
            if (!np.equals(cf)) {
                feedback.setText("⚠  New passwords do not match."); feedback.setVisible(true); return;
            }
            changeBtn.setDisable(true);
            feedback.setText("Updating…"); feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#4a5f80;"); feedback.setVisible(true);

            Map<String, String> body = new HashMap<>();
            body.put("current_password", curr);
            body.put("new_password",     np);
            body.put("confirm_password", cf);

            new Thread(() -> {
                ApiResponse resp = PortalApiClient.put("profile.php", body);
                Platform.runLater(() -> {
                    changeBtn.setDisable(false);
                    if (resp.isSuccess()) {
                        currF.clear(); newF.clear(); confF.clear();
                        feedback.setText("✅  Password changed successfully.");
                        feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#00c6b8;");
                    } else {
                        feedback.setText("⚠  " + resp.getMessage());
                        feedback.setStyle("-fx-font-size:12px;-fx-text-fill:#e05c7a;");
                    }
                    feedback.setVisible(true);
                });
            }).start();
        });

        card.getChildren().addAll(grid, feedback, changeBtn);
        return card;
    }

    private TextField editField(String val, String prompt) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;" +
                    "-fx-border-radius:8;-fx-background-radius:8;-fx-padding:9 12;-fx-font-size:13px;");
        return tf;
    }

    private PasswordField passField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle("-fx-background-color:#0d1a2e;-fx-text-fill:#e8f4ff;-fx-border-color:#1e3050;" +
                    "-fx-border-radius:8;-fx-background-radius:8;-fx-padding:9 12;-fx-font-size:13px;");
        return pf;
    }

    private Label fl2(String text) {
        Label l = new Label(text);
        l.setMinWidth(160);
        l.setStyle("-fx-text-fill:#8899bb;-fx-font-size:11px;-fx-font-weight:bold;");
        return l;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Component builders
    // ══════════════════════════════════════════════════════════════════════════
    private void setContent(Node n) { contentArea.getChildren().setAll(n); }

    private Label label(String text, int size, String color, boolean bold) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:" + size + "px;-fx-text-fill:" + color + ";" + (bold ? "-fx-font-weight:bold;" : ""));
        l.setWrapText(true);
        return l;
    }

    private Button heroBtn(String text, String color, Runnable action) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";-fx-text-fill:#0a1628;-fx-font-weight:bold;" +
                   "-fx-background-radius:12;-fx-padding:11 20;-fx-font-size:13px;-fx-cursor:hand;");
        b.setOnAction(e -> action.run());
        return b;
    }

    private Node infoTile(String key, String val, boolean last) {
        VBox tile = new VBox(3);
        tile.setPadding(new Insets(14, 20, 14, 20));
        HBox.setHgrow(tile, Priority.ALWAYS);
        tile.getChildren().addAll(label(key, 10, "#4a5f80", true), label(val, 12, "#e8f4ff", false));
        return tile;
    }

    private Node infoDivider() {
        Region r = new Region();
        r.setMinWidth(1); r.setMaxWidth(1);
        r.setStyle("-fx-background-color:#1e3050;");
        return r;
    }

    private Node infoChip(String key, String val, String color) {
        VBox chip = new VBox(3);
        chip.setStyle("-fx-background-color:#13203a;-fx-background-radius:12;-fx-border-color:" + color + "44;" +
                      "-fx-border-radius:12;-fx-padding:12 16;-fx-min-width:140;");
        chip.getChildren().addAll(label(key, 10, "#4a5f80", true), label(val, 14, color, true));
        HBox.setHgrow(chip, Priority.ALWAYS);
        return chip;
    }

    private Node whyChip(String icon, String title, String desc) {
        VBox card = new VBox(6);
        card.setPrefWidth(260);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:12;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:16;");
        card.getChildren().addAll(
            label(icon + "  " + title, 13, "#e8f4ff", true),
            label(desc, 12, "#8899bb", false)
        );
        return card;
    }

    private Node trustCard(String stars, String quote, String attr) {
        VBox card = new VBox(8);
        card.setPrefWidth(300);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:12;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:18;");
        card.getChildren().addAll(
            label(stars, 14, "#f0a500", false),
            label(quote, 12, "#8899bb", false),
            label(attr, 11, "#4a5f80", false)
        );
        return card;
    }

    private Node statPill(String value, String label) {
        VBox v = new VBox(2);
        v.setAlignment(Pos.CENTER);
        v.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:12;" +
                   "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:14 20;");
        HBox.setHgrow(v, Priority.ALWAYS);
        v.getChildren().addAll(
            this.label(value, 22, "#00c6b8", true),
            this.label(label, 11, "#4a5f80", false)
        );
        return v;
    }

    private Node tipCard(String icon, String title, String desc) {
        VBox card = new VBox(6);
        card.setPrefWidth(240);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:12;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:16;");
        card.getChildren().addAll(
            label(icon + "  " + title, 13, "#e8f4ff", true),
            label(desc, 12, "#8899bb", false)
        );
        return card;
    }

    private Node serviceCard(JsonObject d) {
        VBox card = new VBox(10);
        card.setPrefWidth(310);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:16;-fx-border-width:1;-fx-padding:20;-fx-cursor:hand;");
        String icon = safeStr(d, "icon", "🏥");
        String name = safeStr(d, "name", "Department");
        String desc = safeStr(d, "description", "");
        int docs    = d.has("doctor_count") ? d.get("doctor_count").getAsInt() : 0;

        HBox hdr = new HBox(10);
        hdr.setAlignment(Pos.CENTER_LEFT);
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size:24px;-fx-background-color:#00c6b822;-fx-background-radius:10;-fx-padding:8;");
        VBox ht = new VBox(2);
        ht.getChildren().addAll(label(name, 15, "#e8f4ff", true), label(docs + " doctors available", 11, "#4a5f80", false));
        hdr.getChildren().addAll(ic, ht);
        card.getChildren().add(hdr);
        if (!desc.isEmpty()) card.getChildren().add(label(desc, 12, "#8899bb", false));

        if (d.has("conditions") && d.get("conditions").isJsonArray()) {
            FlowPane tags = new FlowPane(6, 6);
            for (JsonElement c : d.get("conditions").getAsJsonArray()) {
                Label tag = new Label(c.getAsString().trim());
                tag.setStyle("-fx-background-color:#1e3050;-fx-text-fill:#8899bb;" +
                             "-fx-background-radius:20;-fx-padding:3 10;-fx-font-size:11px;");
                tags.getChildren().add(tag);
            }
            card.getChildren().add(tags);
        }

        int deptId = d.has("id") ? d.get("id").getAsInt() : 0;
        Button btn = new Button("Find Doctors →");
        btn.setStyle("-fx-background-color:transparent;-fx-text-fill:#00c6b8;-fx-font-size:12px;" +
                     "-fx-font-weight:bold;-fx-cursor:hand;-fx-padding:6 0 0 0;");
        btn.setOnAction(e -> { setNav(navDoctors); buildDoctors(deptId > 0 ? deptId : null); });
        card.getChildren().add(btn);

        card.setOnMouseEntered(e -> card.setStyle(card.getStyle().replace("#1e3050;-fx-border-radius:16;-fx-border-width:1", "#00c6b844;-fx-border-radius:16;-fx-border-width:1")));
        card.setOnMouseExited(e  -> card.setStyle(card.getStyle().replace("#00c6b844;-fx-border-radius:16;-fx-border-width:1", "#1e3050;-fx-border-radius:16;-fx-border-width:1")));
        return card;
    }

    private Node smallServiceCard(JsonObject d) {
        VBox card = new VBox(6);
        card.setPrefWidth(190);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:12;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:12;-fx-padding:16;-fx-cursor:hand;");
        String icon = safeStr(d, "icon", "🏥");
        String name = safeStr(d, "name", "");
        int docs    = d.has("doctor_count") ? d.get("doctor_count").getAsInt() : 0;
        card.getChildren().addAll(label(icon, 24, "#e8f4ff", false), label(name, 13, "#e8f4ff", true), label(docs + " doctors", 11, "#4a5f80", false));
        int deptId = d.has("id") ? d.get("id").getAsInt() : 0;
        card.setOnMouseClicked(e -> { setNav(navDoctors); buildDoctors(deptId > 0 ? deptId : null); });
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle().replace("transparent", "#00c6b822")));
        card.setOnMouseExited(e  -> card.setStyle(card.getStyle().replace("#00c6b822", "transparent")));
        return card;
    }

    private Node doctorCard(JsonObject d) {
        VBox card = new VBox(12);
        card.setPrefWidth(270);
        card.setStyle("-fx-background-color:#13203a;-fx-background-radius:16;" +
                      "-fx-border-color:#1e3050;-fx-border-radius:16;-fx-border-width:1;-fx-padding:22 20;");

        String initials = safeStr(d, "initials", "DR").substring(0, Math.min(2, safeStr(d,"initials","DR").length()));
        StackPane avatar = new StackPane();
        avatar.setMinSize(60, 60); avatar.setMaxSize(60, 60);
        avatar.setStyle("-fx-background-color:#1e3050;-fx-background-radius:50%;");
        avatar.getChildren().add(label(initials, 20, "#00c6b8", true));

        String name     = safeStr(d, "name", "Doctor");
        String spec     = safeStr(d, "specialty", "");
        String dept     = safeStr(d, "dept_name", "");
        String deptIcon = safeStr(d, "dept_icon", "🏥");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#1e3050;");

        VBox avail = new VBox(4);
        avail.setStyle("-fx-background-color:#0d1a2e;-fx-background-radius:8;-fx-padding:8 12;");
        avail.getChildren().addAll(
            label("📅  Accepting new patients", 11, "#00c6b8", false),
            label("⏱  Avg wait: < 20 minutes", 11, "#4a5f80", false)
        );

        Button bookBtn = new Button("📅  Book Appointment");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;" +
                         "-fx-background-radius:10;-fx-padding:11 0;-fx-cursor:hand;-fx-font-size:13px;");
        int doctorId = d.get("id").getAsInt();
        bookBtn.setOnAction(e -> openBookingDialog(doctorId, name, spec));

        card.getChildren().addAll(avatar, label(name, 15, "#e8f4ff", true),
                                   label(spec, 12, "#00c6b8", false),
                                   label(deptIcon + "  " + dept, 11, "#4a5f80", false),
                                   sep, avail, bookBtn);
        return card;
    }

    private Node infoRow(String key, String val) {
        VBox v = new VBox(3);
        v.getChildren().addAll(label(key.toUpperCase(), 10, "#4a5f80", true), label(val, 13, "#e8f4ff", false));
        return v;
    }

    private Node vitalChip(String key, String val) {
        VBox v = new VBox(2);
        v.setStyle("-fx-padding:0 20 0 0;");
        v.getChildren().addAll(label(val, 14, "#e8f4ff", true), label(key, 10, "#4a5f80", false));
        return v;
    }

    private Node emptyState(String msg) {
        VBox v = new VBox(10);
        v.setAlignment(Pos.CENTER);
        v.setStyle("-fx-padding:48;");
        Label l = new Label(msg);
        l.setStyle("-fx-text-fill:#4a5f80;-fx-font-size:14px;-fx-text-alignment:center;");
        l.setWrapText(true);
        l.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        v.getChildren().add(l);
        return v;
    }

    private Button linkBtn(String text, Runnable action) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:#00c6b8;-fx-font-size:13px;-fx-cursor:hand;-fx-font-weight:bold;");
        b.setOnAction(e -> action.run());
        return b;
    }

    private Button tealBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;-fx-background-radius:10;-fx-padding:9 20;-fx-cursor:hand;");
        return b;
    }

    private Button ghostBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:#8899bb;-fx-border-color:#1e3050;-fx-border-radius:10;-fx-background-radius:10;-fx-padding:9 16;-fx-cursor:hand;");
        return b;
    }

    private Button tabBtn(String text) {
        Button b = new Button(text);
        b.setStyle(tabOffStyle());
        return b;
    }

    private String tabOnStyle()  { return "-fx-background-color:#00c6b8;-fx-text-fill:#0a1628;-fx-font-weight:bold;-fx-background-radius:20;-fx-padding:8 22;-fx-cursor:hand;"; }
    private String tabOffStyle() { return "-fx-background-color:#1e3050;-fx-text-fill:#8899bb;-fx-background-radius:20;-fx-padding:8 22;-fx-cursor:hand;"; }

    private TextField styledField(String prompt, double width) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(width);
        tf.setStyle("-fx-background-color:#0d1a2e;-fx-border-color:#1e3050;-fx-border-radius:20;-fx-background-radius:20;-fx-text-fill:#e8f4ff;-fx-prompt-text-fill:#2a3f60;-fx-padding:9 18;-fx-font-size:13px;");
        return tf;
    }

    private void styleCombo(ComboBox<?> cb, double width) {
        if (width > 0) cb.setPrefWidth(width);
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle("-fx-background-color:#0d1a2e;-fx-border-color:#1e3050;-fx-border-radius:8;-fx-background-radius:8;");
    }

    private Label fl(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:#8899bb;-fx-font-size:11px;-fx-font-weight:bold;");
        return l;
    }

    private String nvl(String s, String fallback) {
        return (s == null || s.isBlank() || "None".equalsIgnoreCase(s)) ? fallback : s;
    }

    private String safeStr(JsonObject obj, String key, String def) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return def;
        return obj.get(key).getAsString();
    }
}