package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CompanyDashboardController {

    @FXML
    private Label companyLabel;

    @FXML
    public void initialize() {
        loadCompanyInfo();
    }

    private void loadCompanyInfo() {
        try (Connection con = DB.connect()) {
            String sql = """
                    SELECT full_name, email
                    FROM users
                    WHERE id = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                companyLabel.setText(
                        "Logged in as: " +
                                rs.getString("full_name") +
                                " (" + rs.getString("email") + ")"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            companyLabel.setText("Logged in");
        }
    }

    @FXML
    private void goPost() {
        Main.loadScene("PostInternship.fxml", 900, 650);
    }

    @FXML
    private void goApplicants() {
        Main.loadScene("ViewApplicants.fxml", 900, 650);
    }

    @FXML
    private void handleLogout() {
        Session.clear();
        Main.showLogin();
    }
}