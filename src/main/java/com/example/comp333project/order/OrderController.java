package com.example.comp333project.order;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class OrderController {

    @FXML private TextField searchField;

    // Order form fields
    @FXML private TextField idField;
    @FXML private TextField customerIdField;
    @FXML private TextField employeeIdField;
    @FXML private ComboBox<String> orderStatusCombo;

    // Order items form fields
    @FXML private TextField orderItemIdField;
    @FXML private TextField itemOrderIdField;
    @FXML private TextField productIdField;
    @FXML private TextField quantityField;
    @FXML private TextField pricePerItemField;

    @FXML private Label statusLabel;

    // Order table
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> idColumn;
    @FXML private TableColumn<Order, Integer> customerIdColumn;
    @FXML private TableColumn<Order, Integer> employeeIdColumn;
    @FXML private TableColumn<Order, String> orderDateColumn;
    @FXML private TableColumn<Order, String> orderStatusColumn;

    // Order items table
    @FXML private TableView<OrderItem> orderItemsTable;
    @FXML private TableColumn<OrderItem, Integer> orderItemIdColumn;
    @FXML private TableColumn<OrderItem, Integer> itemOrderIdColumn;
    @FXML private TableColumn<OrderItem, Integer> productIdColumn;
    @FXML private TableColumn<OrderItem, Integer> quantityColumn;
    @FXML private TableColumn<OrderItem, Double> pricePerItemColumn;

    private final OrderDAO dao = new OrderDAO();
    private final ObservableList<Order> orderList = FXCollections.observableArrayList();
    private final ObservableList<OrderItem> orderItemList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        orderStatusCombo.setItems(FXCollections.observableArrayList("Pending", "Completed", "Cancelled"));

        loadOrders();

        // When an order is selected, load its items
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        populateOrderForm(newSel);
                        loadOrderItems(newSel.getId());
                    }
                }
        );

        orderItemsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) populateItemForm(newSel);
                }
        );
    }

    private void loadOrders() {
        orderList.setAll(dao.getAllOrders());
        ordersTable.setItems(orderList);
        setStatus("Loaded " + orderList.size() + " orders");
    }

    private void loadOrderItems(int orderId) {
        orderItemList.setAll(dao.getItemsByOrderId(orderId));
        orderItemsTable.setItems(orderItemList);
    }

    private void populateOrderForm(Order o) {
        idField.setText(String.valueOf(o.getId()));
        customerIdField.setText(String.valueOf(o.getCustomerId()));
        employeeIdField.setText(String.valueOf(o.getEmployeeId()));
        orderStatusCombo.setValue(o.getOrderStatus());
    }

    private void populateItemForm(OrderItem oi) {
        orderItemIdField.setText(String.valueOf(oi.getOrderItemId()));
        itemOrderIdField.setText(String.valueOf(oi.getOrderId()));
        productIdField.setText(String.valueOf(oi.getProductId()));
        quantityField.setText(String.valueOf(oi.getQuantity()));
        pricePerItemField.setText(String.valueOf(oi.getPricePerItem()));
    }

    private void clearOrderForm() {
        idField.clear();
        customerIdField.clear();
        employeeIdField.clear();
        orderStatusCombo.setValue(null);
        ordersTable.getSelectionModel().clearSelection();
    }

    private void clearItemForm() {
        orderItemIdField.clear();
        itemOrderIdField.clear();
        productIdField.clear();
        quantityField.clear();
        pricePerItemField.clear();
        orderItemsTable.getSelectionModel().clearSelection();
    }

    private boolean validateOrderForm() {
        if (customerIdField.getText().isBlank() || employeeIdField.getText().isBlank()
                || orderStatusCombo.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Customer ID, Employee ID, and Status are all required.");
            return false;
        }
        try {
            Integer.parseInt(customerIdField.getText().trim());
            Integer.parseInt(employeeIdField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input",
                    "Customer ID and Employee ID must be numbers.");
            return false;
        }
        return true;
    }

    private boolean validateItemForm() {
        if (itemOrderIdField.getText().isBlank() || productIdField.getText().isBlank()
                || quantityField.getText().isBlank() || pricePerItemField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Order ID, Product ID, Quantity and Price are all required.");
            return false;
        }
        try {
            Integer.parseInt(itemOrderIdField.getText().trim());
            Integer.parseInt(productIdField.getText().trim());
            Integer.parseInt(quantityField.getText().trim());
            Double.parseDouble(pricePerItemField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input",
                    "Please enter valid numbers in all fields.");
            return false;
        }
        return true;
    }

    // ─── ORDER ACTIONS ────────────────────────────────────────

    @FXML
    private void onInsertOrder() {
        if (!validateOrderForm()) return;

        Order o = new Order(
                Integer.parseInt(customerIdField.getText().trim()),
                Integer.parseInt(employeeIdField.getText().trim()),
                orderStatusCombo.getValue()
        );

        if (dao.addOrder(o)) {
            loadOrders();
            clearOrderForm();
            setStatus("Order added (ID: " + o.getId() + ")");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add order.");
        }
    }

    @FXML
    private void onUpdateOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an order from the table first.");
            return;
        }
        if (!validateOrderForm()) return;

        selected.setCustomerId(Integer.parseInt(customerIdField.getText().trim()));
        selected.setEmployeeId(Integer.parseInt(employeeIdField.getText().trim()));
        selected.setOrderStatus(orderStatusCombo.getValue());

        if (dao.updateOrder(selected)) {
            loadOrders();
            clearOrderForm();
            setStatus("Order updated successfully");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update order.");
        }
    }

    @FXML
    private void onDeleteOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an order from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Order #" + selected.getId());
        confirm.setContentText("This will also delete all order items. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteOrder(selected.getId())) {
                    loadOrders();
                    orderItemList.clear();
                    clearOrderForm();
                    setStatus("Order deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete order.");
                }
            }
        });
    }

    // ─── ORDER ITEM ACTIONS ───────────────────────────────────

    @FXML
    private void onInsertItem() {
        if (!validateItemForm()) return;

        OrderItem item = new OrderItem(
                Integer.parseInt(itemOrderIdField.getText().trim()),
                Integer.parseInt(productIdField.getText().trim()),
                Integer.parseInt(quantityField.getText().trim()),
                Double.parseDouble(pricePerItemField.getText().trim())
        );

        if (dao.addOrderItem(item)) {
            Order selected = ordersTable.getSelectionModel().getSelectedItem();
            if (selected != null) loadOrderItems(selected.getId());
            clearItemForm();
            setStatus("Order item added");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add order item.");
        }
    }

    @FXML
    private void onDeleteItem() {
        OrderItem selected = orderItemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select an item from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Order Item #" + selected.getOrderItemId());
        confirm.setContentText("This cannot be undone. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (dao.deleteOrderItem(selected.getOrderItemId())) {
                    Order order = ordersTable.getSelectionModel().getSelectedItem();
                    if (order != null) loadOrderItems(order.getId());
                    clearItemForm();
                    setStatus("Order item deleted");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete order item.");
                }
            }
        });
    }

    // ─── SHARED ACTIONS ───────────────────────────────────────

    @FXML
    private void onClear() {
        clearOrderForm();
        clearItemForm();
        orderItemList.clear();
        setStatus("Form cleared");
    }

    @FXML
    private void onRefresh() {
        loadOrders();
        clearOrderForm();
        clearItemForm();
        orderItemList.clear();
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadOrders();
            return;
        }

        List<Order> filtered = dao.getAllOrders().stream()
                .filter(o -> String.valueOf(o.getId()).contains(query) ||
                        String.valueOf(o.getCustomerId()).contains(query) ||
                        o.getOrderStatus().toLowerCase().contains(query))
                .collect(Collectors.toList());

        orderList.setAll(filtered);
        setStatus("Found " + filtered.size() + " matching orders");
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