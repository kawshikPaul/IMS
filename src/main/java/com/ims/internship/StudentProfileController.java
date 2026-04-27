package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentProfileController {

    @FXML private TextField nameField, emailField, phoneField;
    @FXML private TextField universityField, cgpaField, subjectField;
    @FXML private TextArea skillsArea;

    @FXML
    public void initialize() {
        loadAccountInfo();
        loadProfile();
    }

    private void loadAccountInfo() {
        try (Connection con = DB.connect()) {
            String sql = """
                    SELECT full_name, email, phone
                    FROM users
                    WHERE id = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("full_name"));
                emailField.setText(rs.getString("email"));
                phoneField.setText(rs.getString("phone"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadProfile() {
        try (Connection con = DB.connect()) {
            String sql = """
                    SELECT university, cgpa, subject, skills
                    FROM students
                    WHERE user_id = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                universityField.setText(nvl(rs.getString("university")));
                cgpaField.setText(nvl(rs.getString("cgpa")));
                subjectField.setText(nvl(rs.getString("subject")));
                skillsArea.setText(nvl(rs.getString("skills")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSave() {
        try (Connection con = DB.connect()) {
            String sql = """
                    INSERT INTO students (user_id, university, cgpa, subject, skills)
                    VALUES (?, ?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        university = VALUES(university),
                        cgpa = VALUES(cgpa),
                        subject = VALUES(subject),
                        skills = VALUES(skills)
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());
            ps.setString(2, universityField.getText().trim());
            ps.setString(3, cgpaField.getText().trim());
            ps.setString(4, subjectField.getText().trim());
            ps.setString(5, skillsArea.getText().trim());

            ps.executeUpdate();
            alert("Profile saved successfully ");

        } catch (Exception e) {
            e.printStackTrace();
            alert("Save failed");
        }
    }

    @FXML
    private void goBack() {
        Main.loadScene("StudentDashboard.fxml", 900, 650);
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}