package ru.lab.multiplication;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TableApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        var loader = new FXMLLoader(TableApp.class.getResource("table.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Таблица умножения");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
