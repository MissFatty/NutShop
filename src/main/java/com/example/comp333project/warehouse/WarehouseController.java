package com.example.comp333project.warehouse;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class WarehouseController {

    @FXML private TextField searchField;

    // Warehouse form
    @FXML private TextField idField;
    @FXML private TextField locationField;
    @FXML private TextField capacityField;
    @FXML private CheckBox disabledCheckBox;

    // Stock form
    @FXML private TextField stockWarehouseIdField;
    @FXML private TextField stockProductIdField;
    @FXML private TextField stockQuantityField;

    @FXML private Label statusLabel;

    // Warehouse table
    @FXML private TableView<Warehouse> warehouseTable;
    @FXML private TableColumn<Warehouse, Integer> idColumn;
    @FXML private TableColumn<Warehouse, String> locationColumn;
    @FXML private TableColumn<Warehouse, Integer> capacityColumn;
    @FXML private TableColumn<Warehouse, Boolean> disabledColumn;

    // Stock table
    @FXML private TableView<WarehouseStock> stockTable;
    @FXML private TableColumn<WarehouseStock, Integer> stockWarehouseIdColumn;
    @FXML private TableColumn<WarehouseStock, Integer> stockProductIdColumn;
    @FXML private TableColumn<WarehouseStock, Integer> stockQuantityColumn;

    private final WarehouseDAO dao = new WarehouseDAO();
    private final ObservableList<Warehouse> warehouseList = FXCollections.observableArrayList();
    private final ObservableList<WarehouseStock> stockList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadWarehouses();

        // When warehouse selected, load its stock
        warehouseTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        populateWarehouseForm(newSel);
                        loadStock(newSel.getId());
                    }
                }
        );

        // When stock row selected, populate stock form
        stockTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateStockForm(newSel);
                }
        );
    }

    private void loadWarehouses() {
        warehouseList.setAll(dao.getAllWarehouses());
        warehouseTable.setItems(warehouseList);
        setStatus("Loaded " + warehouseList.size() + " warehouses");
    }

    private void loadStock(int warehouseId) {
        stockList.setAll(dao.getStockByWarehouseId(warehouseId));
        stockTable.setItems(stockList);
    }

    private void populateWarehouseForm(Warehouse w) {
        idField.setText(String.valueOf(w.getId()));
        locationField.setText(w.getLocation());
        capacityField.setText(String.valueOf(w.getCapacity()));
        disabledCheckBox.setSelected(w.isDisabled());
    }

    private void populateStockForm(WarehouseStock s) {
        stockWarehouseIdField.setText(String.valueOf(s.getWarehouseId()));
        stockProductIdField.setText(String.valueOf(s.getProductId()));
        stockQuantityField.setText(String.valueOf(s.getQuantity()));
    }

    private void clearWarehouseForm() {
        idField.clear();
        locationField.clear();
        capacityField.clear();
        disabledCheckBox.setSelected(false);
        warehouseTable.getSelectionModel().clearSelection();
    }

    private void clearStockForm() {
        stockWarehouseIdField.clear();
        stockProductIdField.clear();
        stockQuantityField.clear();
        stockTable.getSelectionModel().clearSelection();
    }

    private boolean validateWarehouseForm() {
        if (locationField.getText().isBlank() || capacityField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Location and Capacity are required.");
            return false;
        }
        try {
            int cap = Integer.parseInt(capacityField.getText().trim());
            if (cap <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Capacity", "Capacity must be a positive number.");
            return false;
        }
        return true;
    }

    private boolean validateStockForm() {
        if (stockWarehouseIdField.getText().isBlank() || stockProductIdField.getText().isBlank()
                || stockQuantityField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Warehouse ID, Product ID and Quantity are all required.");
            return false;
        }
        try {
            Integer.parseInt(stockWarehouseIdField.getText().trim());
            Integer.parseInt(stockProductIdField.getText().trim());
            int qty = Integer.parseInt(stockQuantityField.getText().trim());
            if (qty < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "IDs and Quantity must be valid numbers.");
            return false;
        }
        return true;
    }

    // ─── WAREHOUSE ACTIONS ────────────────────────────────────

    @FXML
    private void onInsertWarehouse() {
        if (!validateWarehouseForm()) return;

        Warehouse w = new Warehouse(
                locationField.getText().trim(),
                Integer.parseInt(capacityField.getText().trim())
        );

        if (dao.addWarehouse(w)) {
            loadWarehouses();
            clearWarehouseForm();
            setStatus("Warehouse added (ID: " + w.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add warehouse.");
        }
    }

    @FXML
    private void onUpdateWarehouse() {
        Warehouse selected = warehouseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a warehouse from the table first.");
            return;
        }
        if (!validateWarehouseForm()) return;

        selected.setLocation(locationField.getText().trim());
        selected.setCapacity(Integer.parseInt(capacityField.getText().trim()));
        selected.setDisabled(disabledCheckBox.isSelected());

        if (dao.updateWarehouse(selected)) {
            loadWarehouses();
            clearWarehouseForm();
            setStatus("Warehouse updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update warehouse.");
        }
    }

    @FXML
    private void onDeleteWarehouse() {
        Warehouse selected = warehouseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a warehouse from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Warehouse #" + selected.getId());
        confirm.setContentText("This will also delete all stock records for this warehouse. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteWarehouse(selected.getId())) {
                    loadWarehouses();
                    stockList.clear();
                    clearWarehouseForm();
                    setStatus("Warehouse deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete warehouse.");
                }
            }
        });
    }

    // ─── STOCK ACTIONS ────────────────────────────────────────

    @FXML
    private void onAddStock() {
        if (!validateStockForm()) return;

        WarehouseStock stock = new WarehouseStock(
                Integer.parseInt(stockWarehouseIdField.getText().trim()),
                Integer.parseInt(stockProductIdField.getText().trim()),
                Integer.parseInt(stockQuantityField.getText().trim())
        );

        if (dao.addStock(stock)) {
            Warehouse selected = warehouseTable.getSelectionModel().getSelectedItem();
            if (selected != null) loadStock(selected.getId());
            clearStockForm();
            setStatus("Stock record added");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add stock. Product may already exist in this warehouse.");
        }
    }

    @FXML
    private void onUpdateStock() {
        WarehouseStock selected = stockTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a stock record from the table first.");
            return;
        }
        if (!validateStockForm()) return;

        selected.setQuantity(Integer.parseInt(stockQuantityField.getText().trim()));

        if (dao.updateStock(selected)) {
            Warehouse warehouse = warehouseTable.getSelectionModel().getSelectedItem();
            if (warehouse != null) loadStock(warehouse.getId());
            clearStockForm();
            setStatus("Stock updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update stock.");
        }
    }

    @FXML
    private void onDeleteStock() {
        WarehouseStock selected = stockTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a stock record from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Remove stock record?");
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteStock(selected.getWarehouseId(), selected.getProductId())) {
                    Warehouse warehouse = warehouseTable.getSelectionModel().getSelectedItem();
                    if (warehouse != null) loadStock(warehouse.getId());
                    clearStockForm();
                    setStatus("Stock record deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete stock record.");
                }
            }
        });
    }

    // ─── SHARED ACTIONS ───────────────────────────────────────

    @FXML
    private void onClear() {
        clearWarehouseForm();
        clearStockForm();
        stockList.clear();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        loadWarehouses();
        clearWarehouseForm();
        clearStockForm();
        stockList.clear();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadWarehouses();
            return;
        }

        List<Warehouse> filtered = dao.getAllWarehouses().stream()
                .filter(w -> w.getLocation().toLowerCase().contains(query) ||
                        String.valueOf(w.getId()).contains(query))
                .collect(Collectors.toList());

        warehouseList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching warehouses");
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