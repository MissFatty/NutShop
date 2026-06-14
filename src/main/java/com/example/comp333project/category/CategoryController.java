package com.example.comp333project.category;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryController {

    @FXML private TextField searchField;

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private CheckBox disabledCheckBox;

    @FXML private Label statusLabel;

    @FXML private TableView<Category> categoriesTable;
    @FXML private TableColumn<Category, Integer> idColumn;
    @FXML private TableColumn<Category, String>  nameColumn;
    @FXML private TableColumn<Category, String>  descriptionColumn;
    @FXML private TableColumn<Category, Boolean> disabledColumn;

    private final CategoryDAO dao = new CategoryDAO();
    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadCategories();

        categoriesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateForm(newSel);
                }
        );
    }

    private void loadCategories() {
        categoryList.setAll(dao.getAllCategories());
        categoriesTable.setItems(categoryList);
        setStatus("Loaded " + categoryList.size() + " categories");
    }

    private void populateForm(Category c) {
        idField.setText(String.valueOf(c.getId()));
        nameField.setText(c.getName());
        descriptionField.setText(c.getDescription() != null ? c.getDescription() : "");
        disabledCheckBox.setSelected(c.isDisabled());
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        descriptionField.clear();
        disabledCheckBox.setSelected(false);
        categoriesTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (nameField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Category Name is required.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Category c = new Category(
                nameField.getText().trim(),
                descriptionField.getText().trim(),
                disabledCheckBox.isSelected()
        );

        if (dao.addCategory(c)) {
            loadCategories();
            clearForm();
            setStatus("Category added (ID: " + c.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add category. Name may already exist.");
        }
    }

    @FXML
    private void onUpdate() {
        Category selected = categoriesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a category from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setName(nameField.getText().trim());
        selected.setDescription(descriptionField.getText().trim());
        selected.setDisabled(disabledCheckBox.isSelected());

        if (dao.updateCategory(selected)) {
            loadCategories();
            clearForm();
            setStatus("Category updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update category.");
        }
    }

    @FXML
    private void onDelete() {
        Category selected = categoriesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a category from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete category: " + selected.getName());
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteCategory(selected.getId())) {
                    loadCategories();
                    clearForm();
                    setStatus("Category deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error",
                            "Failed to delete. This category may be used by products.");
                }
            }
        });
    }

    @FXML
    private void onDisable() {
        Category selected = categoriesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a category from the table first.");
            return;
        }
        if (dao.disableCategory(selected.getId())) {
            loadCategories();
            clearForm();
            setStatus("Category disabled (hidden from products)");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to disable category.");
        }
    }

    @FXML
    private void onClear() {
        clearForm();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        loadCategories();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadCategories();
            return;
        }

        List<Category> filtered = dao.getAllCategories().stream()
                .filter(c -> c.getName().toLowerCase().contains(query) ||
                        (c.getDescription() != null && c.getDescription().toLowerCase().contains(query)))
                .collect(Collectors.toList());

        categoryList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching categories");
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
