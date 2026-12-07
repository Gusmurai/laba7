module ru.kafpin.testfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;

    opens ru.kafpin.testfx to javafx.fxml;
    opens ru.kafpin.testfx.controllers to javafx.fxml;
    opens ru.kafpin.testfx.models to com.fasterxml.jackson.databind, javafx.base;

    exports ru.kafpin.testfx;
    exports ru.kafpin.testfx.models;
    exports ru.kafpin.testfx.controllers;
    exports ru.kafpin.testfx.dao;
}