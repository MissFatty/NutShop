package com.example.comp333project;

import com.example.comp333project.customer.Customer;
import com.example.comp333project.customer.CustomerDAO;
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

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final CustomerDAO customerAuthDAO = new CustomerDAO();

    @FXML
    private void onLogin(ActionEvent event) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter your credentials.");
            return;
        }

        // 1) Try ADMIN login (first name + password)
        Employee employee = employeeDAO.authenticate(username, password);
        if (employee != null) {
            Session.setEmployee(employee);
            statusLabel.setText("Welcome " + employee.getFullName());
            SceneUtil.switchTo(event, "main.fxml",
                    "Sales Management System — " + employee.getRole());
            return;
        }

        // 2) Try CUSTOMER login (email + password)
        Customer customer = customerAuthDAO.authenticate(username, password);
        if (customer != null) {
            Session.setCustomer(customer);
            statusLabel.setText("Welcome " + customer.getFirstName());
            SceneUtil.switchTo(event, "shop.fxml", "Families Nut Shop — Store");
            return;
        }

        statusLabel.setText("Invalid credentials. Please try again.");
    }

    @FXML
    private void onGoRegister(ActionEvent event) {
        SceneUtil.switchTo(event, "register.fxml", "Families Nut Shop — Create Account");
    }
}