module com.javafxtools.plugin {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires transitive javafx.fxml;
    requires org.slf4j;

    exports com.javafxtools.plugin.api;
    exports com.javafxtools.plugin.context;
    exports com.javafxtools.plugin.model;
    exports com.javafxtools.plugin.exception;
}
