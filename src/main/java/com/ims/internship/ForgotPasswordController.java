package com.ims.internship;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ForgotPasswordController {

    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField newPasswordField;

    @FXML
    private void handleReset() {

        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String newPass = newPasswordField.getText();

        if (email.isEmpty() || phone.isEmpty() || newPass.isEmpty()) {
            alert("all the field must be entered ");
            return;
        }

        if (!phone.matches("^01[0-9]{9}$")) {
            alert("Phone number must start with 01 and must contain 11 digit");
            return;
        }

        try (Connection con = DB.connect()) {
            String sql = """
                    UPDATE users
                    SET password=?
                    WHERE email=? AND phone=?
                    """;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, newPass);
            ps.setString(2, email);
            ps.setString(3, phone);

            int updated = ps.executeUpdate();

            if (updated > 0) {
                alert("Password reset successful ✅");
                Main.showLogin();
            } else {
                alert("Email or Phone match doesnt match  ❌");
            }

        } catch (Exception e) {
            e.printStackTrace();
            alert("Reset error");
        }
    }

    @FXML
    private void goBack() {
        Main.showLogin();
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}