package com.ims.internship;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

public class AdminDashboardController {

    @FXML
    private void goPending() {
        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            Main.class.getResource(
                                    "/com/ims/Internship/PendingInternships.fxml"
                            )
                    );
            Scene scene =
                    new Scene(loader.load(), 900, 650);
            Main.getStage().setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ NEW FEATURE ENTRY POINT
    @FXML
    private void goFilterApplicants() {
        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            Main.class.getResource(
                                    "/com/ims/Internship/AdminFilterApplicants.fxml"
                            )
                    );
            Scene scene =
                    new Scene(loader.load(), 1000, 700);
            Main.getStage().setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        Session.clear();
        Main.showLogin();
    }
}