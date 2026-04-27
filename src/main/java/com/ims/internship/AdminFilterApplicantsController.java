package com.ims.internship;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AdminFilterApplicantsController {

    @FXML private ComboBox<InternshipItem> internshipBox;
    @FXML private TextField keywordField;
    @FXML private ListView<String> applicantList;
    @FXML private Button approveBtn;
    @FXML private Button rejectBtn;
    @FXML private Label pendingCountLabel;
    @FXML private ComboBox<String> statusFilter;

    private final List<Integer> applicationIds = new ArrayList<>();
    private int selectedApplicationId = -1;

    @FXML
    public void initialize() {
        loadFilters();
        loadInternships();
        loadApplicants();

        internshipBox.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> loadApplicants());
        keywordField.textProperty().addListener((o, ov, nv) -> loadApplicants());
        statusFilter.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> loadApplicants());

        applicantList.getSelectionModel().selectedIndexProperty().addListener((o, ov, nv) -> {
            if (nv != null && nv.intValue() >= 0 && nv.intValue() < applicationIds.size()) {
                selectedApplicationId = applicationIds.get(nv.intValue());
            } else {
                selectedApplicationId = -1;
            }
        });
    }

    private void loadFilters() {
        statusFilter.getItems().addAll("All", "PENDING", "APPROVED", "REJECTED");
        statusFilter.setValue("PENDING");
    }

    private void loadInternships() {
        try (Connection con = DB.connect()) {
            ResultSet rs = con.prepareStatement(
                    "SELECT id, title FROM internships WHERE status='APPROVED'"
            ).executeQuery();

            while (rs.next()) {
                internshipBox.getItems().add(
                        new InternshipItem(rs.getInt("id"), rs.getString("title"))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadApplicants() {
        applicantList.getItems().clear();
        applicationIds.clear();

        InternshipItem internship = internshipBox.getValue();
        String keyword = keywordField.getText() == null ? "" : keywordField.getText().trim();
        String status = statusFilter.getValue();

        StringBuilder sql = new StringBuilder("""
            SELECT a.id, u.full_name, 
                   COALESCE(s.university, '') as university,
                   COALESCE(s.subject, '') as subject,
                   COALESCE(s.cgpa, '') as cgpa,
                   COALESCE(s.skills, '') as skills,
                   a.status, a.admin_status
            FROM applications a
            JOIN users u ON a.student_user_id = u.id
            LEFT JOIN students s ON s.user_id = u.id
            WHERE 1=1
            """);

        if (internship != null) {
            sql.append(" AND a.internship_id = ").append(internship.id);
        }

        if (!keyword.isEmpty()) {
            sql.append(" AND (s.skills LIKE '%").append(keyword)
                    .append("%' OR s.university LIKE '%").append(keyword)
                    .append("%' OR s.subject LIKE '%").append(keyword)
                    .append("%' OR s.cgpa LIKE '%").append(keyword).append("%')");
        }

        if (!"All".equals(status)) {
            sql.append(" AND a.admin_status = '").append(status).append("'");
        }

        sql.append(" ORDER BY a.applied_at DESC");

        try (Connection con = DB.connect();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                applicationIds.add(rs.getInt("id"));

                String displayText = String.format("%s | %s | %s | CGPA: %s | Skills: %s | Admin: %s | App: %s",
                        rs.getString("full_name"),
                        safe(rs.getString("university")),
                        safe(rs.getString("subject")),
                        safe(rs.getString("cgpa")),
                        safe(rs.getString("skills")),
                        rs.getString("admin_status"),
                        rs.getString("status")
                );

                applicantList.getItems().add(displayText);
            }

            updatePendingCount();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatePendingCount() {
        try (Connection con = DB.connect()) {
            String sql = "SELECT COUNT(*) FROM applications WHERE admin_status = 'PENDING'";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                pendingCountLabel.setText("Pending: " + rs.getInt(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void approve() {
        if (selectedApplicationId == -1) {
            alert("Select an applicant first");
            return;
        }

        try (Connection con = DB.connect()) {
            // Update both admin_status and status
            String sql = "UPDATE applications SET admin_status='APPROVED', status='SHORTLISTED', admin_action_time=NOW() WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, selectedApplicationId);

            ps.executeUpdate();

            alert("Application APPROVED and SHORTLISTED for company!");

            selectedApplicationId = -1;
            loadApplicants();

        } catch (Exception e) {
            e.printStackTrace();
            alert("Error updating status");
        }
    }

    @FXML
    private void reject() {
        if (selectedApplicationId == -1) {
            alert("Select an applicant first");
            return;
        }

        try (Connection con = DB.connect()) {
            String sql = "UPDATE applications SET admin_status='REJECTED', admin_action_time=NOW() WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, selectedApplicationId);

            ps.executeUpdate();

            alert("Application REJECTED!");

            selectedApplicationId = -1;
            loadApplicants();

        } catch (Exception e) {
            e.printStackTrace();
            alert("Error updating status");
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("/com/ims/Internship/AdminDashboard.fxml")
            );
            Scene scene = new Scene(loader.load(), 900, 650);
            Main.getStage().setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    private static class InternshipItem {
        int id;
        String title;
        InternshipItem(int id, String title) {
            this.id = id;
            this.title = title;
        }
        public String toString() {
            return "[" + id + "] " + title;
        }
    }
}