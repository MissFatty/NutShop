package com.example.comp333project.supplierproduct;

import com.example.comp333project.DataBaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierProductDAO {

    // All supplier-product links with names (for main table view)
    public List<SupplierProduct> getAllSupplierProducts() {
        List<SupplierProduct> list = new ArrayList<>();
        String sql = "SELECT sp.*, s.Supplier_Name, p.Product_Name " +
                "FROM SupplierProduct sp " +
                "JOIN Supplier s ON sp.Supplier_ID = s.Supplier_ID " +
                "JOIN Product  p ON sp.Product_ID  = p.Product_ID " +
                "ORDER BY s.Supplier_ID, p.Product_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Products for a specific supplier (used in sub-table)
    public List<SupplierProduct> getProductsBySupplier(int supplierId) {
        List<SupplierProduct> list = new ArrayList<>();
        String sql = "SELECT sp.*, s.Supplier_Name, p.Product_Name " +
                "FROM SupplierProduct sp " +
                "JOIN Supplier s ON sp.Supplier_ID = s.Supplier_ID " +
                "JOIN Product  p ON sp.Product_ID  = p.Product_ID " +
                "WHERE sp.Supplier_ID = ? " +
                "ORDER BY p.Product_ID";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(map(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Suppliers for a specific product
    public List<SupplierProduct> getSuppliersByProduct(int productId) {
        List<SupplierProduct> list = new ArrayList<>();
        String sql = "SELECT sp.*, s.Supplier_Name, p.Product_Name " +
                "FROM SupplierProduct sp " +
                "JOIN Supplier s ON sp.Supplier_ID = s.Supplier_ID " +
                "JOIN Product  p ON sp.Product_ID  = p.Product_ID " +
                "WHERE sp.Product_ID = ? " +
                "ORDER BY s.Supplier_ID";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(map(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addSupplierProduct(SupplierProduct sp) {
        String sql = "INSERT INTO SupplierProduct (Supplier_ID, Product_ID, Supply_Price) VALUES (?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, sp.getSupplierId());
                ps.setInt(2, sp.getProductId());
                ps.setBigDecimal(3, sp.getSupplyPrice());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateSupplyPrice(int supplierId, int productId, BigDecimal newPrice) {
        String sql = "UPDATE SupplierProduct SET Supply_Price = ? " +
                "WHERE Supplier_ID = ? AND Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBigDecimal(1, newPrice);
                ps.setInt(2, supplierId);
                ps.setInt(3, productId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteSupplierProduct(int supplierId, int productId) {
        String sql = "DELETE FROM SupplierProduct WHERE Supplier_ID = ? AND Product_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, supplierId);
                ps.setInt(2, productId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private SupplierProduct map(ResultSet rs) throws SQLException {
        return new SupplierProduct(
                rs.getInt("Supplier_ID"),
                rs.getString("Supplier_Name"),
                rs.getInt("Product_ID"),
                rs.getString("Product_Name"),
                rs.getBigDecimal("Supply_Price")
        );
    }
}
