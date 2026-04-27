package com.ims.internship;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        showLogin();
    }

    public static void showLogin() {
        loadScene("Login.fxml", 700, 650, "Level 3 Semester I Project");
    }

    public static void loadScene(String fxml, int w, int h) {
        loadScene(fxml, w, h, "Level 3 Semester I Project");
    }

    public static void loadScene(String fxml, int w, int h, String title) {
        try {

            URL url = Main.class.getResource(
                    "/com/ims/internship/" + fxml  
            );

            if (url == null) {
                System.out.println("FXML NOT FOUND: " + fxml);
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Scene scene = new Scene(loader.load(), w, h);

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Stage getStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}