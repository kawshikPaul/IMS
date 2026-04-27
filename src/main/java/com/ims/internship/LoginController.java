package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class LoginController {

    @FXML private ComboBox<String> roleBox;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("STUDENT", "COMPANY", "ADMIN");
        roleBox.setValue("STUDENT");
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin() {
        errorLabel.setVisible(false);

        String role = roleBox.getValue();
        String email = emailField.getText().trim();
        String pass = passwordField.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            showError("Email and Password required");
            return;
        }

        try (Connection con = DB.connect()) {

            if (email.equals("admin@admin.com") && pass.equals("admin123") && role.equals("ADMIN")) {
                Session.set(1, "ADMIN", "System Admin", "admin@admin.com");
                Main.loadScene("AdminDashboard.fxml", 900, 650, "Admin Dashboard");
                return;
            }


            String sql = "SELECT id, password, full_name, email FROM users WHERE email=? AND role=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, role);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedPass = rs.getString("password");

                if (pass.equals(storedPass)) {
                    int userId = rs.getInt("id");

                    Session.set(userId, role, rs.getString("full_name"), rs.getString("email"));

                    if (role.equals("STUDENT")) {
                        ensureStudentRecord(con, userId);
                    }

                    navigateToDashboard(role);

                } else {
                    showError("Invalid password");
                }
            } else {
                showError("No user found");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database error: " + e.getMessage());
        }
    }

    private void ensureStudentRecord(Connection con, int userId) throws SQLException {

        String checkSql = "SELECT user_id FROM students WHERE user_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkSql);
        checkPs.setInt(1, userId);
        ResultSet rs = checkPs.executeQuery();

        if (!rs.next()) {
            String insertSql = "INSERT INTO students (user_id) VALUES (?)";
            PreparedStatement insertPs = con.prepareStatement(insertSql);
            insertPs.setInt(1, userId);
            insertPs.executeUpdate();
            System.out.println("✅ Student record created for user: " + userId);
        }
    }

    private void navigateToDashboard(String role) {
        switch(role) {
            case "STUDENT":
                Main.loadScene("StudentDashboard.fxml", 900, 650, "Student Dashboard");
                break;
            case "COMPANY":
                Main.loadScene("CompanyDashboard.fxml", 900, 650, "Company Dashboard");
                break;
            case "ADMIN":
                Main.loadScene("AdminDashboard.fxml", 900, 650, "Admin Dashboard");
                break;
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    @FXML
    private void goCreate() {
        Main.loadScene("CreateAccount.fxml", 720, 800, "Create Account");
    }

    @FXML
    private void goForgot() {
        Main.loadScene("ForgotPassword.fxml", 720, 650, "Reset Password");
    }
}