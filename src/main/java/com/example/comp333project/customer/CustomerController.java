package com.example.comp333project.customer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerController {

    @FXML private TextField searchField;

    @FXML private TextField idField;
    @FXML private TextField firstNameField;
    @FXML private TextField secondNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneNumberField;
    @FXML private PasswordField passwordField;
    @FXML private DatePicker registrationDatePicker;

    @FXML private Label statusLabel;

    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> firstNameColumn;
    @FXML private TableColumn<Customer, String> secondNameColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> phoneNumberColumn;
    @FXML private TableColumn<Customer, LocalDate> registrationDateColumn;

    private final CustomerDAO dao = new CustomerDAO();
    private final ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        loadCustomers();


        customersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateForm(newSel);
                }
        );
    }

    private void loadCustomers() {
        customerList.setAll(dao.getAllCustomers());
        customersTable.setItems(customerList);
        setStatus("Loaded " + customerList.size() + " customers");
    }

    private void populateForm(Customer c) {
        idField.setText(String.valueOf(c.getId()));
        firstNameField.setText(c.getFirstName());
        secondNameField.setText(c.getSecondName());
        emailField.setText(c.getEmail());
        phoneNumberField.setText(c.getPhoneNumber());
        passwordField.setText(c.getPassword());
        registrationDatePicker.setValue(c.getRegistrationDate());
    }

    private void clearForm() {
        idField.clear();
        firstNameField.clear();
        secondNameField.clear();
        emailField.clear();
        phoneNumberField.clear();
        passwordField.clear();
        registrationDatePicker.setValue(null);
        customersTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (firstNameField.getText().isBlank() || secondNameField.getText().isBlank() ||
                phoneNumberField.getText().isBlank() || emailField.getText().isBlank() ||
                passwordField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "First Name, Second Name, Phone, Email, and Password are all required.");
            return false;
        }
        if (!emailField.getText().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showAlert(Alert.AlertType.WARNING, "Invalid Email",
                    "Please enter a valid email format (e.g. name@example.com).");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Customer c = new Customer(
                0,
                firstNameField.getText().trim(),
                secondNameField.getText().trim(),
                passwordField.getText(),
                phoneNumberField.getText().trim(),
                emailField.getText().trim(),
                null  // DB auto-sets to CURRENT_DATE
        );

        if (dao.addCustomer(c)) {
            loadCustomers();
            clearForm();
            setStatus("Customer added (ID: " + c.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to add customer. The email or phone may already exist.");
        }
    }

    @FXML
    private void onUpdate() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a customer from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setFirstName(firstNameField.getText().trim());
        selected.setSecondName(secondNameField.getText().trim());
        selected.setPassword(passwordField.getText());
        selected.setPhoneNumber(phoneNumberField.getText().trim());
        selected.setEmail(emailField.getText().trim());

        if (dao.updateCustomer(selected)) {
            loadCustomers();
            clearForm();
            setStatus("Customer updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update customer.");
        }
    }

    @FXML
    private void onDelete() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a customer from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete customer: " + selected.getFullName());
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteCustomer(selected.getId())) {
                    loadCustomers();
                    clearForm();
                    setStatus("Customer deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete customer.");
                }
            }
        });
    }

    @FXML
    private void onClear() {
        clearForm();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        loadCustomers();
        clearForm();
        //HI
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadCustomers();
            return;
        }

        List<Customer> filtered = dao.getAllCustomers().stream()
                .filter(c -> c.getFirstName().toLowerCase().contains(query) ||
                        c.getSecondName().toLowerCase().contains(query) ||
                        c.getEmail().toLowerCase().contains(query) ||
                        c.getPhoneNumber().contains(query))
                .collect(Collectors.toList());

        customerList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching customers");
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}