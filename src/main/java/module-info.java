module com.medicore {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.net.http;

    opens com.medicore to javafx.fxml;
    opens com.medicore.controller to javafx.fxml;
    opens com.medicore.model      to com.google.gson;
    opens com.medicore.api        to com.google.gson;   
    opens com.medicore.util       to com.google.gson;

    exports com.medicore;
    exports com.medicore.api;
    exports com.medicore.model;
    exports com.medicore.util;
}