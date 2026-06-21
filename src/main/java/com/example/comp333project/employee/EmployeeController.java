package com.example.comp333project.employee;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class EmployeeController {

    @FXML private TextField searchField;

    @FXML private TextField idField;
    @FXML private TextField firstNameField;
    @FXML private TextField secondNameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private TextField salaryField;
    @FXML private DatePicker hireDatePicker;
    @FXML private TextField phoneField;

    @FXML private Label statusLabel;

    @FXML private TableView<Employee> employeesTable;
    @FXML private TableColumn<Employee, Integer> idColumn;
    @FXML private TableColumn<Employee, String> firstNameColumn;
    @FXML private TableColumn<Employee, String> secondNameColumn;
    @FXML private TableColumn<Employee, String> roleColumn;
    @FXML private TableColumn<Employee, Double> salaryColumn;
    @FXML private TableColumn<Employee, LocalDate> hireDateColumn;
    @FXML private TableColumn<Employee, String> phoneColumn;

    private final EmployeeDAO dao = new EmployeeDAO();
    private final ObservableList<Employee> employeeList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList(
                "Admin", "Manager", "Cashier", "Stock Staff"
        ));

        loadEmployees();

        employeesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateForm(newSel);
                }
        );
    }

    private void loadEmployees() {
        employeeList.setAll(dao.getAllEmployees());
        employeesTable.setItems(employeeList);
        setStatus("Loaded " + employeeList.size() + " employees");
    }

    private void populateForm(Employee e) {
        idField.setText(String.valueOf(e.getId()));
        firstNameField.setText(e.getFirstName());
        secondNameField.setText(e.getSecondName());
        passwordField.setText(e.getPassword());
        roleCombo.setValue(e.getRole());
        salaryField.setText(String.valueOf(e.getSalary()));
        hireDatePicker.setValue(e.getHireDate());
        phoneField.setText(e.getPhone());
    }

    private void clearForm() {
        idField.clear();
        firstNameField.clear();
        secondNameField.clear();
        passwordField.clear();
        roleCombo.setValue(null);
        salaryField.clear();
        hireDatePicker.setValue(null);
        phoneField.clear();
        employeesTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (firstNameField.getText().isBlank() || secondNameField.getText().isBlank() ||
                passwordField.getText().isBlank() || roleCombo.getValue() == null ||
                salaryField.getText().isBlank() || hireDatePicker.getValue() == null ||
                phoneField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "All fields are required.");
            return false;
        }
        try {
            double salary = Double.parseDouble(salaryField.getText().trim());
            if (salary <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Salary",
                    "Salary must be a positive number.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Employee e = new Employee(
                firstNameField.getText().trim(),
                secondNameField.getText().trim(),
                passwordField.getText(),
                roleCombo.getValue(),
                Double.parseDouble(salaryField.getText().trim()),
                hireDatePicker.getValue(),
                phoneField.getText().trim()
        );

        if (dao.addEmployee(e)) {
            loadEmployees();
            clearForm();
            setStatus("Employee added (ID: " + e.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add employee.");
        }
    }

    @FXML
    private void onUpdate() {
        Employee selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select an employee from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setFirstName(firstNameField.getText().trim());
        selected.setSecondName(secondNameField.getText().trim());
        selected.setPassword(passwordField.getText());
        selected.setRole(roleCombo.getValue());
        selected.setSalary(Double.parseDouble(salaryField.getText().trim()));
        selected.setHireDate(hireDatePicker.getValue());
        selected.setPhone(phoneField.getText().trim());

        if (dao.updateEmployee(selected)) {
            loadEmployees();
            clearForm();
            setStatus("Employee updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update employee.");
        }
    }

    @FXML
    private void onDelete() {
        Employee selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select an employee from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete employee: " + selected.getFullName());
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteEmployee(selected.getId())) {
                    loadEmployees();
                    clearForm();
                    setStatus("Employee deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete employee.");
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
        loadEmployees();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadEmployees();
            return;
        }

        List<Employee> filtered = dao.getAllEmployees().stream()
                .filter(e -> e.getFirstName().toLowerCase().contains(query) ||
                        e.getSecondName().toLowerCase().contains(query) ||
                        e.getRole().toLowerCase().contains(query) ||
                        (e.getPhone() != null && e.getPhone().contains(query)))
                .collect(Collectors.toList());

        employeeList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching employees");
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