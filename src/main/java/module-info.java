module cl.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    exports cl.biblioteca.app;
    opens cl.biblioteca.controller to javafx.fxml;
}
