module ru.lab.multiplication {
    requires javafx.controls;
    requires javafx.fxml;

    opens ru.lab.multiplication to javafx.fxml;
    exports ru.lab.multiplication;
}
