package com.example.comp333project;

import com.example.comp333project.customer.Customer;
import com.example.comp333project.customer.CustomerDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField secondNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label statusLabel;

    private final CustomerDAO dao = new CustomerDAO();

    @FXML
    private void onRegister(ActionEvent event) {
        String firstName = firstNameField.getText() == null ? "" : firstNameField.getText().trim();
        String secondName = secondNameField.getText() == null ? "" : secondNameField.getText().trim();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirm = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();

        if (firstName.isEmpty() || secondName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setText("Please enter a valid email address.");
            return;
        }

        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters.");
            return;
        }

        if (!password.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }

        if (dao.emailExists(email)) {
            statusLabel.setText("This email is already registered.");
            return;
        }

        Customer customer = dao.register(firstName, secondName, email, password);

        if (customer != null) {
            Session.setCustomer(customer);
            SceneUtil.switchTo(event, "shop.fxml", "Families Nut Shop — Store");
        } else {
            statusLabel.setText("Registration failed. Please try again.");
        }
    }

    @FXML
    private void onBackToLogin(ActionEvent event) {
        SceneUtil.switchTo(event, "login.fxml", "Sales Management System — Login");
    }
}