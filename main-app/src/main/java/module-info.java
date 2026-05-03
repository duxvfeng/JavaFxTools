module com.javafxtools.main {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires transitive javafx.fxml;
    requires org.slf4j;
    requires org.slf4j.simple;
    requires com.javafxtools.plugin;

    opens com.javafxtools.main to javafx.fxml;
    opens com.javafxtools.main.controller to javafx.fxml;
    opens com.javafxtools.main.view to javafx.fxml;

    exports com.javafxtools.main;
}
