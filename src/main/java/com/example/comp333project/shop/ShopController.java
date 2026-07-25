package com.example.comp333project.shop;

import com.example.comp333project.SceneUtil;
import com.example.comp333project.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class ShopController {

    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private Label totalLabel;

    // Products
    @FXML private TableView<ShopDAO.ShopProduct> productsTable;
    @FXML private TableColumn<ShopDAO.ShopProduct, String> colProductName;
    @FXML private TableColumn<ShopDAO.ShopProduct, String> colCategory;
    @FXML private TableColumn<ShopDAO.ShopProduct, Double> colPrice;
    @FXML private TableColumn<ShopDAO.ShopProduct, Integer> colStock;
    @FXML private Spinner<Integer> quantitySpinner;

    // Cart
    @FXML private TableView<ShopDAO.CartItem> cartTable;
    @FXML private TableColumn<ShopDAO.CartItem, String> colCartName;
    @FXML private TableColumn<ShopDAO.CartItem, Integer> colCartQty;
    @FXML private TableColumn<ShopDAO.CartItem, Double> colCartPrice;
    @FXML private TableColumn<ShopDAO.CartItem, Double> colCartSubtotal;
    @FXML private ComboBox<String> paymentMethodCombo;

    // My Orders
    @FXML private TableView<ShopDAO.MyOrder> ordersTable;
    @FXML private TableColumn<ShopDAO.MyOrder, Integer> colOrderId;
    @FXML private TableColumn<ShopDAO.MyOrder, LocalDate> colOrderDate;
    @FXML private TableColumn<ShopDAO.MyOrder, String> colOrderStatus;
    @FXML private TableColumn<ShopDAO.MyOrder, Double> colOrderAmount;
    @FXML private TableColumn<ShopDAO.MyOrder, String> colOrderMethod;

    // Review
    @FXML private ComboBox<Integer> ratingCombo;
    @FXML private TextField reviewCommentField;

    private final ShopDAO dao = new ShopDAO();
    private final ObservableList<ShopDAO.ShopProduct> productList = FXCollections.observableArrayList();
    private final ObservableList<ShopDAO.CartItem> cartList = FXCollections.observableArrayList();
    private final ObservableList<ShopDAO.MyOrder> orderList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + Session.getCustomerFullName());

        // Products columns
        colProductName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("category"));
        colPrice.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("stock"));

        // Cart columns
        colCartName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        colCartQty.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantity"));
        colCartPrice.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("price"));
        colCartSubtotal.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("subtotal"));

        // Orders columns
        colOrderId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("orderId"));
        colOrderDate.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("orderDate"));
        colOrderStatus.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));
        colOrderAmount.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("amount"));
        colOrderMethod.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("method"));

        productsTable.setItems(productList);
        cartTable.setItems(cartList);
        ordersTable.setItems(orderList);

        quantitySpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));

        paymentMethodCombo.setItems(FXCollections.observableArrayList("Cash", "Card"));
        paymentMethodCombo.setValue("Cash");

        ratingCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        ratingCombo.setValue(5);

        loadProducts();
        loadMyOrders();
    }

    @FXML
    private void onSubmitReview() {
        ShopDAO.ShopProduct selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select a product to review first.");
            return;
        }

        int rating = ratingCombo.getValue();
        String comment = reviewCommentField.getText() == null ? "" : reviewCommentField.getText().trim();

        if (comment.isEmpty()) {
            setStatus("Please write a short comment for your review.");
            return;
        }

        boolean success = dao.addReview(
                Session.getCustomer().getId(),
                selected.getProductId(),
                rating,
                comment
        );

        if (success) {
            reviewCommentField.clear();
            setStatus("⭐ Thank you! Your review for " + selected.getName() + " was submitted.");
        } else {
            setStatus("You have already reviewed " + selected.getName() + " — one review per product.");
        }
    }

    private void loadProducts() {
        productList.setAll(dao.getAvailableProducts());
    }

    private void loadMyOrders() {
        if (Session.isCustomerLoggedIn()) {
            orderList.setAll(dao.getCustomerOrders(Session.getCustomer().getId()));
        }
    }

    @FXML
    private void onAddToCart() {
        ShopDAO.ShopProduct selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select a product first.");
            return;
        }

        int qty = quantitySpinner.getValue();
        if (qty > selected.getStock()) {
            setStatus("Only " + selected.getStock() + " units available for " + selected.getName());
            return;
        }

        // If already in cart just increase the quantity
        for (ShopDAO.CartItem item : cartList) {
            if (item.getProductId() == selected.getProductId()) {
                int newQty = item.getQuantity() + qty;
                if (newQty > selected.getStock()) {
                    setStatus("Not enough stock for " + selected.getName());
                    return;
                }
                item.setQuantity(newQty);
                cartTable.refresh();
                updateTotal();
                setStatus(selected.getName() + " quantity updated.");
                return;
            }
        }

        cartList.add(new ShopDAO.CartItem(
                selected.getProductId(), selected.getName(), selected.getPrice(), qty));
        updateTotal();
        setStatus(selected.getName() + " added to cart.");
    }

    @FXML
    private void onRemoveFromCart() {
        ShopDAO.CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select a cart item to remove.");
            return;
        }
        cartList.remove(selected);
        updateTotal();
        setStatus("Item removed from cart.");
    }

    @FXML
    private void onCheckout() {
        if (cartList.isEmpty()) {
            setStatus("Your cart is empty.");
            return;
        }

        String method = paymentMethodCombo.getValue();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Order");
        confirm.setHeaderText("Place order for " + totalLabel.getText() + " paid by " + method + "?");
        confirm.setContentText("Your order will be processed immediately.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = dao.placeOrder(
                        Session.getCustomer().getId(),
                        cartList,
                        method
                );

                if (success) {
                    cartList.clear();
                    updateTotal();
                    loadProducts();   // stock changed
                    loadMyOrders();   // new order appears
                    setStatus("✅ Order placed successfully! Thank you.");
                } else {
                    setStatus("❌ Order failed — please check stock and try again.");
                }
            }
        });
    }

    @FXML
    private void onRefresh() {
        loadProducts();
        loadMyOrders();
        setStatus("Refreshed.");
    }

    @FXML
    private void onLogout(ActionEvent event) {
        Session.clear();
        SceneUtil.switchTo(event, "login.fxml", "Sales Management System — Login");
    }

    private void updateTotal() {
        double total = cartList.stream().mapToDouble(ShopDAO.CartItem::getSubtotal).sum();
        totalLabel.setText(String.format("₪%.2f", total));
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }
}





































































