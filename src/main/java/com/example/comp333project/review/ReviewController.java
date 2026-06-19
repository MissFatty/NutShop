package com.example.comp333project.review;

import com.example.comp333project.customer.Customer;
import com.example.comp333project.customer.CustomerDAO;
import com.example.comp333project.product.Product;
import com.example.comp333project.product.ProductDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReviewController {

    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    // Form fields
    @FXML private TextField              idField;
    @FXML private ComboBox<Customer>     customerComboBox;
    @FXML private ComboBox<Product>      productComboBox;
    @FXML private ComboBox<Integer>      ratingComboBox;
    @FXML private TextField              commentField;
    @FXML private Label                  reviewDateLabel;

    // Table
    @FXML private TableView<Review>                   reviewsTable;
    @FXML private TableColumn<Review, Integer>        idColumn;
    @FXML private TableColumn<Review, String>         customerColumn;
    @FXML private TableColumn<Review, String>         productColumn;
    @FXML private TableColumn<Review, Integer>        ratingColumn;
    @FXML private TableColumn<Review, String>         commentColumn;
    @FXML private TableColumn<Review, LocalDate>      dateColumn;

    private final ReviewDAO   dao         = new ReviewDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO  productDAO  = new ProductDAO();

    private final ObservableList<Review> reviewList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        customerComboBox.setItems(
                FXCollections.observableArrayList(customerDAO.getAllCustomers()));
        productComboBox.setItems(
                FXCollections.observableArrayList(productDAO.getActiveProducts()));
        ratingComboBox.setItems(
                FXCollections.observableArrayList(1, 2, 3, 4, 5));

        loadReviews();

        reviewsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> { if (newSel != null) populateForm(newSel); }
        );
    }

    private void loadReviews() {
        reviewList.setAll(dao.getAllReviews());
        reviewsTable.setItems(reviewList);
        setStatus("Loaded " + reviewList.size() + " reviews");
    }

    private void populateForm(Review r) {
        idField.setText(String.valueOf(r.getReviewId()));
        ratingComboBox.setValue(r.getRating());
        commentField.setText(r.getComment() != null ? r.getComment() : "");
        reviewDateLabel.setText(r.getReviewDate() != null ? r.getReviewDate().toString() : "");

        customerComboBox.getItems().stream()
                .filter(c -> c.getId() == r.getCustomerId())
                .findFirst().ifPresent(customerComboBox::setValue);

        productComboBox.getItems().stream()
                .filter(p -> p.getProductId() == r.getProductId())
                .findFirst().ifPresent(productComboBox::setValue);
    }

    private void clearForm() {
        idField.clear();
        customerComboBox.setValue(null);
        productComboBox.setValue(null);
        ratingComboBox.setValue(null);
        commentField.clear();
        reviewDateLabel.setText("");
        reviewsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (customerComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Customer.");
            return false;
        }
        if (productComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Product.");
            return false;
        }
        if (ratingComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Field", "Please select a Rating (1-5).");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Review r = new Review(
                customerComboBox.getValue().getId(),
                productComboBox.getValue().getProductId(),
                ratingComboBox.getValue(),
                commentField.getText().trim()
        );

        if (dao.addReview(r)) {
            loadReviews();
            clearForm();
            setStatus("Review added (ID: " + r.getReviewId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add review.");
        }
    }

    @FXML
    private void onUpdate() {
        Review selected = reviewsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a review from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setCustomerId(customerComboBox.getValue().getId());
        selected.setProductId(productComboBox.getValue().getProductId());
        selected.setRating(ratingComboBox.getValue());
        selected.setComment(commentField.getText().trim());

        if (dao.updateReview(selected)) {
            loadReviews();
            clearForm();
            setStatus("Review updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update review.");
        }
    }

    @FXML
    private void onDelete() {
        Review selected = reviewsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a review from the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete review #" + selected.getReviewId());
        confirm.setContentText("This cannot be undone. Continue?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteReview(selected.getReviewId())) {
                    loadReviews();
                    clearForm();
                    setStatus("Review deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete review.");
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
        customerComboBox.setItems(
                FXCollections.observableArrayList(customerDAO.getAllCustomers()));
        productComboBox.setItems(
                FXCollections.observableArrayList(productDAO.getActiveProducts()));
        loadReviews();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) { loadReviews(); return; }

        List<Review> filtered = dao.getAllReviews().stream()
                .filter(r -> r.getCustomerName().toLowerCase().contains(query) ||
                        r.getProductName().toLowerCase().contains(query) ||
                        (r.getComment() != null && r.getComment().toLowerCase().contains(query)))
                .collect(Collectors.toList());

        reviewList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching reviews");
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
