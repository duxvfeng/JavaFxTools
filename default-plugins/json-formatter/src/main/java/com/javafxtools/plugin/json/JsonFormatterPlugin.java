package com.javafxtools.plugin.json;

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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonFormatterPlugin implements ToolPlugin {

    private static final Logger logger = LoggerFactory.getLogger(JsonFormatterPlugin.class);
    
    public static final String PLUGIN_ID = "json-formatter";
    public static final String PLUGIN_NAME = "JSON 格式化工具";
    public static final String VERSION = "1.0.0";
    public static final String DESCRIPTION = "提供 JSON 字符串格式化、压缩和语法校验功能";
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
        logger.info("JSON Formatter plugin initialized");
        context.logInfo("JSON Formatter plugin initialized successfully");
    }

    @Override
    public Node createUI() {
        try {
            URL fxmlLocation = getClass().getResource("/view/JsonFormatterView.fxml");
            if (fxmlLocation == null) {
                logger.error("Cannot find JSON Formatter FXML file");
                return createFallbackUI();
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            loader.setController(new JsonFormatterController());
            Parent root = loader.load();
            
            logger.info("JSON Formatter UI created");
            return root;
            
        } catch (IOException e) {
            logger.error("Failed to create JSON Formatter UI", e);
            return createFallbackUI();
        }
    }

    private Node createFallbackUI() {
        javafx.scene.control.Label label = new javafx.scene.control.Label("JSON Formatter Plugin - UI Load Failed");
        label.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
        return label;
    }

    @Override
    public void onActivate() {
        logger.info("JSON Formatter plugin activated");
        if (context != null) {
            context.logInfo("JSON Formatter activated");
        }
    }

    @Override
    public void onDeactivate() {
        logger.info("JSON Formatter plugin deactivated");
        if (context != null) {
            context.logInfo("JSON Formatter deactivated");
        }
    }

    @Override
    public void destroy() {
        logger.info("JSON Formatter plugin destroyed");
        if (context != null) {
            context.logInfo("JSON Formatter plugin cleanup completed");
        }
    }

    @Override
    public boolean isHotLoadable() {
        return HOT_LOADABLE;
    }
}
