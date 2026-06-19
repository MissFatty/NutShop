package com.example.comp333project.review;

import com.example.comp333project.DataBaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    //noinspection SqlResolve
    public List<Review> getAllReviews() {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, " +
                "CONCAT(c.Customer_FName, ' ', c.Customer_SName) AS Customer_Name, " +
                "p.Product_Name " +
                "FROM Review r " +
                "JOIN Customer c ON r.Customer_ID = c.Customer_ID " +
                "JOIN Product  p ON r.Product_ID  = p.Product_ID " +
                "ORDER BY r.Review_ID";
        try {
            Connection conn = DataBaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Review getReviewById(int id) {
        String sql = "SELECT r.*, " +
                "CONCAT(c.Customer_FName, ' ', c.Customer_SName) AS Customer_Name, " +
                "p.Product_Name " +
                "FROM Review r " +
                "JOIN Customer c ON r.Customer_ID = c.Customer_ID " +
                "JOIN Product  p ON r.Product_ID  = p.Product_ID " +
                "WHERE r.Review_ID = ?";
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

    public boolean addReview(Review r) {
        String sql = "INSERT INTO Review (Customer_ID, Product_ID, Rating, Comment) " +
                "VALUES (?, ?, ?, ?)";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, r.getCustomerId());
                ps.setInt(2, r.getProductId());
                ps.setInt(3, r.getRating());
                ps.setString(4, r.getComment());

                if (ps.executeUpdate() > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) r.setReviewId(keys.getInt(1));
                    }
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateReview(Review r) {
        String sql = "UPDATE Review SET Customer_ID = ?, Product_ID = ?, " +
                "Rating = ?, Comment = ? WHERE Review_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, r.getCustomerId());
                ps.setInt(2, r.getProductId());
                ps.setInt(3, r.getRating());
                ps.setString(4, r.getComment());
                ps.setInt(5, r.getReviewId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteReview(int id) {
        String sql = "DELETE FROM Review WHERE Review_ID = ?";
        try {
            Connection con = DataBaseConnection.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Review map(ResultSet rs) throws SQLException {
        Date date = rs.getDate("ReviewDate");
        return new Review(
                rs.getInt("Review_ID"),
                rs.getInt("Customer_ID"),
                rs.getString("Customer_Name"),
                rs.getInt("Product_ID"),
                rs.getString("Product_Name"),
                rs.getInt("Rating"),
                rs.getString("Comment"),
                date != null ? date.toLocalDate() : null
        );
    }
}
