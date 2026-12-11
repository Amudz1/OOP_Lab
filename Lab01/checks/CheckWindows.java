import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.Window;
import ru.lab.multiplication.TableApp;
import ru.lab.pets.PetsApp;
import ru.lab.versions.VersionsApp;

class CheckWindows {
    public static void main(String[] args) throws Exception {
        Platform.startup(() -> Platform.setImplicitExit(false));
        var checks = new FutureTask<Void>(() -> {
            checkTable();
            checkPets();
            checkVersions();
            return null;
        });
        try {
            Platform.runLater(checks);
            checks.get(30, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }

    private static void checkTable() throws Exception {
        var stage = new Stage();
        new TableApp().start(stage);
        var scene = stage.getScene();
        var question = (Label) scene.lookup("#question");
        var answer = (TextField) scene.lookup("#answer");
        String original = question.getText();
        for (String invalid : new String[] {"", "кот"}) {
            answer.setText(invalid);
            checkDialog(scene, "Введите целое число", "например 24");
            require(original.equals(question.getText()), "Изменился пример после ошибки ввода");
        }
        for (boolean correct : new boolean[] {true, false}) {
            String[] factors = question.getText().split(" × ");
            int left = Integer.parseInt(factors[0]);
            int right = Integer.parseInt(factors[1]);
            require(left >= 2 && left <= 9 && right >= 2 && right <= 9, "Множитель вне диапазона");
            int product = left * right;
            answer.setText(Integer.toString(correct ? product : 0));
            checkDialog(scene, correct ? "Верно!" : "Неверно. Правильный ответ",
                    question.getText() + " = " + product);
            require(answer.getText().isEmpty(), "После проверки остался старый ответ");
        }
        stage.close();
        System.out.println("OK: пустой, текстовый, верный и неверный ответы");
    }

    private static void checkDialog(Scene scene, String heading, String detail) {
        var error = new AtomicReference<Throwable>();
        Platform.runLater(() -> {
            Window dialog = Window.getWindows().stream().filter(w -> w != scene.getWindow() && w.isShowing())
                    .findFirst().orElseThrow();
            try {
                var pane = (DialogPane) dialog.getScene().getRoot();
                require(heading.equals(pane.getHeaderText()), "Неожиданный заголовок диалога");
                require(pane.getContentText().contains(detail), "Неожиданный текст диалога");
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                dialog.hide();
            }
        });
        ((Button) scene.lookup(".button")).fire();
        if (error.get() != null) {
            throw new AssertionError("Ошибка проверки диалога", error.get());
        }
    }

    private static void checkPets() throws Exception {
        var stage = new Stage();
        new PetsApp().start(stage);
        var scene = stage.getScene();
        for (String expected : new String[] {"Собака", "Кот", "Собака"}) {
            var picture = (ImageView) scene.lookup("ImageView");
            require(picture != null && expected.equals(picture.getAccessibleText()), "Открыта другая страница");
            require(!picture.getImage().isError() && picture.getImage().getWidth() > 0, "Рисунок не загрузился");
            ((Button) scene.lookup(".button")).fire();
        }
        stage.close();
        System.out.println("OK: собака → кот → собака, обе картинки загружены");
    }

    private static void checkVersions() {
        var stage = new Stage();
        new VersionsApp().start(stage);
        var scene = stage.getScene();
        var label = (Label) scene.lookup(".label");
        require(label.getText().isEmpty(), "Метка должна быть пустой до нажатия");
        ((Button) scene.lookup(".button")).fire();
        String expected = "Java " + System.getProperty("java.version")
                + "\nJavaFX " + System.getProperty("javafx.version");
        require(expected.equals(label.getText()), "Версии не совпали");
        stage.close();
        System.out.println("OK: " + expected.replace('\n', ' '));
    }

    private static void require(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }
}
