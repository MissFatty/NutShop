package com.example.comp333project.employee;

import java.time.LocalDate;

public class Employee {
    private int id;
    private String firstName;
    private String secondName;
    private String password;
    private String role;
    private double salary;
    private LocalDate hireDate;
    private String phone;

    public Employee() {}

    public Employee(String firstName, String secondName, String password,
                    String role, double salary, LocalDate hireDate, String phone) {
        this.firstName = firstName;
        this.secondName = secondName;
        this.password = password;
        this.role = role;
        this.salary = salary;
        this.hireDate = hireDate;
        this.phone = phone;
    }

    public Employee(int id, String firstName, String secondName, String password,
                    String role, double salary, LocalDate hireDate, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.secondName = secondName;
        this.password = password;
        this.role = role;
        this.salary = salary;
        this.hireDate = hireDate;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getSecondName() { return secondName; }
    public void setSecondName(String secondName) { this.secondName = secondName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullName() { return firstName + " " + secondName; }

    @Override
    public String toString() { return firstName + " " + secondName + " (" + role + ")"; }
}