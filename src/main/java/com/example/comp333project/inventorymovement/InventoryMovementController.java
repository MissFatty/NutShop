package com.example.comp333project.inventorymovement;

import com.example.comp333project.employee.Employee;
import com.example.comp333project.employee.EmployeeDAO;
import com.example.comp333project.order.Order;
import com.example.comp333project.order.OrderDAO;
import com.example.comp333project.product.Product;
import com.example.comp333project.product.ProductDAO;
import com.example.comp333project.purchase.Purchase;
import com.example.comp333project.purchase.PurchaseDAO;
import com.example.comp333project.warehouse.Warehouse;
import com.example.comp333project.warehouse.WarehouseDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class InventoryMovementController {

    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    // Form fields
    @FXML private TextField              idField;
    @FXML private ComboBox<Product>      productComboBox;
    @FXML private ComboBox<Employee>     employeeComboBox;
    @FXML private ComboBox<Warehouse>    warehouseComboBox;
    @FXML private ComboBox<String>       movementTypeComboBox;
    @FXML private ComboBox<Purchase>     purchaseComboBox;  // optional
    @FXML private ComboBox<Order>        orderComboBox;     // optional
    @FXML private TextField              quantityField;
    @FXML private Label                  movementDateLabel;

    // Table
    @FXML private TableView<InventoryMovement>            movementsTable;
    @FXML private TableColumn<InventoryMovement, Integer> idColumn;
    @FXML private TableColumn<InventoryMovement, String>  productColumn;
    @FXML private TableColumn<InventoryMovement, String>  employeeColumn;
    @FXML private TableColumn<InventoryMovement, String>  warehouseColumn;
    @FXML private TableColumn<InventoryMovement, String>  typeColumn;
    @FXML private TableColumn<InventoryMovement, Integer> quantityColumn;
    @FXML private TableColumn<InventoryMovement, LocalDate> dateColumn;

    private final InventoryMovementDAO dao         = new InventoryMovementDAO();
    private final ProductDAO           productDAO  = new ProductDAO();
    private final EmployeeDAO          employeeDAO = new EmployeeDAO();
    private final WarehouseDAO         warehouseDAO = new WarehouseDAO();
    private final PurchaseDAO          purchaseDAO  = new PurchaseDAO();
    private final OrderDAO             orderDAO     = new OrderDAO();

    private final ObservableList<InventoryMovement> movementList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        productComboBox.setItems(
                FXCollections.observableArrayList(productDAO.getActiveProducts()));
        employeeComboBox.setItems(
                FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
        warehouseComboBox.setItems(
                FXCollections.observableArrayList(warehouseDAO.getAllWarehouses()));
        purchaseComboBox.setItems(
                FXCollections.observableArrayList(purchaseDAO.getAllPurchases()));
        orderComboBox.setItems(
                FXCollections.observableArrayList(orderDAO.getAllOrders()));

        movementTypeComboBox.setItems(
                FXCollections.observableArrayList("Sale", "Restock", "Damage"));

        loadMovements();
    }

    private void loadMovements() {
        movementList.setAll(dao.getAllMovements());
        movementsTable.setItems(movementList);
        setStatus("Loaded " + movementList.size() + " inventory movements");
    }

    private void clearForm() {
        idField.clear();
        productComboBox.setValue(null);
        employeeComboBox.setValue(null);
        warehouseComboBox.setValue(null);
        movementTypeComboBox.setValue(null);
        purchaseComboBox.setValue(null);
        orderComboBox.setValue(null);
        quantityField.clear();
        movementDateLabel.setText("");
        movementsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (productComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Product.");
            return false;
        }
        if (employeeComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select an Employee.");
            return false;
        }
        if (warehouseComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Warehouse.");
            return false;
        }
        if (movementTypeComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Movement Type.");
            return false;
        }
        if (quantityField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Quantity Changed is required.");
            return false;
        }
        try {
            Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Quantity",
                    "Enter a whole number. Use negative for Sale/Damage, positive for Restock.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Integer purchaseId = purchaseComboBox.getValue() != null
                ? purchaseComboBox.getValue().getPurchaseId() : null;
        Integer orderId = orderComboBox.getValue() != null
                ? orderComboBox.getValue().getId() : null;

        InventoryMovement m = new InventoryMovement(
                productComboBox.getValue().getProductId(),
                employeeComboBox.getValue().getId(),
                purchaseId,
                orderId,
                warehouseComboBox.getValue().getId(),
                Integer.parseInt(quantityField.getText().trim()),
                movementTypeComboBox.getValue()
        );

        if (dao.addMovement(m)) {
            loadMovements();
            clearForm();
            setStatus("Movement recorded (ID: " + m.getMovementId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to record movement.");
        }
    }

    @FXML
    private void onDelete() {
        InventoryMovement selected = movementsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a movement from the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete movement #" + selected.getMovementId());
        confirm.setContentText("This cannot be undone. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteMovement(selected.getMovementId())) {
                    loadMovements();
                    clearForm();
                    setStatus("Movement deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete movement.");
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
        productComboBox.setItems(
                FXCollections.observableArrayList(productDAO.getActiveProducts()));
        employeeComboBox.setItems(
                FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
        warehouseComboBox.setItems(
                FXCollections.observableArrayList(warehouseDAO.getAllWarehouses()));
        purchaseComboBox.setItems(
                FXCollections.observableArrayList(purchaseDAO.getAllPurchases()));
        orderComboBox.setItems(
                FXCollections.observableArrayList(orderDAO.getAllOrders()));
        loadMovements();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadMovements(); return; }

        List<InventoryMovement> filtered = dao.getAllMovements().stream()
                .filter(m -> m.getProductName().toLowerCase().contains(query) ||
                        m.getEmployeeName().toLowerCase().contains(query) ||
                        m.getWarehouseName().toLowerCase().contains(query) ||
                        m.getMovementType().toLowerCase().contains(query))
                .collect(Collectors.toList());

        movementList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching movements");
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
