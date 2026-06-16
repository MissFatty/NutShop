package com.example.comp333project.product;

import com.example.comp333project.DataBaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // JOIN with Category to get category name for display
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.Category_Name " +
                "FROM Product p " +
                "JOIN Category c ON p.Category_ID = c.Category_ID " +
                "ORDER BY p.Product_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getActiveProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.Category_Name " +
                "FROM Product p " +
                "JOIN Category c ON p.Category_ID = c.Category_ID " +
                "WHERE p.Disabled_Product = FALSE " +
                "ORDER BY p.Product_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Product getProductById(int id) {
        String sql = "SELECT p.*, c.Category_Name " +
                "FROM Product p " +
                "JOIN Category c ON p.Category_ID = c.Category_ID " +
                "WHERE p.Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return map(rs);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addProduct(Product p) {
        String sql = "INSERT INTO Product (Category_ID, Product_Name, Price, Description, CurrentStock, Disabled_Product) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getCategoryId());
                ps.setString(2, p.getProductName());
                ps.setBigDecimal(3, p.getPrice());
                ps.setString(4, p.getDescription());
                ps.setInt(5, p.getCurrentStock());
                ps.setBoolean(6, p.isDisabled());

                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) p.setProductId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateProduct(Product p) {
        String sql = "UPDATE Product SET Category_ID = ?, Product_Name = ?, Price = ?, " +
                "Description = ?, CurrentStock = ?, Disabled_Product = ? " +
                "WHERE Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getCategoryId());
                ps.setString(2, p.getProductName());
                ps.setBigDecimal(3, p.getPrice());
                ps.setString(4, p.getDescription());
                ps.setInt(5, p.getCurrentStock());
                ps.setBoolean(6, p.isDisabled());
                ps.setInt(7, p.getProductId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM Product WHERE Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean disableProduct(int id) {
        String sql = "UPDATE Product SET Disabled_Product = TRUE WHERE Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("Product_ID"),
                rs.getInt("Category_ID"),
                rs.getString("Category_Name"),
                rs.getString("Product_Name"),
                rs.getBigDecimal("Price"),
                rs.getString("Description"),
                rs.getInt("CurrentStock"),
                rs.getBoolean("Disabled_Product")
        );
    }
}
