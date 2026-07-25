package com.example.comp333project;

import com.example.comp333project.customer.Customer;
import com.example.comp333project.employee.Employee;

public class Session {

    private static volatile Employee loggedInEmployee;
    private static volatile Customer loggedInCustomer;

    private Session() {}

    // ─── EMPLOYEE SESSION ─────────────────────────────────────
    public static void setEmployee(Employee employee) {
        loggedInEmployee = employee;
        loggedInCustomer = null;
    }

    public static Employee getEmployee() { return loggedInEmployee; }

    public static String getRole() {
        return loggedInEmployee != null ? loggedInEmployee.getRole() : "";
    }

    public static String getFullName() {
        return loggedInEmployee != null ? loggedInEmployee.getFullName() : "";
    }

    public static boolean isLoggedIn() { return loggedInEmployee != null; }

    // ─── CUSTOMER SESSION ─────────────────────────────────────
    public static void setCustomer(Customer customer) {
        loggedInCustomer = customer;
        loggedInEmployee = null;
    }

    public static Customer getCustomer() { return loggedInCustomer; }

    public static String getCustomerFullName() {
        return loggedInCustomer != null
                ? loggedInCustomer.getFirstName() + " " + loggedInCustomer.getSecondName()
                : "";
    }

    public static boolean isCustomerLoggedIn() { return loggedInCustomer != null; }

    // ─── CLEAR ────────────────────────────────────────────────
    public static void clear() {
        loggedInEmployee = null;
        loggedInCustomer = null;
    }
}