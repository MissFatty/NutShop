package com.example.comp333project.order;

import java.time.LocalDate;

public class Order {
    private int id;
    private int customerId;
    private int employeeId;
    private LocalDate orderDate;
    private String orderStatus;
    private boolean disabled;

    public Order() {}

    public Order(int customerId, int employeeId, String orderStatus) {
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.orderStatus = orderStatus;
    }

    public Order(int id, int customerId, int employeeId, LocalDate orderDate, String orderStatus, boolean disabled) {
        this.id = id;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.disabled = disabled;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }

    @Override
    public String toString() {
        return "Order #" + id + " | Customer: " + customerId + " | " + orderStatus;
    }
}
