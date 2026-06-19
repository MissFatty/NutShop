package com.example.comp333project.purchase;

import com.example.comp333project.employee.Employee;
import com.example.comp333project.employee.EmployeeDAO;
import com.example.comp333project.supplier.Supplier;
import com.example.comp333project.supplier.SupplierDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PurchaseController {

    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    // Form fields
    @FXML private TextField          idField;
    @FXML private ComboBox<Supplier> supplierComboBox;
    @FXML private ComboBox<Employee> employeeComboBox;
    @FXML private Label              purchaseDateLabel;
    @FXML private CheckBox           disabledCheckBox;

    // Table
    @FXML private TableView<Purchase>            purchasesTable;
    @FXML private TableColumn<Purchase, Integer>  idColumn;
    @FXML private TableColumn<Purchase, String>   supplierColumn;
    @FXML private TableColumn<Purchase, String>   employeeColumn;
    @FXML private TableColumn<Purchase, LocalDate>dateColumn;
    @FXML private TableColumn<Purchase, Boolean>  disabledColumn;

    private final PurchaseDAO dao         = new PurchaseDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final ObservableList<Purchase> purchaseList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        supplierComboBox.setItems(
                FXCollections.observableArrayList(supplierDAO.getActiveSuppliers()));
        employeeComboBox.setItems(
                FXCollections.observableArrayList(employeeDAO.getAllEmployees()));

        loadPurchases();

        purchasesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> { if (newSel != null) populateForm(newSel); }
        );
    }

    private void loadPurchases() {
        purchaseList.setAll(dao.getAllPurchases());
        purchasesTable.setItems(purchaseList);
        setStatus("Loaded " + purchaseList.size() + " purchases");
    }

    private void populateForm(Purchase p) {
        idField.setText(String.valueOf(p.getPurchaseId()));
        purchaseDateLabel.setText(p.getPurchaseDate() != null ? p.getPurchaseDate().toString() : "");
        disabledCheckBox.setSelected(p.isDisabled());

        supplierComboBox.getItems().stream()
                .filter(s -> s.getId() == p.getSupplierId())
                .findFirst().ifPresent(supplierComboBox::setValue);

        employeeComboBox.getItems().stream()
                .filter(e -> e.getId() == p.getEmployeeId())
                .findFirst().ifPresent(employeeComboBox::setValue);
    }

    private void clearForm() {
        idField.clear();
        supplierComboBox.setValue(null);
        employeeComboBox.setValue(null);
        purchaseDateLabel.setText("");
        disabledCheckBox.setSelected(false);
        purchasesTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (supplierComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Supplier.");
            return false;
        }
        if (employeeComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select an Employee.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Purchase p = new Purchase(
                supplierComboBox.getValue().getId(),
                employeeComboBox.getValue().getId()
        );

        if (dao.addPurchase(p)) {
            loadPurchases();
            clearForm();
            setStatus("Purchase recorded (ID: " + p.getPurchaseId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to record purchase.");
        }
    }

    @FXML
    private void onUpdate() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a purchase from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setSupplierId(supplierComboBox.getValue().getId());
        selected.setEmployeeId(employeeComboBox.getValue().getId());
        selected.setDisabled(disabledCheckBox.isSelected());

        if (dao.updatePurchase(selected)) {
            loadPurchases();
            clearForm();
            setStatus("Purchase updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update purchase.");
        }
    }

    @FXML
    private void onDelete() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a purchase from the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete purchase #" + selected.getPurchaseId());
        confirm.setContentText("This will also delete its purchase items. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deletePurchase(selected.getPurchaseId())) {
                    loadPurchases();
                    clearForm();
                    setStatus("Purchase deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete purchase.");
                }
            }
        });
    }

    @FXML
    private void onDisable() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a purchase from the table first.");
            return;
        }
        if (dao.disablePurchase(selected.getPurchaseId())) {
            loadPurchases();
            clearForm();
            setStatus("Purchase disabled");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to disable purchase.");
        }
    }

    @FXML
    private void onClear() {
        clearForm();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        supplierComboBox.setItems(
                FXCollections.observableArrayList(supplierDAO.getActiveSuppliers()));
        employeeComboBox.setItems(
                FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
        loadPurchases();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadPurchases(); return; }

        List<Purchase> filtered = dao.getAllPurchases().stream()
                .filter(p -> p.getSupplierName().toLowerCase().contains(query) ||
                        p.getEmployeeName().toLowerCase().contains(query))
                .collect(Collectors.toList());

        purchaseList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching purchases");
    }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
