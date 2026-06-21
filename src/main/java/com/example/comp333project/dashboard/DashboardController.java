package com.example.comp333project.dashboard;

import com.example.comp333project.Session;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;

import java.util.List;

public class DashboardController {

    // ─── KPI LABELS ───────────────────────────────────────────
    @FXML private Label customersLabel;
    @FXML private Label ordersLabel;
    @FXML private Label revenueLabel;
    @FXML private Label productsLabel;
    @FXML private Label suppliersLabel;
    @FXML private Label statusLabel;
    @FXML private Label welcomeLabel;

    // ─── CHARTS ───────────────────────────────────────────────
    @FXML private AreaChart<String, Number>  revenueMonthlyChart;
    @FXML private LineChart<String, Number>  customerGrowthChart;
    @FXML private BarChart<String, Number>   revenueByCategoryChart;
    @FXML private BarChart<String, Number>   warehouseStockChart;
    @FXML private BarChart<String, Number>   employeePerformanceChart;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome back, " + Session.getFullName() + " (" + Session.getRole() + ")");
        loadAll();
    }

    @FXML
    private void onRefresh() {
        loadAll();
    }

    private void loadAll() {
        setStatus("Loading…");

        Task<Void> task = new Task<>() {
            DashboardDAO.Stats                    stats;
            List<DashboardDAO.MonthlyRevenue>     monthlyRevenue;
            List<DashboardDAO.CustomerGrowth>     customerGrowth;
            List<DashboardDAO.CategoryRevenue>    categoryRevenue;
            List<DashboardDAO.WarehouseStock>     warehouseStock;
            List<DashboardDAO.EmployeePerformance> employeePerformance;

            @Override
            protected Void call() {
                stats               = DashboardDAO.loadStats();
                monthlyRevenue      = DashboardDAO.loadMonthlyRevenue();
                customerGrowth      = DashboardDAO.loadCustomerGrowth();
                categoryRevenue     = DashboardDAO.loadRevenueByCategory();
                warehouseStock      = DashboardDAO.loadWarehouseStockLevels();
                employeePerformance = DashboardDAO.loadEmployeePerformance();
                return null;
            }

            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    updateKPIs(stats);
                    updateMonthlyRevenueChart(monthlyRevenue);
                    updateCustomerGrowthChart(customerGrowth);
                    updateRevenueByCategoryChart(categoryRevenue);
                    updateWarehouseStockChart(warehouseStock);
                    updateEmployeePerformanceChart(employeePerformance);
                    setStatus("✅ Up to date");
                });
            }

            @Override
            protected void failed() {
                Platform.runLater(() -> setStatus("❌ Failed to load dashboard"));
                getException().printStackTrace();
            }
        };

        Thread th = new Thread(task);
        th.setDaemon(true);
        th.start();
    }

    private void updateKPIs(DashboardDAO.Stats s) {
        customersLabel.setText(String.valueOf(s.customers));
        ordersLabel.setText(String.valueOf(s.orders));
        revenueLabel.setText(String.format("₪%.2f", s.totalRevenue));
        productsLabel.setText(String.valueOf(s.products));
        suppliersLabel.setText(String.valueOf(s.suppliers));
    }

    private void updateMonthlyRevenueChart(List<DashboardDAO.MonthlyRevenue> data) {
        revenueMonthlyChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Monthly Revenue");
        for (DashboardDAO.MonthlyRevenue item : data)
            series.getData().add(new XYChart.Data<>(item.month, item.revenue));
        revenueMonthlyChart.getData().add(series);
    }

    private void updateCustomerGrowthChart(List<DashboardDAO.CustomerGrowth> data) {
        customerGrowthChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("New Customers");
        for (DashboardDAO.CustomerGrowth item : data)
            series.getData().add(new XYChart.Data<>(item.month, item.count));
        customerGrowthChart.getData().add(series);
    }

    private void updateRevenueByCategoryChart(List<DashboardDAO.CategoryRevenue> data) {
        revenueByCategoryChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue by Category");
        for (DashboardDAO.CategoryRevenue item : data)
            series.getData().add(new XYChart.Data<>(item.category, item.revenue));
        revenueByCategoryChart.getData().add(series);
    }

    private void updateWarehouseStockChart(List<DashboardDAO.WarehouseStock> data) {
        warehouseStockChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Total Stock Units");
        for (DashboardDAO.WarehouseStock item : data)
            series.getData().add(new XYChart.Data<>(item.warehouse, item.totalStock));
        warehouseStockChart.getData().add(series);
    }

    private void updateEmployeePerformanceChart(List<DashboardDAO.EmployeePerformance> data) {
        employeePerformanceChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Total Sales (₪)");
        for (DashboardDAO.EmployeePerformance item : data)
            series.getData().add(new XYChart.Data<>(item.employeeName, item.totalSales));
        employeePerformanceChart.getData().add(series);
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }
}