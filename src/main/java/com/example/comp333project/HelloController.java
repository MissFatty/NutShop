package com.example.comp333project;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;

public class HelloController {

    @FXML private TabPane mainTabPane;
    @FXML private Label loggedInLabel;

    @FXML
    public void initialize() {
        // Show logged-in employee name and role in the top bar
        if (Session.isLoggedIn()) {
            loggedInLabel.setText("👤 " + Session.getFullName() + "  |  " + Session.getRole());
        }
    }

    @FXML
    private void onLogout(ActionEvent event) {
        Session.clear();
        SceneUtil.switchTo(event, "login.fxml", "Sales Management System — Login");
    }
}
