package com.example.comp333project.order;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // ─── ORDER CRUD ───────────────────────────────────────────

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM `Order` ORDER BY Order_ID";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public Order getOrderById(int id) {
        String sql = "SELECT * FROM `Order` WHERE Order_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToOrder(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addOrder(Order order) {
        String sql = "INSERT INTO `Order` (Customer_ID, Employee_ID, OrderStatus) VALUES (?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getCustomerId());
                ps.setInt(2, order.getEmployeeId());
                ps.setString(3, order.getOrderStatus());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            order.setId(keys.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateOrder(Order order) {
        String sql = "UPDATE `Order` SET Customer_ID = ?, Employee_ID = ?, OrderStatus = ? WHERE Order_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, order.getCustomerId());
                ps.setInt(2, order.getEmployeeId());
                ps.setString(3, order.getOrderStatus());
                ps.setInt(4, order.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteOrder(int id) {
        String sql = "DELETE FROM `Order` WHERE Order_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ─── ORDER ITEMS CRUD ─────────────────────────────────────

    public List<OrderItem> getItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM OrderItems WHERE Order_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapResultSetToOrderItem(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public boolean addOrderItem(OrderItem item) {
        String sql = "INSERT INTO OrderItems (Order_ID, Product_ID, Quantity, PricePerItem) VALUES (?, ?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, item.getOrderId());
                ps.setInt(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setDouble(4, item.getPricePerItem());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            item.setOrderItemId(keys.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteOrderItem(int orderItemId) {
        String sql = "DELETE FROM OrderItems WHERE OrderItem_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderItemId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ─── MAPPERS ──────────────────────────────────────────────

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("Order_ID"),
                rs.getInt("Customer_ID"),
                rs.getInt("Employee_ID"),
                rs.getDate("OrderDate").toLocalDate(),
                rs.getString("OrderStatus"),
                rs.getBoolean("Disabled_Order")
        );
    }

    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        return new OrderItem(
                rs.getInt("OrderItem_ID"),
                rs.getInt("Order_ID"),
                rs.getInt("Product_ID"),
                rs.getInt("Quantity"),
                rs.getDouble("PricePerItem")
        );
    }
}
