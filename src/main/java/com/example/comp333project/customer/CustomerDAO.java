package com.example.comp333project.customer;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM Customer ORDER BY Customer_ID";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return customers;
    }

    public Customer getCustomerById(int id) {
        String sql = "SELECT * FROM Customer WHERE Customer_ID = ?";

        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToCustomer(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO Customer (Customer_FName, Customer_SName, Customer_Password, Customer_PhoneNumber, Customer_Email) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, customer.getFirstName());
                ps.setString(2, customer.getSecondName());
                ps.setString(3, customer.getPassword());
                ps.setString(4, customer.getPhoneNumber());
                ps.setString(5, customer.getEmail());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            customer.setId(keys.getInt(1));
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

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE Customer SET Customer_FName = ?, Customer_SName = ?, Customer_Password = ?, Customer_PhoneNumber = ?, Customer_Email = ? " +
                "WHERE Customer_ID = ?";

        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, customer.getFirstName());
                ps.setString(2, customer.getSecondName());
                ps.setString(3, customer.getPassword());
                ps.setString(4, customer.getPhoneNumber());
                ps.setString(5, customer.getEmail());
                ps.setInt(6, customer.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteCustomer(int id) {
        String sql = "DELETE FROM Customer WHERE Customer_ID = ?";

        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }


    public Customer authenticate(String email, String password) {
        String sql = "SELECT * FROM Customer WHERE Customer_Email = ? AND Customer_Password = ?";

        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapResultSetToCustomer(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("Customer_ID"),
                rs.getString("Customer_FName"),
                rs.getString("Customer_SName"),
                rs.getString("Customer_Password"),
                rs.getString("Customer_PhoneNumber"),
                rs.getString("Customer_Email"),
                rs.getDate("Customer_RegistrationDate").toLocalDate()
        );
    }
}