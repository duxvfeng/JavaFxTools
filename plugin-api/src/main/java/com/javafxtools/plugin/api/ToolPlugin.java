package com.javafxtools.plugin.api;

import com.javafxtools.plugin.context.PluginContext;
import com.javafxtools.plugin.model.PluginMetadata;
import javafx.scene.Node;

public interface ToolPlugin {

    String getPluginId();

    String getPluginName();

    String getVersion();

    String getDescription();

    PluginMetadata getMetadata();

    void initialize(PluginContext context) throws Exception;

    Node createUI();

    void onActivate();

    void onDeactivate();

    void destroy();

    boolean isHotLoadable();
}
