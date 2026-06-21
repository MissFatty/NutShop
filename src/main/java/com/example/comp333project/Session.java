package com.example.comp333project;

import com.example.comp333project.employee.Employee;

public class Session {

    private static volatile Employee loggedInEmployee;

    private Session() {}

    public static void setEmployee(Employee employee) {
        loggedInEmployee = employee;
    }

    public static Employee getEmployee() {
        return loggedInEmployee;
    }

    public static String getRole() {
        return loggedInEmployee != null ? loggedInEmployee.getRole() : "";
    }

    public static String getFullName() {
        return loggedInEmployee != null ? loggedInEmployee.getFullName() : "";
    }

    public static boolean isLoggedIn() {
        return loggedInEmployee != null;
    }

    public static void clear() {
        loggedInEmployee = null;
    }
}