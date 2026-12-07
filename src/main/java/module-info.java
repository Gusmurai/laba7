module ru.kafpin.testfx {
    requires javafx.controls;
    requires javafx.fxml;


    opens ru.kafpin.testfx to javafx.fxml;
    exports ru.kafpin.testfx;
}