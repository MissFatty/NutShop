package com.example.comp333project.payment;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentController {

    @FXML private TextField searchField;

    @FXML private TextField idField;
    @FXML private TextField orderIdField;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> paymentMethodCombo;

    @FXML private Label statusLabel;

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Integer> idColumn;
    @FXML private TableColumn<Payment, Integer> orderIdColumn;
    @FXML private TableColumn<Payment, Double> amountColumn;
    @FXML private TableColumn<Payment, String> paymentMethodColumn;
    @FXML private TableColumn<Payment, LocalDateTime> transactionDateColumn;

    private final PaymentDAO dao = new PaymentDAO();
    private final ObservableList<Payment> paymentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        paymentMethodCombo.setItems(FXCollections.observableArrayList("Cash", "Card"));

        loadPayments();

        paymentsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateForm(newSel);
                }
        );
    }

    private void loadPayments() {
        paymentList.setAll(dao.getAllPayments());
        paymentsTable.setItems(paymentList);
        setStatus("Loaded " + paymentList.size() + " payments");
    }

    private void populateForm(Payment p) {
        idField.setText(String.valueOf(p.getId()));
        orderIdField.setText(String.valueOf(p.getOrderId()));
        amountField.setText(String.valueOf(p.getAmount()));
        paymentMethodCombo.setValue(p.getPaymentMethod());
    }

    private void clearForm() {
        idField.clear();
        orderIdField.clear();
        amountField.clear();
        paymentMethodCombo.setValue(null);
        paymentsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (orderIdField.getText().isBlank() || amountField.getText().isBlank()
                || paymentMethodCombo.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Order ID, Amount, and Payment Method are all required.");
            return false;
        }
        try {
            int orderId = Integer.parseInt(orderIdField.getText().trim());
            if (orderId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Order ID",
                    "Order ID must be a positive number.");
            return false;
        }
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Amount",
                    "Amount must be a positive number.");
            return false;
        }
        return true;
    }

    @FXML
    private void onInsert() {
        if (!validateForm()) return;

        Payment p = new Payment(
                Integer.parseInt(orderIdField.getText().trim()),
                Double.parseDouble(amountField.getText().trim()),
                paymentMethodCombo.getValue()
        );

        if (dao.addPayment(p)) {
            loadPayments();
            clearForm();
            setStatus("Payment added (ID: " + p.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to add payment. The order may already have a payment.");
        }
    }

    @FXML
    private void onUpdate() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a payment from the table first.");
            return;
        }
        if (!validateForm()) return;

        selected.setOrderId(Integer.parseInt(orderIdField.getText().trim()));
        selected.setAmount(Double.parseDouble(amountField.getText().trim()));
        selected.setPaymentMethod(paymentMethodCombo.getValue());

        if (dao.updatePayment(selected)) {
            loadPayments();
            clearForm();
            setStatus("Payment updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update payment.");
        }
    }

    @FXML
    private void onDelete() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select a payment from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete payment for Order #" + selected.getOrderId());
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deletePayment(selected.getId())) {
                    loadPayments();
                    clearForm();
                    setStatus("Payment deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete payment.");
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
        loadPayments();
        clearForm();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadPayments();
            return;
        }

        List<Payment> filtered = dao.getAllPayments().stream()
                .filter(p -> String.valueOf(p.getOrderId()).contains(query) ||
                        p.getPaymentMethod().toLowerCase().contains(query) ||
                        String.valueOf(p.getAmount()).contains(query))
                .collect(Collectors.toList());

        paymentList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching payments");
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
