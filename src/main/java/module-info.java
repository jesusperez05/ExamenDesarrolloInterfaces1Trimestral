/**
 * Módulo de la aplicación de gestión de la clínica veterinaria.
 */
module com.cesur.appexamen {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    opens com.cesur.appexamen to javafx.fxml;
    exports com.cesur.appexamen;
    opens com.cesur.appexamen.controllers to javafx.fxml;
    exports com.cesur.appexamen.controllers;
    exports com.cesur.appexamen.common;
    exports com.cesur.appexamen.data;
    exports com.cesur.appexamen.models;
}
