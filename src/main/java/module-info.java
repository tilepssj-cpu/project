module kg.ecla.vetclinic {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;                 // JDBC API
    requires org.xerial.sqlitejdbc;    // SQLite driver

    opens kg.ecla.vetclinic to javafx.graphics;             // starts App
    opens kg.ecla.vetclinic.controller to javafx.fxml;      // fills @FXML fields
}
