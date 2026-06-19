package com.example.comp333project.inventorymovement;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryMovementDAO {

    public List<InventoryMovement> getAllMovements() {
        List<InventoryMovement> list = new ArrayList<>();
        String sql = "SELECT im.*, p.Product_Name, " +
                "CONCAT(e.Employee_FName, ' ', e.Employee_SName) AS Employee_Name, " +
                "w.Location AS Warehouse_Location " +
                "FROM InventoryMovement im " +
                "JOIN Product p   ON im.Product_ID   = p.Product_ID " +
                "JOIN Employee e  ON im.Employee_ID  = e.Employee_ID " +
                "JOIN Warehouse w ON im.Warehouse_ID = w.Warehouse_ID " +
                "ORDER BY im.Movement_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public InventoryMovement getMovementById(int id) {
        String sql = "SELECT im.*, p.Product_Name, " +
                "CONCAT(e.Employee_FName, ' ', e.Employee_SName) AS Employee_Name, " +
                "w.Location AS Warehouse_Location " +
                "FROM InventoryMovement im " +
                "JOIN Product p   ON im.Product_ID   = p.Product_ID " +
                "JOIN Employee e  ON im.Employee_ID  = e.Employee_ID " +
                "JOIN Warehouse w ON im.Warehouse_ID = w.Warehouse_ID " +
                "WHERE im.Movement_ID = ?";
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

    public boolean addMovement(InventoryMovement m) {
        String sql = "INSERT INTO InventoryMovement " +
                "(Product_ID, Employee_ID, Purchase_ID, Order_ID, Warehouse_ID, QuantityChanged, MovementType) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, m.getProductId());
                ps.setInt(2, m.getEmployeeId());

                if (m.getPurchaseId() != null) ps.setInt(3, m.getPurchaseId());
                else ps.setNull(3, Types.INTEGER);

                if (m.getOrderId() != null) ps.setInt(4, m.getOrderId());
                else ps.setNull(4, Types.INTEGER);

                ps.setInt(5, m.getWarehouseId());
                ps.setInt(6, m.getQuantityChanged());
                ps.setString(7, m.getMovementType());

                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) m.setMovementId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteMovement(int id) {
        String sql = "DELETE FROM InventoryMovement WHERE Movement_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private InventoryMovement map(ResultSet rs) throws SQLException {
        Date date = rs.getDate("Movement_Date");

        Integer purchaseId = rs.getObject("Purchase_ID") != null ? rs.getInt("Purchase_ID") : null;
        Integer orderId    = rs.getObject("Order_ID")    != null ? rs.getInt("Order_ID")    : null;

        return new InventoryMovement(
                rs.getInt("Movement_ID"),
                rs.getInt("Product_ID"),
                rs.getString("Product_Name"),
                rs.getInt("Employee_ID"),
                rs.getString("Employee_Name"),
                purchaseId,
                orderId,
                rs.getInt("Warehouse_ID"),
                rs.getString("Warehouse_Location"),
                rs.getInt("QuantityChanged"),
                rs.getString("MovementType"),
                date != null ? date.toLocalDate() : null
        );
    }
}
