module cl.mellplay {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports cl.mellplay;
    exports cl.mellplay.controller;
    opens cl.mellplay.controller to javafx.fxml;
}
