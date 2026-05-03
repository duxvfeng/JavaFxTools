package com.javafxtools.main;

import com.javafxtools.main.plugin.PluginManager;
import com.javafxtools.main.plugin.PluginWrapper;
import com.javafxtools.plugin.api.ToolPlugin;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class MainApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);
    private static MainApp instance;
    private Stage primaryStage;
    private PluginManager pluginManager;

    @Override
    public void init() throws Exception {
        instance = this;
        pluginManager = PluginManager.getInstance();
        logger.info("Initializing JavaFX Tools...");
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        initializePlugins();
        setupMainStage();
        showMainScene();
    }

    private void initializePlugins() {
        try {
            logger.info("Loading default plugins...");
            pluginManager.loadDefaultPlugins();
            List<PluginWrapper> plugins = pluginManager.getLoadedPlugins();
            logger.info("Loaded {} plugins", plugins.size());
        } catch (Exception e) {
            logger.error("Failed to initialize plugins", e);
        }
    }

    private void setupMainStage() {
        primaryStage.setTitle("JavaFX Tools");
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        
        try {
            Image icon = new Image(MainApp.class.getResourceAsStream("/images/icon.png"));
            if (icon != null) {
                primaryStage.getIcons().add(icon);
            }
        } catch (Exception e) {
            logger.warn("Application icon not found");
        }
    }

    private void showMainScene() throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/MainView.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root);
        scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.show();
        
        logger.info("Application started successfully");
    }

    @Override
    public void stop() throws Exception {
        logger.info("Stopping application...");
        pluginManager.unloadAllPlugins();
        logger.info("Application stopped");
        super.stop();
    }

    public static MainApp getInstance() {
        return instance;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public PluginManager getPluginManager() {
        return pluginManager;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
