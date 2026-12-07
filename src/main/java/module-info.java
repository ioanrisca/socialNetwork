/**
 * Modular entry point for the social network application.
 */
module socialNetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports main to javafx.graphics;
    opens ui to javafx.fxml;
    opens domain to javafx.base, javafx.fxml;
}
