package com.example.comp333project;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class SceneUtil {

    private SceneUtil() {}

    public static Parent load(String fxmlName) {
        String path = "/com/example/comp333project/" + fxmlName;
        URL url = SceneUtil.class.getResource(path);

        if (url == null) {
            throw new RuntimeException("FXML not found: " + path);
        }

        try {
            FXMLLoader loader = new FXMLLoader(url);
            return loader.load();
        } catch (IOException e) {
            showError("FXML Loading Error", "Failed to load: " + fxmlName + "\n" + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static void switchTo(ActionEvent event, String fxmlName, String title) {
        try {
            Stage stage = stageFrom(event);
            Parent root = load(fxmlName);
            stage.setTitle(title);
            stage.getScene().setRoot(root);
            stage.setMaximized(true);
            stage.show();
        } catch (Exception e) {
            showError("Navigation Error", "Failed to switch to: " + fxmlName + "\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Stage stageFrom(ActionEvent event) {
        Node node = (Node) event.getSource();
        return (Stage) node.getScene().getWindow();
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("An error occurred");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
