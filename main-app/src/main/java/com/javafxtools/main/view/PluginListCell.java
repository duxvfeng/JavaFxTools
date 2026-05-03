package com.javafxtools.main.view;

import com.javafxtools.main.plugin.PluginWrapper;
import com.javafxtools.plugin.model.PluginState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PluginListCell extends ListCell<PluginWrapper> {

    private static final Logger logger = LoggerFactory.getLogger(PluginListCell.class);

    private final VBox root;
    private final Label nameLabel;
    private final Label versionLabel;
    private final Label descriptionLabel;
    private final Label statusLabel;
    private final Button toggleBtn;
    private final Button unloadBtn;

    public PluginListCell() {
        root = new VBox(5);
        root.setPadding(new Insets(10, 15, 10, 15));
        root.getStyleClass().add("plugin-list-cell");
        
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        
        nameLabel = new Label();
        nameLabel.getStyleClass().add("plugin-name");
        
        versionLabel = new Label();
        versionLabel.getStyleClass().add("plugin-version");
        
        statusLabel = new Label();
        
        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        
        toggleBtn = new Button();
        toggleBtn.setOnAction(event -> handleToggle());
        
        unloadBtn = new Button("卸载");
        unloadBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        unloadBtn.setOnAction(event -> handleUnload());
        
        buttonRow.getChildren().addAll(toggleBtn, unloadBtn);
        
        topRow.getChildren().addAll(nameLabel, versionLabel);
        HBox.setHgrow(topRow, javafx.scene.layout.Priority.ALWAYS);
        
        HBox statusRow = new HBox(10);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        statusRow.getChildren().add(statusLabel);
        HBox.setHgrow(statusRow, javafx.scene.layout.Priority.ALWAYS);
        
        descriptionLabel = new Label();
        descriptionLabel.getStyleClass().add("plugin-description");
        descriptionLabel.setWrapText(true);
        
        root.getChildren().addAll(topRow, descriptionLabel, statusRow, buttonRow);
    }

    @Override
    protected void updateItem(PluginWrapper item, boolean empty) {
        super.updateItem(item, empty);
        
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            nameLabel.setText(item.getPluginName());
            versionLabel.setText("v" + item.getVersion());
            descriptionLabel.setText(item.getMetadata().getDescription());
            
            PluginState state = item.getState();
            updateStatusDisplay(state);
            
            setGraphic(root);
        }
    }

    private void updateStatusDisplay(PluginState state) {
        if (state == PluginState.ACTIVE) {
            statusLabel.setText("状态: 已启用");
            statusLabel.getStyleClass().remove("plugin-status-inactive");
            statusLabel.getStyleClass().add("plugin-status-active");
            toggleBtn.setText("禁用");
            toggleBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
            unloadBtn.setDisable(false);
        } else if (state == PluginState.INITIALIZED || state == PluginState.INACTIVE) {
            statusLabel.setText("状态: 已禁用");
            statusLabel.getStyleClass().remove("plugin-status-active");
            statusLabel.getStyleClass().add("plugin-status-inactive");
            toggleBtn.setText("启用");
            toggleBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
            unloadBtn.setDisable(true);
        } else {
            statusLabel.setText("状态: " + state.name());
            toggleBtn.setDisable(true);
            unloadBtn.setDisable(true);
        }
        
        PluginWrapper wrapper = getItem();
        if (wrapper != null && !wrapper.isHotLoadable()) {
            unloadBtn.setDisable(true);
            unloadBtn.setText("不支持热卸载");
            unloadBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        } else {
            unloadBtn.setDisable(false);
            unloadBtn.setText("卸载");
            unloadBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        }
    }

    private void handleToggle() {
        PluginWrapper wrapper = getItem();
        if (wrapper == null) return;
        
        com.javafxtools.main.plugin.PluginManager pluginManager = 
            com.javafxtools.main.MainApp.getInstance().getPluginManager();
        
        PluginState state = wrapper.getState();
        
        try {
            if (state == PluginState.ACTIVE) {
                pluginManager.deactivatePlugin(wrapper.getPluginId());
                logger.info("Plugin deactivated: {}", wrapper.getPluginName());
            } else if (state == PluginState.INITIALIZED || state == PluginState.INACTIVE) {
                pluginManager.activatePlugin(wrapper.getPluginId());
                logger.info("Plugin activated: {}", wrapper.getPluginName());
            }
            
            updateItem(wrapper, false);
            
        } catch (Exception e) {
            logger.error("Failed to toggle plugin state", e);
        }
    }

    private void handleUnload() {
        PluginWrapper wrapper = getItem();
        if (wrapper == null) return;
        
        if (!wrapper.isHotLoadable()) {
            logger.warn("Plugin does not support hot unloading: {}", wrapper.getPluginName());
            return;
        }
        
        com.javafxtools.main.plugin.PluginManager pluginManager = 
            com.javafxtools.main.MainApp.getInstance().getPluginManager();
        
        try {
            pluginManager.unloadPlugin(wrapper.getPluginId());
            logger.info("Plugin unloaded: {}", wrapper.getPluginName());
        } catch (Exception e) {
            logger.error("Failed to unload plugin", e);
        }
    }
}
