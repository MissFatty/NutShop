
package com.example.comp333project.shop;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShopDAO {

    // The dedicated "Online Store" system employee (see migration SQL).
    // Used so customer self-service orders don't inflate real employees' stats.
    private static final int SYSTEM_EMPLOYEE_ID = 6; // Online Store
    private static final int DEFAULT_WAREHOUSE_ID = 1; // Main store warehouse

    // ─── SHOP PRODUCT (what the customer sees) ────────────────
    public static class ShopProduct {
        private final int productId;
        private final String name;
        private final String category;
        private final double price;
        private final int stock;

        public ShopProduct(int productId, String name, String category, double price, int stock) {
            this.productId = productId;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }

        public int getProductId() { return productId; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
    }

    // ─── CART ITEM ────────────────────────────────────────────
    public static class CartItem {
        private final int productId;
        private final String name;
        private final double price;
        private int quantity;

        public CartItem(int productId, String name, double price, int quantity) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public int getProductId() { return productId; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getSubtotal() { return price * quantity; }
    }

    // ─── CUSTOMER ORDER HISTORY ROW ───────────────────────────
    public static class MyOrder {
        private final int orderId;
        private final LocalDate orderDate;
        private final String status;
        private final double amount;
        private final String method;

        public MyOrder(int orderId, LocalDate orderDate, String status, double amount, String method) {
            this.orderId = orderId;
            this.orderDate = orderDate;
            this.status = status;
            this.amount = amount;
            this.method = method;
        }

        public int getOrderId() { return orderId; }
        public LocalDate getOrderDate() { return orderDate; }
        public String getStatus() { return status; }
        public double getAmount() { return amount; }
        public String getMethod() { return method; }
    }

    // ─── LOAD PRODUCTS AVAILABLE TO BUY ───────────────────────
    public List<ShopProduct> getAvailableProducts() {
        String sql = """
                SELECT p.Product_ID, p.Product_Name, c.Category_Name,
                       p.Price, p.CurrentStock
                FROM Product p
                JOIN Category c ON c.Category_ID = p.Category_ID
                WHERE p.Disabled_Product = FALSE AND p.CurrentStock > 0
                ORDER BY c.Category_Name, p.Product_Name
                """;

        List<ShopProduct> products = new ArrayList<>();
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(new ShopProduct(
                            rs.getInt("Product_ID"),
                            rs.getString("Product_Name"),
                            rs.getString("Category_Name"),
                            rs.getDouble("Price"),
                            rs.getInt("CurrentStock")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    // ─── CUSTOMER ORDER HISTORY ───────────────────────────────
    public List<MyOrder> getCustomerOrders(int customerId) {
        String sql = """
                SELECT o.Order_ID, o.OrderDate, o.OrderStatus,
                       COALESCE(p.PaymentAmount, 0) AS amount,
                       COALESCE(p.PaymentMethod, 'N/A') AS method
                FROM `Order` o
                LEFT JOIN Payment p ON p.Order_ID = o.Order_ID
                WHERE o.Customer_ID = ?
                ORDER BY o.Order_ID DESC
                """;

        List<MyOrder> orders = new ArrayList<>();
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(new MyOrder(
                                rs.getInt("Order_ID"),
                                rs.getDate("OrderDate").toLocalDate(),
                                rs.getString("OrderStatus"),
                                rs.getDouble("amount"),
                                rs.getString("method")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // ─── CHECKOUT — one atomic TRANSACTION ────────────────────
    // Creates: Order → OrderItems → stock update → InventoryMovement → Payment
    // Everything commits together, or everything rolls back on failure.
    public boolean placeOrder(int customerId, List<CartItem> cart, String paymentMethod) {
        String insertOrder = "INSERT INTO `Order` (Customer_ID, Employee_ID, OrderStatus) " +
                "VALUES (?, ?, 'Completed')";
        String insertItem = "INSERT INTO OrderItems (Order_ID, Product_ID, Quantity, PricePerItem) " +
                "VALUES (?, ?, ?, ?)";
        String updateStock = "UPDATE Product SET CurrentStock = CurrentStock - ? " +
                "WHERE Product_ID = ? AND CurrentStock >= ?";
        String updateWarehouseStock = "UPDATE WarehouseStock SET Quantity = Quantity - ? " +
                "WHERE Warehouse_ID = ? AND Product_ID = ? AND Quantity >= ?";
        String insertMovement = "INSERT INTO InventoryMovement " +
                "(Product_ID, Employee_ID, Purchase_ID, Order_ID, Warehouse_ID, QuantityChanged, MovementType) " +
                "VALUES (?, ?, NULL, ?, ?, ?, 'Sale')";
        String insertPayment = "INSERT INTO Payment (Order_ID, PaymentAmount, PaymentMethod, TransactionDate) " +
                "VALUES (?, ?, ?, NOW())";

        Connection conn = null;
        try {
            conn = DataBaseConnection.getConnection();
            conn.setAutoCommit(false); // start transaction

            // 1) Create the order
            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);
                ps.setInt(2, SYSTEM_EMPLOYEE_ID);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Failed to create order");
                    orderId = keys.getInt(1);
                }
            }

            double total = 0;

            // 2) For each cart item: order line + stock decrease + Sale movement
            for (CartItem item : cart) {
                try (PreparedStatement ps = conn.prepareStatement(insertItem)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getProductId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getPrice());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateStock)) {
                    ps.setInt(1, item.getQuantity());
                    ps.setInt(2, item.getProductId());
                    ps.setInt(3, item.getQuantity());
                    if (ps.executeUpdate() == 0) {
                        // Not enough stock — abort everything
                        throw new SQLException("Insufficient stock for " + item.getName());
                    }
                }

                // Keep WarehouseStock in sync with Product.CurrentStock
                try (PreparedStatement ps = conn.prepareStatement(updateWarehouseStock)) {
                    ps.setInt(1, item.getQuantity());
                    ps.setInt(2, DEFAULT_WAREHOUSE_ID);
                    ps.setInt(3, item.getProductId());
                    ps.setInt(4, item.getQuantity());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Insufficient warehouse stock for " + item.getName());
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertMovement)) {
                    ps.setInt(1, item.getProductId());
                    ps.setInt(2, SYSTEM_EMPLOYEE_ID);
                    ps.setInt(3, orderId);
                    ps.setInt(4, DEFAULT_WAREHOUSE_ID);
                    ps.setInt(5, -item.getQuantity()); // negative = stock decrease
                    ps.executeUpdate();
                }

                total += item.getSubtotal();
            }

            // 3) Create the payment
            try (PreparedStatement ps = conn.prepareStatement(insertPayment)) {
                ps.setInt(1, orderId);
                ps.setDouble(2, total);
                ps.setString(3, paymentMethod);
                ps.executeUpdate();
            }

            conn.commit(); // all steps succeeded
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback(); // undo everything
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    // ─── REVIEWS ──────────────────────────────────────────────

    // Enforces the "one review per customer per product" business rule
    public boolean reviewExists(int customerId, int productId) {
        String sql = "SELECT COUNT(*) FROM Review WHERE Customer_ID = ? AND Product_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                ps.setInt(2, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addReview(int customerId, int productId, int rating, String comment) {
        if (reviewExists(customerId, productId)) return false;

        String sql = "INSERT INTO Review (Customer_ID, Product_ID, Rating, Comment) " +
                "VALUES (?, ?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                ps.setInt(2, productId);
                ps.setInt(3, rating);
                ps.setString(4, comment);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}





































































