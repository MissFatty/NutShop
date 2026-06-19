package com.example.comp333project;

import com.example.comp333project.employee.Employee;
import com.example.comp333project.employee.EmployeeDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    private final EmployeeDAO dao = new EmployeeDAO();

    @FXML
    private void onLogin(ActionEvent event) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter your name and password.");
            return;
        }

        Employee employee = dao.authenticate(username, password);

        if (employee != null) {
            Session.setEmployee(employee);
            statusLabel.setText("Welcome " + employee.getFullName());
            SceneUtil.switchTo(event, "main.fxml", "Sales Management System — " + employee.getRole());
        } else {
            statusLabel.setText("Invalid credentials. Please try again.");
        }
    }
}