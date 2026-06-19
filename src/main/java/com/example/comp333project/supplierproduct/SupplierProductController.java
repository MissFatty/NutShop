package com.example.comp333project.supplierproduct;

import com.example.comp333project.product.Product;
import com.example.comp333project.product.ProductDAO;
import com.example.comp333project.supplier.Supplier;
import com.example.comp333project.supplier.SupplierDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class SupplierProductController {

    // Search
    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    // Link form
    @FXML private ComboBox<Supplier> supplierComboBox;
    @FXML private ComboBox<Product>  productComboBox;
    @FXML private TextField          supplyPriceField;

    // Sub-table: products for selected supplier
    @FXML private Label                              subTableLabel;
    @FXML private TableView<SupplierProduct>         subTable;
    @FXML private TableColumn<SupplierProduct, String>     subProductCol;
    @FXML private TableColumn<SupplierProduct, BigDecimal> subPriceCol;

    // Update price field
    @FXML private TextField updatePriceField;

    // Main table: all links
    @FXML private TableView<SupplierProduct>         mainTable;
    @FXML private TableColumn<SupplierProduct, String>     mainSupplierCol;
    @FXML private TableColumn<SupplierProduct, String>     mainProductCol;
    @FXML private TableColumn<SupplierProduct, BigDecimal> mainPriceCol;

    private final SupplierProductDAO dao         = new SupplierProductDAO();
    private final SupplierDAO        supplierDAO = new SupplierDAO();
    private final ProductDAO         productDAO  = new ProductDAO();

    private final ObservableList<SupplierProduct> mainList = FXCollections.observableArrayList();
    private final ObservableList<SupplierProduct> subList  = FXCollections.observableArrayList();

    private Supplier selectedSupplier = null;

    @FXML
    public void initialize() {
        supplierComboBox.setItems(FXCollections.observableArrayList(supplierDAO.getActiveSuppliers()));
        productComboBox.setItems(FXCollections.observableArrayList(productDAO.getActiveProducts()));

        subTable.setItems(subList);
        subTableLabel.setText("Select a supplier to see linked products");

        loadMainTable();

        // when supplier selected in combobox → load sub-table
        supplierComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedSupplier = newVal;
                loadSubTable(newVal.getId());
            }
        });

        // when row selected in sub-table → fill update price field
        subTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null)
                        updatePriceField.setText(newSel.getSupplyPrice().toPlainString());
                }
        );
    }

    private void loadMainTable() {
        mainList.setAll(dao.getAllSupplierProducts());
        mainTable.setItems(mainList);
        setStatus("Loaded " + mainList.size() + " supplier-product links");
    }

    private void loadSubTable(int supplierId) {
        subList.setAll(dao.getProductsBySupplier(supplierId));
        subTableLabel.setText("Products supplied by: " + selectedSupplier.getName()
                + "  (" + subList.size() + " products)");
    }

    private void clearForm() {
        supplierComboBox.setValue(null);
        productComboBox.setValue(null);
        supplyPriceField.clear();
        updatePriceField.clear();
        subList.clear();
        selectedSupplier = null;
        subTableLabel.setText("Select a supplier to see linked products");
        subTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void onLink() {
        if (supplierComboBox.getValue() == null || productComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Selection",
                    "Please select both a Supplier and a Product.");
            return;
        }
        if (supplyPriceField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Supply Price is required.");
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(supplyPriceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Enter a valid positive price.");
            return;
        }

        SupplierProduct sp = new SupplierProduct(
                supplierComboBox.getValue().getId(),
                productComboBox.getValue().getProductId(),
                price
        );

        if (dao.addSupplierProduct(sp)) {
            loadMainTable();
            if (selectedSupplier != null) loadSubTable(selectedSupplier.getId());
            supplyPriceField.clear();
            setStatus("Link added successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to add link. This supplier-product pair may already exist.");
        }
    }

    @FXML
    private void onUpdatePrice() {
        SupplierProduct selected = subTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a product from the supplier's list first.");
            return;
        }
        if (updatePriceField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Enter the new supply price.");
            return;
        }
        BigDecimal newPrice;
        try {
            newPrice = new BigDecimal(updatePriceField.getText().trim());
            if (newPrice.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Enter a valid positive price.");
            return;
        }

        if (dao.updateSupplyPrice(selected.getSupplierId(), selected.getProductId(), newPrice)) {
            loadMainTable();
            loadSubTable(selectedSupplier.getId());
            updatePriceField.clear();
            setStatus("Supply price updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update supply price.");
        }
    }

    @FXML
    private void onUnlink() {
        SupplierProduct selected = subTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a product from the supplier's list to remove.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Remove");
        confirm.setHeaderText("Remove link: " + selected.getProductName());
        confirm.setContentText("This removes the supplier-product relationship. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteSupplierProduct(selected.getSupplierId(), selected.getProductId())) {
                    loadMainTable();
                    loadSubTable(selectedSupplier.getId());
                    updatePriceField.clear();
                    setStatus("Link removed");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove link.");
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
        supplierComboBox.setItems(FXCollections.observableArrayList(supplierDAO.getActiveSuppliers()));
        productComboBox.setItems(FXCollections.observableArrayList(productDAO.getActiveProducts()));
        loadMainTable();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadMainTable(); return; }

        List<SupplierProduct> filtered = dao.getAllSupplierProducts().stream()
                .filter(sp -> sp.getSupplierName().toLowerCase().contains(query) ||
                        sp.getProductName().toLowerCase().contains(query))
                .collect(Collectors.toList());

        mainList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching links");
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
