module com.example.tallerpintura {
    requires javafx.controls;
    requires javafx.fxml;

    // Permite utilizar JDBC
    requires java.sql;

    // Permisos para JavaFX
    opens com.example.tallerpintura to javafx.fxml;
    opens com.example.tallerpintura.controller to javafx.fxml;
    opens com.example.tallerpintura.model to javafx.base;
    exports com.example.tallerpintura;
}
