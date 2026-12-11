package ru.lab.multiplication;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class TableController {
    @FXML private Label question;
    @FXML private TextField answer;
    private Example example;

    @FXML
    private void initialize() {
        newQuestion();
    }

    @FXML
    private void checkAnswer() {
        boolean correct;
        try {
            correct = example.accepts(answer.getText());
        } catch (NumberFormatException ex) {
            showMessage(Alert.AlertType.WARNING, "Введите целое число",
                    "Поле ответа должно содержать целое число, например 24.");
            answer.requestFocus();
            answer.selectAll();
            return;
        }

        String heading = correct ? "Верно!" : "Неверно. Правильный ответ";
        showMessage(Alert.AlertType.INFORMATION, heading, example.question() + " = " + example.product());
        newQuestion();
    }

    private void newQuestion() {
        example = Example.next();
        question.setText(example.question());
        answer.clear();
        answer.requestFocus();
    }

    private void showMessage(Alert.AlertType type, String heading, String text) {
        var dialog = new Alert(type);
        dialog.initOwner(answer.getScene().getWindow());
        dialog.setTitle("Проверка ответа");
        dialog.setHeaderText(heading);
        dialog.setContentText(text);
        dialog.showAndWait();
    }
}
