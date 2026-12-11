package ru.lab.versions;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VersionsApp extends Application {
    @Override
    public void start(Stage stage) {
        var versions = new Label();
        var button = new Button("Показать версии");
        button.setOnAction(event -> versions.setText(
                "Java " + System.getProperty("java.version")
                + "\nJavaFX " + System.getProperty("javafx.version")));

        var box = new VBox(16, versions, button);
        box.setAlignment(Pos.CENTER);
        stage.setScene(new Scene(box, 340, 210));
        stage.setTitle("Версии Java и JavaFX");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
