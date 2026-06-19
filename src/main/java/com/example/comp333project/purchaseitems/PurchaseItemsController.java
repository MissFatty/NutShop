package com.example.comp333project.purchaseitems;

import com.example.comp333project.product.Product;
import com.example.comp333project.product.ProductDAO;
import com.example.comp333project.purchase.Purchase;
import com.example.comp333project.purchase.PurchaseDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class PurchaseItemsController {

    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    // Selection + add-item form
    @FXML private ComboBox<Purchase> purchaseComboBox;
    @FXML private ComboBox<Product>  productComboBox;
    @FXML private TextField          quantityField;
    @FXML private TextField          costField;

    // Sub-table: items for selected purchase
    @FXML private Label                                subTableLabel;
    @FXML private TableView<PurchaseItem>              subTable;
    @FXML private TableColumn<PurchaseItem, String>    subProductCol;
    @FXML private TableColumn<PurchaseItem, Integer>   subQuantityCol;
    @FXML private TableColumn<PurchaseItem, BigDecimal>subCostCol;
    @FXML private TableColumn<PurchaseItem, BigDecimal>subTotalCol;
    @FXML private Label                                totalCostLabel;

    // Update fields for selected sub-table row
    @FXML private TextField updateQuantityField;
    @FXML private TextField updateCostField;

    // Main table: all purchase items
    @FXML private TableView<PurchaseItem>              mainTable;
    @FXML private TableColumn<PurchaseItem, Integer>   mainPurchaseCol;
    @FXML private TableColumn<PurchaseItem, String>    mainProductCol;
    @FXML private TableColumn<PurchaseItem, Integer>   mainQuantityCol;
    @FXML private TableColumn<PurchaseItem, BigDecimal>mainCostCol;
    @FXML private TableColumn<PurchaseItem, BigDecimal>mainTotalCol;

    private final PurchaseItemDAO dao         = new PurchaseItemDAO();
    private final PurchaseDAO     purchaseDAO = new PurchaseDAO();
    private final ProductDAO      productDAO  = new ProductDAO();

    private final ObservableList<PurchaseItem> mainList = FXCollections.observableArrayList();
    private final ObservableList<PurchaseItem> subList  = FXCollections.observableArrayList();

    private Purchase selectedPurchase = null;

    @FXML
    public void initialize() {
        purchaseComboBox.setItems(FXCollections.observableArrayList(purchaseDAO.getAllPurchases()));
        productComboBox.setItems(FXCollections.observableArrayList(productDAO.getActiveProducts()));

        subTable.setItems(subList);
        subTableLabel.setText("Select a purchase to view its items");

        loadMainTable();

        purchaseComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedPurchase = newVal;
                loadSubTable(newVal.getPurchaseId());
            }
        });

        subTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        updateQuantityField.setText(String.valueOf(newSel.getQuantity()));
                        updateCostField.setText(newSel.getCostPerItem().toPlainString());
                    }
                }
        );
    }

    private void loadMainTable() {
        mainList.setAll(dao.getAllItems());
        mainTable.setItems(mainList);
        setStatus("Loaded " + mainList.size() + " purchase items");
    }

    private void loadSubTable(int purchaseId) {
        subList.setAll(dao.getItemsByPurchase(purchaseId));
        subTableLabel.setText("Items for Purchase #" + purchaseId
                + "  (" + subList.size() + " items)");
        BigDecimal total = dao.getTotalCostForPurchase(purchaseId);
        totalCostLabel.setText("Total Cost: ₪" + total.toPlainString());
    }

    private void clearForm() {
        purchaseComboBox.setValue(null);
        productComboBox.setValue(null);
        quantityField.clear();
        costField.clear();
        updateQuantityField.clear();
        updateCostField.clear();
        subList.clear();
        selectedPurchase = null;
        subTableLabel.setText("Select a purchase to view its items");
        totalCostLabel.setText("Total Cost: ₪0.00");
        subTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void onAddItem() {
        if (purchaseComboBox.getValue() == null || productComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Selection",
                    "Please select both a Purchase and a Product.");
            return;
        }
        if (quantityField.getText().isBlank() || costField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field",
                    "Quantity and Cost Per Item are required.");
            return;
        }
        int quantity;
        BigDecimal cost;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Quantity", "Enter a valid positive whole number.");
            return;
        }
        try {
            cost = new BigDecimal(costField.getText().trim());
            if (cost.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Cost", "Enter a valid positive price.");
            return;
        }

        PurchaseItem item = new PurchaseItem(
                purchaseComboBox.getValue().getPurchaseId(),
                productComboBox.getValue().getProductId(),
                quantity, cost
        );

        if (dao.addItem(item)) {
            loadMainTable();
            loadSubTable(selectedPurchase.getPurchaseId());
            quantityField.clear();
            costField.clear();
            setStatus("Item added to purchase");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add item.");
        }
    }

    @FXML
    private void onUpdateItem() {
        PurchaseItem selected = subTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an item from the list first.");
            return;
        }
        if (updateQuantityField.getText().isBlank() || updateCostField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Enter quantity and cost to update.");
            return;
        }
        int quantity;
        BigDecimal cost;
        try {
            quantity = Integer.parseInt(updateQuantityField.getText().trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Quantity", "Enter a valid positive whole number.");
            return;
        }
        try {
            cost = new BigDecimal(updateCostField.getText().trim());
            if (cost.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Cost", "Enter a valid positive price.");
            return;
        }

        selected.setQuantity(quantity);
        selected.setCostPerItem(cost);

        if (dao.updateItem(selected)) {
            loadMainTable();
            loadSubTable(selectedPurchase.getPurchaseId());
            setStatus("Item updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update item.");
        }
    }

    @FXML
    private void onDeleteItem() {
        PurchaseItem selected = subTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an item from the list to remove.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Remove item: " + selected.getProductName());
        confirm.setContentText("This cannot be undone. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteItem(selected.getPurchaseItemId())) {
                    loadMainTable();
                    loadSubTable(selectedPurchase.getPurchaseId());
                    updateQuantityField.clear();
                    updateCostField.clear();
                    setStatus("Item removed");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove item.");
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
        purchaseComboBox.setItems(FXCollections.observableArrayList(purchaseDAO.getAllPurchases()));
        productComboBox.setItems(FXCollections.observableArrayList(productDAO.getActiveProducts()));
        loadMainTable();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadMainTable(); return; }

        List<PurchaseItem> filtered = dao.getAllItems().stream()
                .filter(i -> i.getProductName().toLowerCase().contains(query) ||
                        String.valueOf(i.getPurchaseId()).contains(query))
                .collect(Collectors.toList());

        mainList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching items");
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
