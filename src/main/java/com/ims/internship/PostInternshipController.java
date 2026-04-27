package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class PostInternshipController {

    @FXML
    private TextField titleField, locationField, durationField, stipendField;
    @FXML
    private TextArea descArea;

    @FXML
    private void handlePost() {

        String title = titleField.getText().trim();
        String desc = descArea.getText().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            alert("Title and Description required");
            return;
        }

        try (Connection con = DB.connect()) {
            String sql = """
                    INSERT INTO internships
                    (company_user_id, title, description, location, duration, stipend, status)
                    VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());
            ps.setString(2, title);
            ps.setString(3, desc);
            ps.setString(4, locationField.getText().trim());
            ps.setString(5, durationField.getText().trim());
            ps.setString(6, stipendField.getText().trim());

            ps.executeUpdate();

            alert("Internship posted successfully \n( Admin approval pending )");
            goBack();

        } catch (Exception e) {
            e.printStackTrace();
            alert("Internship Post failed \n ( Try again )");
        }
    }

    @FXML
    private void goBack() {
        Main.loadScene("CompanyDashboard.fxml", 900, 650);
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}