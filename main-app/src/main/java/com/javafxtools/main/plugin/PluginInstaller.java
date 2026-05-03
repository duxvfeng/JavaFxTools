package com.javafxtools.main.plugin;

import com.javafxtools.plugin.exception.PluginLoadException;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.concurrent.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;

public class PluginInstaller {

    private static final Logger logger = LoggerFactory.getLogger(PluginInstaller.class);
    
    private final PluginManager pluginManager;
    private final SimpleBooleanProperty installing = new SimpleBooleanProperty(false);
    private final SimpleDoubleProperty progress = new SimpleDoubleProperty(0.0);
    private final SimpleStringProperty status = new SimpleStringProperty("");

    public PluginInstaller(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    public void installPlugin(Path sourcePath, boolean hotInstall, 
                              Consumer<PluginWrapper> onSuccess, 
                              Consumer<Exception> onError) {
        if (installing.get()) {
            onError.accept(new IllegalStateException("Another installation is in progress"));
            return;
        }

        Task<PluginWrapper> installTask = new Task<>() {
            @Override
            protected PluginWrapper call() throws Exception {
                updateProgress(0, 100);
                updateMessage("Validating plugin...");
                
                validatePluginFile(sourcePath);
                updateProgress(20, 100);
                
                updateMessage("Copying plugin to plugins directory...");
                Path targetPath = copyPluginToInstallDir(sourcePath);
                updateProgress(50, 100);
                
                updateMessage("Loading plugin...");
                PluginWrapper wrapper = pluginManager.loadPlugin(targetPath, hotInstall);
                updateProgress(80, 100);
                
                updateMessage("Activating plugin...");
                pluginManager.activatePlugin(wrapper.getPluginId());
                updateProgress(100, 100);
                
                return wrapper;
            }
        };

        installTask.setOnRunning(event -> {
            installing.set(true);
            status.set("Installing...");
        });

        installTask.setOnSucceeded(event -> {
            installing.set(false);
            status.set("Installation complete");
            PluginWrapper result = installTask.getValue();
            if (onSuccess != null) {
                onSuccess.accept(result);
            }
        });

        installTask.setOnFailed(event -> {
            installing.set(false);
            status.set("Installation failed");
            Throwable exception = installTask.getException();
            if (onError != null && exception instanceof Exception) {
                onError.accept((Exception) exception);
            }
            logger.error("Plugin installation failed", exception);
        });

        progress.bind(installTask.progressProperty());
        status.bind(installTask.messageProperty());

        Thread thread = new Thread(installTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void validatePluginFile(Path path) throws PluginLoadException {
        if (!Files.exists(path)) {
            throw new PluginLoadException("Plugin file does not exist: " + path);
        }
        
        String fileName = path.getFileName().toString().toLowerCase();
        if (!fileName.endsWith(".jar")) {
            throw new PluginLoadException("Invalid plugin file format. Must be a JAR file.");
        }
        
        try {
            long size = Files.size(path);
            if (size == 0) {
                throw new PluginLoadException("Plugin file is empty");
            }
        } catch (IOException e) {
            throw new PluginLoadException("Cannot read plugin file: " + e.getMessage(), e);
        }
    }

    private Path copyPluginToInstallDir(Path sourcePath) throws PluginLoadException {
        try {
            Path targetDir = pluginManager.getPluginDirectory();
            String fileName = sourcePath.getFileName().toString();
            
            Path targetPath = targetDir.resolve(fileName);
            
            if (Files.exists(targetPath)) {
                throw new PluginLoadException("Plugin already exists: " + fileName);
            }
            
            Files.copy(sourcePath, targetPath, StandardCopyOption.COPY_ATTRIBUTES);
            
            return targetPath;
            
        } catch (IOException e) {
            throw new PluginLoadException("Failed to copy plugin file: " + e.getMessage(), e);
        }
    }

    public boolean isInstalling() {
        return installing.get();
    }

    public ReadOnlyBooleanProperty installingProperty() {
        return installing;
    }

    public double getProgress() {
        return progress.get();
    }

    public ReadOnlyDoubleProperty progressProperty() {
        return progress;
    }

    public String getStatus() {
        return status.get();
    }

    public ReadOnlyStringProperty statusProperty() {
        return status;
    }
}
