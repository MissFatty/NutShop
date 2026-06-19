package com.example.comp333project.purchaseitems;

import com.example.comp333project.DataBaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseItemDAO {

    // All items belonging to one purchase (used in sub-table)
    public List<PurchaseItem> getItemsByPurchase(int purchaseId) {
        List<PurchaseItem> list = new ArrayList<>();
        String sql = "SELECT pi.*, p.Product_Name " +
                "FROM PurchaseItems pi " +
                "JOIN Product p ON pi.Product_ID = p.Product_ID " +
                "WHERE pi.Purchase_ID = ? " +
                "ORDER BY pi.PurchaseItem_ID";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, purchaseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(map(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // All items across all purchases (for main table view)
    public List<PurchaseItem> getAllItems() {
        List<PurchaseItem> list = new ArrayList<>();
        String sql = "SELECT pi.*, p.Product_Name " +
                "FROM PurchaseItems pi " +
                "JOIN Product p ON pi.Product_ID = p.Product_ID " +
                "ORDER BY pi.Purchase_ID, pi.PurchaseItem_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addItem(PurchaseItem item) {
        String sql = "INSERT INTO PurchaseItems (Purchase_ID, Product_ID, Quantity, CostPerItem) " +
                "VALUES (?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, item.getPurchaseId());
                ps.setInt(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setBigDecimal(4, item.getCostPerItem());

                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) item.setPurchaseItemId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateItem(PurchaseItem item) {
        String sql = "UPDATE PurchaseItems SET Quantity = ?, CostPerItem = ? WHERE PurchaseItem_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, item.getQuantity());
                ps.setBigDecimal(2, item.getCostPerItem());
                ps.setInt(3, item.getPurchaseItemId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteItem(int purchaseItemId) {
        String sql = "DELETE FROM PurchaseItems WHERE PurchaseItem_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, purchaseItemId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Total cost of an entire purchase — sum of (Quantity * CostPerItem)
    public BigDecimal getTotalCostForPurchase(int purchaseId) {
        String sql = "SELECT SUM(Quantity * CostPerItem) AS Total " +
                "FROM PurchaseItems WHERE Purchase_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, purchaseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal total = rs.getBigDecimal("Total");
                        return total != null ? total : BigDecimal.ZERO;
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return BigDecimal.ZERO;
    }

    private PurchaseItem map(ResultSet rs) throws SQLException {
        return new PurchaseItem(
                rs.getInt("PurchaseItem_ID"),
                rs.getInt("Purchase_ID"),
                rs.getInt("Product_ID"),
                rs.getString("Product_Name"),
                rs.getInt("Quantity"),
                rs.getBigDecimal("CostPerItem")
        );
    }
}
