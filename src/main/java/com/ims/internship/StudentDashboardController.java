package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.sql.*;

public class StudentDashboardController {

    @FXML private Label userLabel;
    @FXML private Label welcomeLabel;
    @FXML private Label statsAppliedLabel;
    @FXML private Label statsShortlistedLabel;
    @FXML private Label statsPendingLabel;

    @FXML
    public void initialize() {
        loadUserInfo();
        loadStatistics();
    }

    private void loadUserInfo() {
        try (Connection con = DB.connect()) {
            String sql = "SELECT full_name, email FROM users WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("full_name");
                userLabel.setText("Logged in as: " + name + " (" + rs.getString("email") + ")");
                welcomeLabel.setText("Welcome back, " + name.split(" ")[0] + "!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            userLabel.setText("Logged in");
        }
    }

    private void loadStatistics() {
        try (Connection con = DB.connect()) {
            String sql1 = "SELECT COUNT(*) FROM applications WHERE student_user_id = ?";
            PreparedStatement ps1 = con.prepareStatement(sql1);
            ps1.setInt(1, Session.getUserId());
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) {
                statsAppliedLabel.setText(String.valueOf(rs1.getInt(1)));
            }

            String sql2 = "SELECT COUNT(*) FROM applications WHERE student_user_id = ? AND status = 'SHORTLISTED'";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setInt(1, Session.getUserId());
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                statsShortlistedLabel.setText(String.valueOf(rs2.getInt(1)));
            }

            String sql3 = "SELECT COUNT(*) FROM applications WHERE student_user_id = ? AND status = 'APPLIED'";
            PreparedStatement ps3 = con.prepareStatement(sql3);
            ps3.setInt(1, Session.getUserId());
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) {
                statsPendingLabel.setText(String.valueOf(rs3.getInt(1)));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goApproved() {
        Main.loadScene("ApprovedInternships.fxml", 900, 650, "Available Internships");
    }

    @FXML
    private void goApplications() {
        Main.loadScene("MyApplications.fxml", 900, 650, "My Applications");
    }

    @FXML
    private void goProfile() {
        Main.loadScene("StudentProfile.fxml", 900, 650, "My Profile");
    }

    @FXML
    private void goResume() {
        Main.loadScene("ResumeUpload.fxml", 900, 700, "Resume Upload");
    }

    @FXML
    private void handleLogout() {
        if (AlertUtil.showConfirmation("Logout", "Are you sure you want to logout?")) {
            Session.clear();
            Main.showLogin();
        }
    }
}