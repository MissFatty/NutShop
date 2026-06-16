package com.example.comp333project.supplier;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class SupplierController {

    // Supplier form fields
    @FXML private TextField searchField;
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private CheckBox  disabledCheckBox;
    @FXML private Label     statusLabel;

    // Supplier table
    @FXML private TableView<Supplier>        suppliersTable;
    @FXML private TableColumn<Supplier, Integer> idColumn;
    @FXML private TableColumn<Supplier, String>  nameColumn;
    @FXML private TableColumn<Supplier, String>  emailColumn;
    @FXML private TableColumn<Supplier, String>  addressColumn;
    @FXML private TableColumn<Supplier, Boolean> disabledColumn;

    // Phone tabel
    @FXML private TextField                      newPhoneField;
    @FXML private TableView<SupplierPhone>       phonesTable;
    @FXML private TableColumn<SupplierPhone, Integer> phoneIdColumn;
    @FXML private TableColumn<SupplierPhone, String>  phoneNumberColumn;
    @FXML private Label                          phoneSectionLabel;

    private final SupplierDAO      dao      = new SupplierDAO();
    private final SupplierPhoneDAO phoneDAO = new SupplierPhoneDAO();

    private final ObservableList<Supplier>      supplierList = FXCollections.observableArrayList();
    private final ObservableList<SupplierPhone> phoneList    = FXCollections.observableArrayList();

    // see which supplier is slected
    private Supplier selectedSupplier = null;

    @FXML
    public void initialize() {
        phonesTable.setItems(phoneList);
        phoneSectionLabel.setText("Select a supplier to view phone numbers");

        loadSuppliers();

        suppliersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        selectedSupplier = newSel;
                        populateForm(newSel);
                        loadPhones(newSel.getId());
                    }
                }
        );
    }



    private void loadSuppliers() {
        supplierList.setAll(dao.getAllSuppliers());
        suppliersTable.setItems(supplierList);
        setStatus("Loaded " + supplierList.size() + " suppliers");
    }

    private void populateForm(Supplier s) {
        idField.setText(String.valueOf(s.getId()));
        nameField.setText(s.getName());
        emailField.setText(s.getEmail() != null ? s.getEmail() : "");
        addressField.setText(s.getAddress() != null ? s.getAddress() : "");
        disabledCheckBox.setSelected(s.isDisabled());
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        emailField.clear();
        addressField.clear();
        disabledCheckBox.setSelected(false);
        suppliersTable.getSelectionModel().clearSelection();
        phoneList.clear();
        newPhoneField.clear();
        selectedSupplier = null;
        phoneSectionLabel.setText("Select a supplier to view phone numbers");
    }

    private boolean validateForm() {
        if (nameField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Supplier Name is required.");
            return false;
        }
        if (!emailField.getText().isBlank() &&
                !emailField.getText().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showAlert(Alert.AlertType.WARNING, "Invalid Email", "Please enter a valid email format.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;
        Supplier s = new Supplier(
                nameField.getText().trim(),
                emailField.getText().trim(),
                addressField.getText().trim(),
                disabledCheckBox.isSelected()
        );
        if (dao.addSupplier(s)) {
            loadSuppliers();
            clearForm();
            setStatus("Supplier added (ID: " + s.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add supplier.");
        }
    }

    @FXML
    private void onUpdate() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a supplier from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setName(nameField.getText().trim());
        selected.setEmail(emailField.getText().trim());
        selected.setAddress(addressField.getText().trim());
        selected.setDisabled(disabledCheckBox.isSelected());

        if (dao.updateSupplier(selected)) {
            loadSuppliers();
            clearForm();
            setStatus("Supplier updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update supplier.");
        }
    }

    @FXML
    private void onDelete() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a supplier from the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete supplier: " + selected.getName());
        confirm.setContentText("This will also delete all phone numbers. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                phoneDAO.deleteAllPhonesForSupplier(selected.getId());
                if (dao.deleteSupplier(selected.getId())) {
                    loadSuppliers();
                    clearForm();
                    setStatus("Supplier deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error",
                            "Failed to delete. Supplier may be linked to products.");
                }
            }
        });
    }

    @FXML
    private void onDisable() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a supplier from the table first.");
            return;
        }
        if (dao.disableSupplier(selected.getId())) {
            loadSuppliers();
            clearForm();
            setStatus("Supplier disabled");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to disable supplier.");
        }
    }

    @FXML
    private void onClear() {
        clearForm();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        loadSuppliers();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadSuppliers(); return; }

        List<Supplier> filtered = dao.getAllSuppliers().stream()
                .filter(s -> s.getName().toLowerCase().contains(query) ||
                        (s.getEmail()   != null && s.getEmail().toLowerCase().contains(query)) ||
                        (s.getAddress() != null && s.getAddress().toLowerCase().contains(query)))
                .collect(Collectors.toList());

        supplierList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching suppliers");
    }



    private void loadPhones(int supplierId) {
        phoneList.setAll(phoneDAO.getPhonesBySupplier(supplierId));
        phoneSectionLabel.setText("Phone numbers for: " + selectedSupplier.getName()
                + "  (" + phoneList.size() + " numbers)");
    }

    @FXML
    private void onAddPhone() {
        if (selectedSupplier == null) {
            showAlert(Alert.AlertType.WARNING, "No Supplier Selected",
                    "Select a supplier from the table first.");
            return;
        }
        String number = newPhoneField.getText().trim();
        if (number.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Empty Field", "Enter a phone number first.");
            return;
        }

        SupplierPhone phone = new SupplierPhone(selectedSupplier.getId(), number);
        if (phoneDAO.addPhone(phone)) {
            newPhoneField.clear();
            loadPhones(selectedSupplier.getId());
            setStatus("Phone number added");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add phone number.");
        }
    }

    @FXML
    private void onDeletePhone() {
        SupplierPhone selectedPhone = phonesTable.getSelectionModel().getSelectedItem();
        if (selectedPhone == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a phone number to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete phone: " + selectedPhone.getPhoneNumber());
        confirm.setContentText("This cannot be undone. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (phoneDAO.deletePhone(selectedPhone.getPhoneId())) {
                    loadPhones(selectedSupplier.getId());
                    setStatus("Phone number deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete phone number.");
                }
            }
        });
    }


    private void setStatus(String message) { statusLabel.setText(message); }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}