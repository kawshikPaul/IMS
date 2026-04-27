package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PendingInternshipsController {

    @FXML
    private ListView<String> internshipList;

    private int selectedInternshipId = -1;

    @FXML
    public void initialize() {
        loadPending();

        internshipList.getSelectionModel().selectedItemProperty()
                .addListener((obs, o, n) -> {
                    selectedInternshipId = -1;
                    if (n == null) return;
                    try {
                        int s = n.indexOf('[') + 1;
                        int e = n.indexOf(']');
                        selectedInternshipId =
                                Integer.parseInt(n.substring(s, e));
                    } catch (Exception ignored) {}
                });
    }

    private void loadPending() {
        internshipList.getItems().clear();

        try (Connection con = DB.connect()) {
            String sql = """
                    SELECT i.id, i.title, u.full_name
                    FROM internships i
                    JOIN users u ON i.company_user_id = u.id
                    WHERE i.status='PENDING'
                    ORDER BY i.id DESC
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String item =
                        "[" + rs.getInt("id") + "] "
                                + rs.getString("title")
                                + " | " + rs.getString("full_name");

                internshipList.getItems().add(item);
            }

            if (internshipList.getItems().isEmpty()) {
                internshipList.getItems().add("No pending internships.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleApprove() {
        updateStatus("APPROVED");
    }

    @FXML
    private void handleReject() {
        updateStatus("REJECTED");
    }

    private void updateStatus(String status) {
        if (selectedInternshipId == -1) {
            alert("select an internship");
            return;
        }

        try (Connection con = DB.connect()) {
            String sql = """
                    UPDATE internships
                    SET status=?
                    WHERE id=?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, selectedInternshipId);
            ps.executeUpdate();

            alert("Updated: " + status + " ✅");
            loadPending();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(
                            Main.class.getResource(
                                    "/com/ims/Internship/AdminDashboard.fxml"
                            )
                    );
            javafx.scene.Scene scene =
                    new javafx.scene.Scene(loader.load(), 900, 650);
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
}