package com.example.comp333project.supplier;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierPhoneDAO {

    public List<SupplierPhone> getPhonesBySupplier(int supplierId) {
        List<SupplierPhone> list = new ArrayList<>();
        String sql = "SELECT * FROM SupplierPhone WHERE Supplier_ID = ? ORDER BY Phone_ID";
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

    public boolean addPhone(SupplierPhone phone) {
        String sql = "INSERT INTO SupplierPhone (Supplier_ID, Phone_Number) VALUES (?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, phone.getSupplierId());
                ps.setString(2, phone.getPhoneNumber());
                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) phone.setPhoneId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deletePhone(int phoneId) {
        String sql = "DELETE FROM SupplierPhone WHERE Phone_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, phoneId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteAllPhonesForSupplier(int supplierId) {
        String sql = "DELETE FROM SupplierPhone WHERE Supplier_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, supplierId);
                return ps.executeUpdate() >= 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private SupplierPhone map(ResultSet rs) throws SQLException {
        return new SupplierPhone(
                rs.getInt("Phone_ID"),
                rs.getInt("Supplier_ID"),
                rs.getString("Phone_Number")
        );
    }
}