module com.ims.internship {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens com.ims.internship to javafx.fxml;
    exports com.ims.internship;
}