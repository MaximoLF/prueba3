module com.duoc.arriendobicicletas {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;

    opens com.duoc.arriendobicicletas to javafx.fxml;
    exports com.duoc.arriendobicicletas;
    exports com.duoc.arriendobicicletas.controller;
    opens com.duoc.arriendobicicletas.controller to javafx.fxml;

    opens com.duoc.arriendobicicletas.model to javafx.base;
}