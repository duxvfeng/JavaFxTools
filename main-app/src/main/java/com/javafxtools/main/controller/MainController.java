package com.javafxtools.main.controller;

import com.javafxtools.main.MainApp;
import com.javafxtools.main.plugin.PluginManager;
import com.javafxtools.main.plugin.PluginWrapper;
import com.javafxtools.plugin.model.PluginState;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable, PluginManager.PluginListener {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    @FXML
    private TabPane mainTabPane;
    @FXML
    private Label statusLabel;
    @FXML
    private Label pluginCountLabel;
    @FXML
    private Button pluginManagerBtn;
    @FXML
    private Button refreshBtn;

    private MainApp mainApp;
    private PluginManager pluginManager;
    private ObservableList<PluginWrapper> pluginList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.mainApp = MainApp.getInstance();
        this.pluginManager = mainApp.getPluginManager();
        this.pluginList = FXCollections.observableArrayList();
        
        pluginManager.addPluginListener(this);
        
        updateStatus("就绪");
        loadExistingPlugins();
    }

    private void loadExistingPlugins() {
        List<PluginWrapper> plugins = pluginManager.getLoadedPlugins();
        pluginList.setAll(plugins);
        
        for (PluginWrapper wrapper : plugins) {
            addPluginTab(wrapper);
        }
        
        updatePluginCount();
    }

    @Override
    public void onPluginLoaded(PluginWrapper wrapper) {
        Platform.runLater(() -> {
            pluginList.add(wrapper);
            addPluginTab(wrapper);
            updatePluginCount();
            updateStatus("插件已加载: " + wrapper.getPluginName());
        });
    }

    @Override
    public void onPluginUnloaded(PluginWrapper wrapper) {
        Platform.runLater(() -> {
            pluginList.remove(wrapper);
            removePluginTab(wrapper);
            updatePluginCount();
            updateStatus("插件已卸载: " + wrapper.getPluginName());
        });
    }

    private void addPluginTab(PluginWrapper wrapper) {
        if (wrapper.getState() == PluginState.INITIALIZED || wrapper.getState() == PluginState.ACTIVE) {
            try {
                Tab tab = new Tab(wrapper.getPluginName());
                tab.setId("plugin-tab-" + wrapper.getPluginId());
                tab.setContent(wrapper.getUINode());
                tab.setUserData(wrapper);
                
                tab.setOnClosed(event -> {
                    pluginManager.deactivatePlugin(wrapper.getPluginId());
                    logger.info("Plugin tab closed: {}", wrapper.getPluginName());
                });
                
                mainTabPane.getTabs().add(tab);
                pluginManager.activatePlugin(wrapper.getPluginId());
                
            } catch (Exception e) {
                logger.error("Failed to add plugin tab: {}", wrapper.getPluginName(), e);
                showAlert("错误", "无法加载插件界面", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void removePluginTab(PluginWrapper wrapper) {
        String tabId = "plugin-tab-" + wrapper.getPluginId();
        mainTabPane.getTabs().removeIf(tab -> tabId.equals(tab.getId()));
    }

    private void updatePluginCount() {
        int count = pluginList.size();
        pluginCountLabel.setText("已加载插件: " + count);
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    @FXML
    private void openPluginManager(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/PluginManagerView.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("插件管理");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(mainApp.getPrimaryStage());
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
            
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            
            PluginManagerController controller = loader.getController();
            controller.setStage(stage);
            
            stage.showAndWait();
            
        } catch (IOException e) {
            logger.error("Failed to open plugin manager", e);
            showAlert("错误", "无法打开插件管理窗口", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void refreshPlugins(ActionEvent event) {
        try {
            updateStatus("正在刷新插件...");
            
            for (PluginWrapper wrapper : pluginList) {
                if (wrapper.getState() == PluginState.ACTIVE) {
                    wrapper.getPlugin().onDeactivate();
                }
            }
            
            mainTabPane.getTabs().removeIf(tab -> tab.getId() != null && tab.getId().startsWith("plugin-tab-"));
            pluginList.clear();
            
            pluginManager.loadExternalPlugins();
            loadExistingPlugins();
            
            updateStatus("插件刷新完成");
            showAlert("提示", "刷新完成", "已重新加载所有插件", Alert.AlertType.INFORMATION);
            
        } catch (Exception e) {
            logger.error("Failed to refresh plugins", e);
            updateStatus("刷新失败");
            showAlert("错误", "刷新插件失败", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.showAndWait();
    }
}
