module com.example.comp333project {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires java.sql;

    opens com.example.comp333project to javafx.fxml;
    exports com.example.comp333project;

    exports com.example.comp333project.product;
    opens com.example.comp333project.product to javafx.fxml;

    exports com.example.comp333project.customer;
    opens com.example.comp333project.customer to javafx.fxml;

    exports com.example.comp333project.category;
    opens com.example.comp333project.category to javafx.fxml;

    exports com.example.comp333project.supplier;
    opens com.example.comp333project.supplier to javafx.fxml;

    exports com.example.comp333project.supplierproduct;
    opens com.example.comp333project.supplierproduct to javafx.fxml;

    exports com.example.comp333project.order;
    opens com.example.comp333project.order to javafx.fxml;

    exports com.example.comp333project.payment;
    opens com.example.comp333project.payment to javafx.fxml;

    exports com.example.comp333project.employee;
    opens com.example.comp333project.employee to javafx.fxml;

    exports com.example.comp333project.warehouse;
    opens com.example.comp333project.warehouse to javafx.fxml;

    exports com.example.comp333project.review;
    opens com.example.comp333project.review to javafx.fxml;

    exports com.example.comp333project.purchase;
    opens com.example.comp333project.purchase to javafx.fxml;

    exports com.example.comp333project.purchaseitems;
    opens com.example.comp333project.purchaseitems to javafx.fxml;

    exports com.example.comp333project.inventorymovement;
    opens com.example.comp333project.inventorymovement to javafx.fxml;

    opens com.example.comp333project.dashboard to javafx.fxml;
    exports com.example.comp333project.dashboard;
    exports com.example.comp333project.shop;
    opens com.example.comp333project.shop to javafx.fxml;
}
