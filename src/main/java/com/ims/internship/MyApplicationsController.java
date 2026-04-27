package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class MyApplicationsController {

    @FXML private ListView<String> applicationList;

    @FXML
    public void initialize() {
        loadApplications();
    }

    private void loadApplications() {
        applicationList.getItems().clear();

        try (Connection con = DB.connect()) {
            String sql = """
                SELECT i.title, u.full_name as company, 
                       a.status, a.admin_status,
                       CASE 
                           WHEN a.admin_status = 'PENDING' THEN '⏳ Pending Admin Approval'
                           WHEN a.admin_status = 'REJECTED' THEN '❌ Rejected by Admin'
                           WHEN a.status = 'SHORTLISTED' THEN '📋 Shortlisted - Under Company Review'
                           WHEN a.status = 'ACCEPTED' THEN '✅ ACCEPTED!'
                           WHEN a.status = 'REJECTED' THEN '❌ Rejected by Company'
                           ELSE a.status
                       END as display_status
                FROM applications a
                JOIN internships i ON a.internship_id = i.id
                JOIN users u ON i.company_user_id = u.id
                WHERE a.student_user_id = ?
                ORDER BY a.applied_at DESC
                """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String item = String.format("%s | %s | %s",
                        rs.getString("title"),
                        rs.getString("company"),
                        rs.getString("display_status")
                );
                applicationList.getItems().add(item);
            }

            if (applicationList.getItems().isEmpty()) {
                applicationList.getItems().add("No applications found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            alert("Failed to load applications");
        }
    }

    @FXML
    private void goBack() {
        Main.loadScene("StudentDashboard.fxml", 900, 650);
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}