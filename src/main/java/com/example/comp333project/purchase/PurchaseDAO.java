package com.example.comp333project.purchase;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    public List<Purchase> getAllPurchases() {
        List<Purchase> list = new ArrayList<>();
        String sql = "SELECT p.*, s.Supplier_Name, " +
                "CONCAT(e.Employee_FName, ' ', e.Employee_SName) AS Employee_Name " +
                "FROM Purchase p " +
                "JOIN Supplier s ON p.Supplier_ID = s.Supplier_ID " +
                "JOIN Employee e ON p.Employee_ID = e.Employee_ID " +
                "ORDER BY p.Purchase_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Purchase getPurchaseById(int id) {
        String sql = "SELECT p.*, s.Supplier_Name, " +
                "CONCAT(e.Employee_FName, ' ', e.Employee_SName) AS Employee_Name " +
                "FROM Purchase p " +
                "JOIN Supplier s ON p.Supplier_ID = s.Supplier_ID " +
                "JOIN Employee e ON p.Employee_ID = e.Employee_ID " +
                "WHERE p.Purchase_ID = ?";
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

    public boolean addPurchase(Purchase p) {
        String sql = "INSERT INTO Purchase (Supplier_ID, Employee_ID) VALUES (?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getSupplierId());
                ps.setInt(2, p.getEmployeeId());

                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) p.setPurchaseId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updatePurchase(Purchase p) {
        String sql = "UPDATE Purchase SET Supplier_ID = ?, Employee_ID = ?, Disabled_Purchase = ? " +
                "WHERE Purchase_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getSupplierId());
                ps.setInt(2, p.getEmployeeId());
                ps.setBoolean(3, p.isDisabled());
                ps.setInt(4, p.getPurchaseId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deletePurchase(int id) {
        String sql = "DELETE FROM Purchase WHERE Purchase_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean disablePurchase(int id) {
        String sql = "UPDATE Purchase SET Disabled_Purchase = TRUE WHERE Purchase_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Purchase map(ResultSet rs) throws SQLException {
        Date date = rs.getDate("PurchaseDate");
        return new Purchase(
                rs.getInt("Purchase_ID"),
                rs.getInt("Supplier_ID"),
                rs.getString("Supplier_Name"),
                rs.getInt("Employee_ID"),
                rs.getString("Employee_Name"),
                date != null ? date.toLocalDate() : null,
                rs.getBoolean("Disabled_Purchase")
        );
    }
}
