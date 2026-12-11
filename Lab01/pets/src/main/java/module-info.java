module ru.lab.pets {
    requires javafx.controls;
    requires javafx.fxml;

    opens ru.lab.pets to javafx.fxml;
    exports ru.lab.pets;
}
