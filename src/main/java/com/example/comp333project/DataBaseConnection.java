package com.example.comp333project;

import javafx.scene.control.Alert;

import java.sql.*;

public class DataBaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/Nut_Shop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "root1234";
    private DataBaseConnection() { }

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
        con.setAutoCommit(true);
        return con;
    }

    public static void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setTitle(title);
        a.setHeaderText(title);
        a.showAndWait();
    }

}

