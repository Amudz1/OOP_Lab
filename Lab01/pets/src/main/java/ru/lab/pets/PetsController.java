package ru.lab.pets;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

public class PetsController {
    @FXML
    private void showCat(ActionEvent event) throws IOException {
        openPage(event, "cat.fxml");
    }

    @FXML
    private void showDog(ActionEvent event) throws IOException {
        openPage(event, "dog.fxml");
    }

    private void openPage(ActionEvent event, String file) throws IOException {
        var button = (Node) event.getSource();
        Parent page = FXMLLoader.load(PetsController.class.getResource(file));
        button.getScene().setRoot(page);
    }
}
