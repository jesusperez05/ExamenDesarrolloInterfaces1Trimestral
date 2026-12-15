module com.cesur.appexamen {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.cesur.appexamen to javafx.fxml;
    exports com.cesur.appexamen;
}