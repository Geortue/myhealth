module com.myhealth {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.myhealth to javafx.fxml;
    opens com.myhealth.controller to javafx.fxml;
    
    exports com.myhealth;
}
