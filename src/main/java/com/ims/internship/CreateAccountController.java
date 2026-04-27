package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class CreateAccountController {

    @FXML
    private ComboBox<String> roleBox;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    public void initialize() {
        System.out.println("✅ CreateAccountController initialized");

        if (roleBox != null) {
            roleBox.getItems().addAll("STUDENT", "COMPANY");
            System.out.println("✅ RoleBox initialized");
        }
    }

    @FXML
    private void handleCreate() {
        String role = roleBox.getValue();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String phone = phoneField.getText().trim();
        String pass = passwordField.getText();


        if (role == null) {
            showAlert("Error", "Please select a role");
            return;
        }

        if (name.isEmpty()) {
            showAlert("Error", "Name is required");
            return;
        }


        if (email.isEmpty()) {
            showAlert("Error", "Email is required");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showAlert("Error", "Invalid email format");
            return;
        }

        if (phone.isEmpty()) {
            showAlert("Error", "Phone number is required");
            return;
        }
        if (!phone.matches("^01\\d{9}$")) {
            showAlert("Error", "Invalid phone number. Must be 11 digits and start with 01");
            return;
        }

        if (pass.isEmpty()) {
            showAlert("Error", "Password cannot be empty");
            return;
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DB.connect();
            con.setAutoCommit(false);

            String checkSql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, email);
            rs = checkPs.executeQuery();

            if (rs.next()) {
                showAlert("Error", "Email already exists!");
                return;
            }

            String sql = "INSERT INTO users(role, full_name, email, phone, password) VALUES(?,?,?,?,?)";
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, role);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, pass);

            int affected = ps.executeUpdate();

            if (affected > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int userId = keys.getInt(1);

                    if ("STUDENT".equals(role)) {
                        String studentSql = "INSERT INTO students(user_id) VALUES(?)";
                        PreparedStatement studentPs = con.prepareStatement(studentSql);
                        studentPs.setInt(1, userId);
                        studentPs.executeUpdate();
                        System.out.println("✅ Student profile created for user: " + userId);
                    }

                    con.commit();
                    showAlert("Success", "Account created successfully! Please login.");
                    goBack();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (SQLException ex) {}
            showAlert("Database Error", e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void goBack() {
        Main.showLogin();
    }
}