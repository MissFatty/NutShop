package com.example.comp333project.dashboard;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class DashboardDAO {

    // ─── STATS ────────────────────────────────────────────────
    public static class Stats {
        public final int customers;
        public final int orders;
        public final int products;
        public final double totalRevenue;
        public final int suppliers;

        public Stats(int customers, int orders, int products, double totalRevenue, int suppliers) {
            this.customers = customers;
            this.orders = orders;
            this.products = products;
            this.totalRevenue = totalRevenue;
            this.suppliers = suppliers;
        }
    }

    public static Stats loadStats() {
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM Customer)                          AS customers,
                (SELECT COUNT(*) FROM `Order`)                           AS orders,
                (SELECT COUNT(*) FROM Product WHERE Disabled_Product = 0) AS products,
                (SELECT COALESCE(SUM(PaymentAmount), 0) FROM Payment)   AS totalRevenue,
                (SELECT COUNT(*) FROM Supplier WHERE Disabled_Supplier = 0) AS suppliers
            """;

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new Stats(
                        rs.getInt("customers"),
                        rs.getInt("orders"),
                        rs.getInt("products"),
                        rs.getDouble("totalRevenue"),
                        rs.getInt("suppliers")
                );
            }
            return new Stats(0, 0, 0, 0.0, 0);
        } catch (SQLException e) {
            e.printStackTrace();
            return new Stats(0, 0, 0, 0.0, 0);
        }
    }

    // ─── RECENT ORDERS ────────────────────────────────────────
    public static class RecentOrder {
        public final int orderId;
        public final int customerId;
        public final LocalDate orderDate;
        public final String orderStatus;
        public final double paymentAmount;
        public final String paymentMethod;

        public RecentOrder(int orderId, int customerId, LocalDate orderDate,
                           String orderStatus, double paymentAmount, String paymentMethod) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.orderDate = orderDate;
            this.orderStatus = orderStatus;
            this.paymentAmount = paymentAmount;
            this.paymentMethod = paymentMethod;
        }

        public int getOrderId() { return orderId; }
        public int getCustomerId() { return customerId; }
        public LocalDate getOrderDate() { return orderDate; }
        public String getOrderStatus() { return orderStatus; }
        public double getPaymentAmount() { return paymentAmount; }
        public String getPaymentMethod() { return paymentMethod; }
    }

    public static List<RecentOrder> loadRecentOrders(int limit) {
        String sql = """
            SELECT o.Order_ID, o.Customer_ID, o.OrderDate, o.OrderStatus,
                   COALESCE(p.PaymentAmount, 0) AS PaymentAmount,
                   COALESCE(p.PaymentMethod, 'N/A') AS PaymentMethod
            FROM `Order` o
            LEFT JOIN Payment p ON p.Order_ID = o.Order_ID
            ORDER BY o.OrderDate DESC, o.Order_ID DESC
            LIMIT ?
            """;

        List<RecentOrder> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RecentOrder(
                            rs.getInt("Order_ID"),
                            rs.getInt("Customer_ID"),
                            rs.getDate("OrderDate").toLocalDate(),
                            rs.getString("OrderStatus"),
                            rs.getDouble("PaymentAmount"),
                            rs.getString("PaymentMethod")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── MONTHLY REVENUE ──────────────────────────────────────
    public static class MonthlyRevenue {
        public final String month;
        public final double revenue;

        public MonthlyRevenue(String month, double revenue) {
            this.month = month;
            this.revenue = revenue;
        }
    }

    public static List<MonthlyRevenue> loadMonthlyRevenue() {
        String sql = """
            SELECT DATE_FORMAT(TransactionDate, '%Y-%m') AS month,
                   SUM(PaymentAmount) AS revenue
            FROM Payment
            GROUP BY month
            ORDER BY month
            """;

        List<MonthlyRevenue> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new MonthlyRevenue(
                        rs.getString("month"),
                        rs.getDouble("revenue")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── REVENUE BY PAYMENT METHOD ────────────────────────────
    public static class RevenueByMethod {
        public final String method;
        public final double revenue;

        public RevenueByMethod(String method, double revenue) {
            this.method = method;
            this.revenue = revenue;
        }
    }

    public static List<RevenueByMethod> loadRevenueByMethod() {
        String sql = """
            SELECT PaymentMethod, SUM(PaymentAmount) AS revenue
            FROM Payment
            GROUP BY PaymentMethod
            ORDER BY revenue DESC
            """;

        List<RevenueByMethod> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new RevenueByMethod(
                        rs.getString("PaymentMethod"),
                        rs.getDouble("revenue")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── CUSTOMER GROWTH ──────────────────────────────────────
    public static class CustomerGrowth {
        public final String month;
        public final int count;

        public CustomerGrowth(String month, int count) {
            this.month = month;
            this.count = count;
        }
    }

    public static List<CustomerGrowth> loadCustomerGrowth() {
        String sql = """
            SELECT DATE_FORMAT(Customer_RegistrationDate, '%Y-%m') AS month,
                   COUNT(*) AS count
            FROM Customer
            GROUP BY month
            ORDER BY month
            """;

        List<CustomerGrowth> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new CustomerGrowth(
                        rs.getString("month"),
                        rs.getInt("count")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── ORDER STATUS DISTRIBUTION ────────────────────────────
    public static Map<String, Integer> loadOrderStatusStats() {
        String sql = """
            SELECT OrderStatus, COUNT(*) AS count
            FROM `Order`
            GROUP BY OrderStatus
            """;

        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getString("OrderStatus"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── REVENUE BY CATEGORY ──────────────────────────────────
    public static class CategoryRevenue {
        public final String category;
        public final double revenue;

        public CategoryRevenue(String category, double revenue) {
            this.category = category;
            this.revenue = revenue;
        }
    }

    public static List<CategoryRevenue> loadRevenueByCategory() {
        String sql = """
            SELECT c.Category_Name,
                   SUM(oi.Quantity * oi.PricePerItem) AS revenue
            FROM OrderItems oi
            JOIN Product p ON p.Product_ID = oi.Product_ID
            JOIN Category c ON c.Category_ID = p.Category_ID
            GROUP BY c.Category_Name
            ORDER BY revenue DESC
            """;

        List<CategoryRevenue> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new CategoryRevenue(
                        rs.getString("Category_Name"),
                        rs.getDouble("revenue")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}