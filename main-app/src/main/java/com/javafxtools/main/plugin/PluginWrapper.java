package com.javafxtools.main.plugin;

import com.javafxtools.plugin.api.ToolPlugin;
import com.javafxtools.plugin.context.PluginContext;
import com.javafxtools.plugin.model.PluginMetadata;
import com.javafxtools.plugin.model.PluginState;
import javafx.scene.Node;

import java.nio.file.Path;

public class PluginWrapper {

    private final ToolPlugin plugin;
    private final PluginMetadata metadata;
    private final PluginContext context;
    private final Path pluginPath;
    private final boolean hotLoadable;
    private PluginState state;
    private Node uiNode;
    private long loadTime;

    public PluginWrapper(ToolPlugin plugin, PluginMetadata metadata, 
                         PluginContext context, Path pluginPath, boolean hotLoadable) {
        this.plugin = plugin;
        this.metadata = metadata;
        this.context = context;
        this.pluginPath = pluginPath;
        this.hotLoadable = hotLoadable;
        this.state = PluginState.NOT_LOADED;
        this.loadTime = System.currentTimeMillis();
    }

    public ToolPlugin getPlugin() {
        return plugin;
    }

    public PluginMetadata getMetadata() {
        return metadata;
    }

    public PluginContext getContext() {
        return context;
    }

    public Path getPluginPath() {
        return pluginPath;
    }

    public boolean isHotLoadable() {
        return hotLoadable && plugin.isHotLoadable();
    }

    public PluginState getState() {
        return state;
    }

    public void setState(PluginState state) {
        this.state = state;
    }

    public Node getUINode() {
        if (uiNode == null && state == PluginState.INITIALIZED) {
            uiNode = plugin.createUI();
        }
        return uiNode;
    }

    public void setUINode(Node uiNode) {
        this.uiNode = uiNode;
    }

    public long getLoadTime() {
        return loadTime;
    }

    public String getPluginId() {
        return metadata.getPluginId();
    }

    public String getPluginName() {
        return metadata.getPluginName();
    }

    public String getVersion() {
        return metadata.getVersion();
    }
}
