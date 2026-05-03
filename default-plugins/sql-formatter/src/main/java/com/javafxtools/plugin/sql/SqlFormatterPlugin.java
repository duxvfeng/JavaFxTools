package com.javafxtools.plugin.sql;

import com.javafxtools.plugin.api.ToolPlugin;
import com.javafxtools.plugin.context.PluginContext;
import com.javafxtools.plugin.model.PluginMetadata;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

public class SqlFormatterPlugin implements ToolPlugin {

    private static final Logger logger = LoggerFactory.getLogger(SqlFormatterPlugin.class);
    
    public static final String PLUGIN_ID = "sql-formatter";
    public static final String PLUGIN_NAME = "SQL 格式化工具";
    public static final String VERSION = "1.0.0";
    public static final String DESCRIPTION = "提供 SQL 语句格式化、关键字高亮和压缩功能";
    public static final String AUTHOR = "JavaFX Tools Team";
    public static final String CATEGORY = "Formatter";
    public static final boolean HOT_LOADABLE = true;
    
    private PluginContext context;
    private PluginMetadata metadata;

    @Override
    public String getPluginId() {
        return PLUGIN_ID;
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }

    @Override
    public String getVersion() {
        return VERSION;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public PluginMetadata getMetadata() {
        if (metadata == null) {
            metadata = new PluginMetadata();
            metadata.setPluginId(PLUGIN_ID);
            metadata.setPluginName(PLUGIN_NAME);
            metadata.setVersion(VERSION);
            metadata.setDescription(DESCRIPTION);
            metadata.setAuthor(AUTHOR);
            metadata.setMainClass(getClass().getName());
            metadata.setHotLoadable(HOT_LOADABLE);
            metadata.setCategory(CATEGORY);
        }
        return metadata;
    }

    @Override
    public void initialize(PluginContext context) throws Exception {
        this.context = context;
        logger.info("SQL Formatter plugin initialized");
        context.logInfo("SQL Formatter plugin initialized successfully");
    }

    @Override
    public Node createUI() {
        try {
            URL fxmlLocation = getClass().getResource("/view/SqlFormatterView.fxml");
            if (fxmlLocation == null) {
                logger.error("Cannot find SQL Formatter FXML file");
                return createFallbackUI();
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            loader.setController(new SqlFormatterController());
            Parent root = loader.load();
            
            logger.info("SQL Formatter UI created");
            return root;
            
        } catch (IOException e) {
            logger.error("Failed to create SQL Formatter UI", e);
            return createFallbackUI();
        }
    }

    private Node createFallbackUI() {
        javafx.scene.control.Label label = new javafx.scene.control.Label("SQL Formatter Plugin - UI Load Failed");
        label.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
        return label;
    }

    @Override
    public void onActivate() {
        logger.info("SQL Formatter plugin activated");
        if (context != null) {
            context.logInfo("SQL Formatter activated");
        }
    }

    @Override
    public void onDeactivate() {
        logger.info("SQL Formatter plugin deactivated");
        if (context != null) {
            context.logInfo("SQL Formatter deactivated");
        }
    }

    @Override
    public void destroy() {
        logger.info("SQL Formatter plugin destroyed");
        if (context != null) {
            context.logInfo("SQL Formatter plugin cleanup completed");
        }
    }

    @Override
    public boolean isHotLoadable() {
        return HOT_LOADABLE;
    }
}
