package com.example.comp333project;

import javafx.application.Application;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Launcher {
    public static void main(String[] args) {
//        try {
//            Connection conn = DataBaseConnection.getConnection();
//            if (conn != null && !conn.isClosed()) {
//                System.out.println("Connection successful");
//            }
//        } catch (SQLException e) {
//            System.out.println("Connection failed:");
//            e.printStackTrace();
//        }
//        CustomerDAO dao = new CustomerDAO();
//        List<Customer> all = dao.getAllCustomers();
//        System.out.println("customers: " + all.size());
//        all.forEach(System.out::println);
        Application.launch(HelloApplication.class, args);


    }
}
