module com.javafxtools.plugin.sql {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires transitive javafx.fxml;
    requires org.slf4j;
    requires com.javafxtools.plugin;

    opens com.javafxtools.plugin.sql to javafx.fxml;
    
    exports com.javafxtools.plugin.sql;
    
    provides com.javafxtools.plugin.api.ToolPlugin with com.javafxtools.plugin.sql.SqlFormatterPlugin;
}
