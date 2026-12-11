package ru.lab.pets;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PetsApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        var loader = new FXMLLoader(PetsApp.class.getResource("dog.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Кот и собака");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
