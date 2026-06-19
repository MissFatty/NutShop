package com.example.comp333project.warehouse;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseDAO {

    // ─── WAREHOUSE CRUD ───────────────────────────────────────

    public List<Warehouse> getAllWarehouses() {
        List<Warehouse> warehouses = new ArrayList<>();
        String sql = "SELECT * FROM Warehouse ORDER BY Warehouse_ID";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    warehouses.add(mapResultSetToWarehouse(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return warehouses;
    }

    public Warehouse getWarehouseById(int id) {
        String sql = "SELECT * FROM Warehouse WHERE Warehouse_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapResultSetToWarehouse(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addWarehouse(Warehouse warehouse) {
        String sql = "INSERT INTO Warehouse (Location, Capacity, Disabled_Warehouse) VALUES (?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, warehouse.getLocation());
                ps.setInt(2, warehouse.getCapacity());
                ps.setBoolean(3, warehouse.isDisabled());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) warehouse.setId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateWarehouse(Warehouse warehouse) {
        String sql = "UPDATE Warehouse SET Location = ?, Capacity = ?, Disabled_Warehouse = ? WHERE Warehouse_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, warehouse.getLocation());
                ps.setInt(2, warehouse.getCapacity());
                ps.setBoolean(3, warehouse.isDisabled());
                ps.setInt(4, warehouse.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteWarehouse(int id) {
        String sql = "DELETE FROM Warehouse WHERE Warehouse_ID = ?";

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

    // ─── WAREHOUSE STOCK CRUD ─────────────────────────────────

    public List<WarehouseStock> getStockByWarehouseId(int warehouseId) {
        List<WarehouseStock> stockList = new ArrayList<>();
        String sql = "SELECT * FROM WarehouseStock WHERE Warehouse_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, warehouseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        stockList.add(mapResultSetToStock(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stockList;
    }

    public boolean addStock(WarehouseStock stock) {
        String sql = "INSERT INTO WarehouseStock (Warehouse_ID, Product_ID, Quantity) VALUES (?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, stock.getWarehouseId());
                ps.setInt(2, stock.getProductId());
                ps.setInt(3, stock.getQuantity());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateStock(WarehouseStock stock) {
        String sql = "UPDATE WarehouseStock SET Quantity = ? WHERE Warehouse_ID = ? AND Product_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, stock.getQuantity());
                ps.setInt(2, stock.getWarehouseId());
                ps.setInt(3, stock.getProductId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteStock(int warehouseId, int productId) {
        String sql = "DELETE FROM WarehouseStock WHERE Warehouse_ID = ? AND Product_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, warehouseId);
                ps.setInt(2, productId);

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ─── MAPPERS ──────────────────────────────────────────────

    private Warehouse mapResultSetToWarehouse(ResultSet rs) throws SQLException {
        return new Warehouse(
                rs.getInt("Warehouse_ID"),
                rs.getString("Location"),
                rs.getInt("Capacity"),
                rs.getBoolean("Disabled_Warehouse")
        );
    }

    private WarehouseStock mapResultSetToStock(ResultSet rs) throws SQLException {
        return new WarehouseStock(
                rs.getInt("Warehouse_ID"),
                rs.getInt("Product_ID"),
                rs.getInt("Quantity")
        );
    }
}
