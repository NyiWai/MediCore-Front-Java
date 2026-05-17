package com.medicore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        stage.setTitle("MediCore HMS");
        stage.setMinWidth(400);
        stage.setMinHeight(500);
        showPatientLogin();   // Start at patient portal login
        stage.show();
    }


    public static void showPatientLogin() {
        load("patient_login.fxml", 500, 700);
        primaryStage.setTitle("MediCore — Patient Portal");
    }

    public static void showPatientPortal() {
        load("patient_portal.fxml", 1280, 760);
        primaryStage.setTitle("MediCore — Patient Portal");
    }


    public static void showLogin() {
        load("login.fxml", 480, 620);
        primaryStage.setTitle("MediCore — Staff Login");
    }

    public static void showDashboard() {
        load("dashboard.fxml", 1200, 720);
        primaryStage.setTitle("MediCore — Hospital Management");
    }

    public static void navigateTo(String fxml, double width, double height) {
        load(fxml, width, height);
    }

    private static void load(String fxml, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(
                Objects.requireNonNull(App.class.getResource("styles.css")).toExternalForm()
            );
            primaryStage.setScene(scene);
            primaryStage.setWidth(width);
            primaryStage.setHeight(height);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load FXML: " + fxml);
        }
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    public static void main(String[] args) { launch(args); }
}