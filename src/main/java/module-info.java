module kg.ecla.vetclinic {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens kg.ecla.vetclinic to javafx.graphics;
}
