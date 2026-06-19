package com.example.comp333project.product;

import com.example.comp333project.category.Category;
import com.example.comp333project.category.CategoryDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class ProductController {

    @FXML private TextField   searchField;

    @FXML private TextField   idField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private TextField   nameField;
    @FXML private TextField   priceField;
    @FXML private TextField   descriptionField;
    @FXML private TextField   stockField;
    @FXML private CheckBox    disabledCheckBox;

    @FXML private Label       statusLabel;

    @FXML private TableView<Product>              productsTable;
    @FXML private TableColumn<Product, Integer>   idColumn;
    @FXML private TableColumn<Product, String>    categoryColumn;
    @FXML private TableColumn<Product, String>    nameColumn;
    @FXML private TableColumn<Product, BigDecimal>priceColumn;
    @FXML private TableColumn<Product, String>    descriptionColumn;
    @FXML private TableColumn<Product, Integer>   stockColumn;
    @FXML private TableColumn<Product, Boolean>   disabledColumn;

    private final ProductDAO  dao         = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ObservableList<Product> productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // load categories into combobox
        categoryComboBox.setItems(
                FXCollections.observableArrayList(categoryDAO.getAllCategories())
        );

        loadProducts();

        productsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> { if (newSel != null) populateForm(newSel); }
        );
    }

    private void loadProducts() {
        productList.setAll(dao.getAllProducts());
        productsTable.setItems(productList);
        setStatus("Loaded " + productList.size() + " products");
    }

    private void populateForm(Product p) {
        idField.setText(String.valueOf(p.getProductId()));
        nameField.setText(p.getProductName());
        priceField.setText(p.getPrice().toPlainString());
        descriptionField.setText(p.getDescription() != null ? p.getDescription() : "");
        stockField.setText(String.valueOf(p.getCurrentStock()));
        disabledCheckBox.setSelected(p.isDisabled());

        // select matching category in combobox
        categoryComboBox.getItems().stream()
                .filter(c -> c.getId() == p.getCategoryId())
                .findFirst()
                .ifPresent(categoryComboBox::setValue);
    }

    private void clearForm() {
        idField.clear();
        categoryComboBox.setValue(null);
        nameField.clear();
        priceField.clear();
        descriptionField.clear();
        stockField.clear();
        disabledCheckBox.setSelected(false);
        productsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (nameField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Product Name is required.");
            return false;
        }
        if (categoryComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Category.");
            return false;
        }
        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Enter a valid positive price (e.g. 25.00).");
            return false;
        }
        try {
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Stock", "Enter a valid non-negative stock number.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Product p = new Product(
                categoryComboBox.getValue().getId(),
                nameField.getText().trim(),
                new BigDecimal(priceField.getText().trim()),
                descriptionField.getText().trim(),
                Integer.parseInt(stockField.getText().trim()),
                disabledCheckBox.isSelected()
        );

        if (dao.addProduct(p)) {
            loadProducts();
            clearForm();
            setStatus("Product added (ID: " + p.getProductId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add product.");
        }
    }

    @FXML
    private void onUpdate() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a product from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setCategoryId(categoryComboBox.getValue().getId());
        selected.setProductName(nameField.getText().trim());
        selected.setPrice(new BigDecimal(priceField.getText().trim()));
        selected.setDescription(descriptionField.getText().trim());
        selected.setCurrentStock(Integer.parseInt(stockField.getText().trim()));
        selected.setDisabled(disabledCheckBox.isSelected());

        if (dao.updateProduct(selected)) {
            loadProducts();
            clearForm();
            setStatus("Product updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update product.");
        }
    }

    @FXML
    private void onDelete() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a product from the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete product: " + selected.getProductName());
        confirm.setContentText("This cannot be undone. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteProduct(selected.getProductId())) {
                    loadProducts();
                    clearForm();
                    setStatus("Product deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error",
                            "Failed to delete. Product may be linked to orders or reviews.");
                }
            }
        });
    }

    @FXML
    private void onDisable() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a product from the table first.");
            return;
        }
        if (dao.disableProduct(selected.getProductId())) {
            loadProducts();
            clearForm();
            setStatus("Product disabled");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to disable product.");
        }
    }

    @FXML
    private void onClear() {
        clearForm();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        // reload categories in case new ones were added
        categoryComboBox.setItems(
                FXCollections.observableArrayList(categoryDAO.getAllCategories())
        );
        loadProducts();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadProducts(); return; }

        List<Product> filtered = dao.getAllProducts().stream()
                .filter(p -> p.getProductName().toLowerCase().contains(query) ||
                        p.getCategoryName().toLowerCase().contains(query) ||
                        (p.getDescription() != null && p.getDescription().toLowerCase().contains(query)))
                .collect(Collectors.toList());

        productList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching products");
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
