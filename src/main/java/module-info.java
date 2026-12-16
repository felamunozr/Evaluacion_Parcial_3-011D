module com.munozr.panaderiaypasteleria {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires java.desktop;

    opens com.munozr.panaderiaypasteleria to javafx.fxml;
    opens com.munozr.panaderiaypasteleria.controller to javafx.fxml;
    opens com.munozr.panaderiaypasteleria.model to javafx.base;
    exports com.munozr.panaderiaypasteleria;
}