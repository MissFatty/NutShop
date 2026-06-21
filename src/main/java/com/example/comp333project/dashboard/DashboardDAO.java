package com.example.comp333project.dashboard;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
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
                (SELECT COUNT(*) FROM Customer)                             AS customers,
                (SELECT COUNT(*) FROM `Order`)                              AS orders,
                (SELECT COUNT(*) FROM Product WHERE Disabled_Product = 0)  AS products,
                (SELECT SUM(PaymentAmount) FROM Payment)                    AS totalRevenue,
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
                JOIN Product p  ON p.Product_ID  = oi.Product_ID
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

    // ─── WAREHOUSE STOCK LEVELS ───────────────────────────────
    // NEW: replaces Revenue by Payment Method
    public static class WarehouseStock {
        public final String warehouse;
        public final int totalStock;

        public WarehouseStock(String warehouse, int totalStock) {
            this.warehouse = warehouse;
            this.totalStock = totalStock;
        }
    }

    public static List<WarehouseStock> loadWarehouseStockLevels() {
        String sql = """
                SELECT w.Location AS warehouse,
                       SUM(ws.Quantity) AS totalStock
                FROM WarehouseStock ws
                JOIN Warehouse w ON w.Warehouse_ID = ws.Warehouse_ID
                WHERE w.Disabled_Warehouse = FALSE
                GROUP BY w.Warehouse_ID, w.Location
                ORDER BY totalStock DESC
                """;

        List<WarehouseStock> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new WarehouseStock(
                        rs.getString("warehouse"),
                        rs.getInt("totalStock")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ─── EMPLOYEE PERFORMANCE ─────────────────────────────────
    // NEW: total sales value per employee
    public static class EmployeePerformance {
        public final String employeeName;
        public final double totalSales;

        public EmployeePerformance(String employeeName, double totalSales) {
            this.employeeName = employeeName;
            this.totalSales = totalSales;
        }
    }

    public static List<EmployeePerformance> loadEmployeePerformance() {
        String sql = """
                SELECT CONCAT(e.Employee_FName, ' ', e.Employee_SName) AS employeeName,
                       SUM(p.PaymentAmount) AS totalSales
                FROM Employee e
                JOIN `Order` o  ON o.Employee_ID = e.Employee_ID
                JOIN Payment p  ON p.Order_ID    = o.Order_ID
                GROUP BY e.Employee_ID, e.Employee_FName, e.Employee_SName
                ORDER BY totalSales DESC
                """;

        List<EmployeePerformance> result = new ArrayList<>();
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new EmployeePerformance(
                        rs.getString("employeeName"),
                        rs.getDouble("totalSales")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}