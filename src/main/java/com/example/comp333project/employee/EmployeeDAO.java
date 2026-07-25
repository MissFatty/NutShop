package com.example.comp333project.employee;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM Employee ORDER BY Employee_ID";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    employees.add(mapResultSetToEmployee(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employees;
    }

    public Employee getEmployeeById(int id) {
        String sql = "SELECT * FROM Employee WHERE Employee_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapResultSetToEmployee(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addEmployee(Employee employee) {
        String sql = "INSERT INTO Employee " +
                "(Employee_FName, Employee_SName, Employee_Password, " +
                "Employee_Role, Employee_Salary, Employee_HireDate, Employee_Phone) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, employee.getFirstName());
                ps.setString(2, employee.getSecondName());
                ps.setString(3, com.example.comp333project.PasswordUtil.hash(employee.getPassword()));
                ps.setString(4, employee.getRole());
                ps.setDouble(5, employee.getSalary());
                ps.setDate(6, Date.valueOf(employee.getHireDate()));
                ps.setString(7, employee.getPhone());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) employee.setId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateEmployee(Employee employee) {
        String sql = "UPDATE Employee SET Employee_FName = ?, Employee_SName = ?, " +
                "Employee_Password = ?, Employee_Role = ?, Employee_Salary = ?, " +
                "Employee_HireDate = ?, Employee_Phone = ? WHERE Employee_ID = ?";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, employee.getFirstName());
                ps.setString(2, employee.getSecondName());
                ps.setString(3, com.example.comp333project.PasswordUtil.hash(employee.getPassword()));
                ps.setString(4, employee.getRole());
                ps.setDouble(5, employee.getSalary());
                ps.setDate(6, Date.valueOf(employee.getHireDate()));
                ps.setString(7, employee.getPhone());
                ps.setInt(8, employee.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM Employee WHERE Employee_ID = ?";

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

    public Employee authenticate(String firstName, String password) {
        String sql = "SELECT * FROM Employee WHERE Employee_FName = ? " +
                "AND Employee_Password = ? AND Employee_Role = 'Admin'";

        try {
            Connection conn = DataBaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, firstName);
                ps.setString(2, com.example.comp333project.PasswordUtil.hash(password));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapResultSetToEmployee(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("Employee_ID"),
                rs.getString("Employee_FName"),
                rs.getString("Employee_SName"),
                rs.getString("Employee_Password"),
                rs.getString("Employee_Role"),
                rs.getDouble("Employee_Salary"),
                rs.getDate("Employee_HireDate").toLocalDate(),
                rs.getString("Employee_Phone")
        );
    }
}