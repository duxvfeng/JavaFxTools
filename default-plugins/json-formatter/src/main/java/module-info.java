module com.javafxtools.plugin.json {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires transitive javafx.fxml;
    requires org.slf4j;
    requires org.json;
    requires com.javafxtools.plugin;

    opens com.javafxtools.plugin.json to javafx.fxml;
    
    exports com.javafxtools.plugin.json;
    
    provides com.javafxtools.plugin.api.ToolPlugin with com.javafxtools.plugin.json.JsonFormatterPlugin;
}
