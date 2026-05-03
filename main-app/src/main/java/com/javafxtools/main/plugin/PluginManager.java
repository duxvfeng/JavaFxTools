package com.javafxtools.main.plugin;

import com.javafxtools.plugin.api.ToolPlugin;
import com.javafxtools.plugin.context.PluginContext;
import com.javafxtools.plugin.exception.PluginLoadException;
import com.javafxtools.plugin.model.PluginMetadata;
import com.javafxtools.plugin.model.PluginState;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

public class PluginManager {

    private static final Logger logger = LoggerFactory.getLogger(PluginManager.class);
    private static final String PLUGIN_DIR = "plugins";
    private static final String DEFAULT_PLUGIN_DIR = "default-plugins";
    
    private static PluginManager instance;
    
    private final Map<String, PluginWrapper> plugins;
    private final Map<String, URLClassLoader> classLoaders;
    private final Map<String, PluginContext> contexts;
    private final List<PluginListener> listeners;
    private Path pluginDirectory;
    private Path defaultPluginDirectory;

    private PluginManager() {
        this.plugins = new ConcurrentHashMap<>();
        this.classLoaders = new ConcurrentHashMap<>();
        this.contexts = new ConcurrentHashMap<>();
        this.listeners = new ArrayList<>();
        initializeDirectories();
    }

    public static synchronized PluginManager getInstance() {
        if (instance == null) {
            instance = new PluginManager();
        }
        return instance;
    }

    private void initializeDirectories() {
        String userDir = System.getProperty("user.dir");
        pluginDirectory = Paths.get(userDir, PLUGIN_DIR);
        defaultPluginDirectory = Paths.get(userDir, DEFAULT_PLUGIN_DIR);
        
        try {
            Files.createDirectories(pluginDirectory);
            Files.createDirectories(defaultPluginDirectory);
            logger.info("Plugin directories initialized");
        } catch (IOException e) {
            logger.error("Failed to create plugin directories", e);
        }
    }

    public void loadDefaultPlugins() throws PluginLoadException {
        logger.info("Loading default plugins from: {}", defaultPluginDirectory);
        
        File[] jarFiles = defaultPluginDirectory.toFile().listFiles((dir, name) -> 
            name.toLowerCase().endsWith(".jar")
        );
        
        if (jarFiles != null) {
            for (File jarFile : jarFiles) {
                try {
                    loadPlugin(jarFile.toPath(), false);
                } catch (PluginLoadException e) {
                    logger.error("Failed to load default plugin: {}", jarFile.getName(), e);
                }
            }
        }
    }

    public void loadExternalPlugins() throws PluginLoadException {
        logger.info("Loading external plugins from: {}", pluginDirectory);
        
        File[] jarFiles = pluginDirectory.toFile().listFiles((dir, name) -> 
            name.toLowerCase().endsWith(".jar")
        );
        
        if (jarFiles != null) {
            for (File jarFile : jarFiles) {
                try {
                    loadPlugin(jarFile.toPath(), true);
                } catch (PluginLoadException e) {
                    logger.error("Failed to load external plugin: {}", jarFile.getName(), e);
                }
            }
        }
    }

    public PluginWrapper loadPlugin(Path pluginPath, boolean hotLoad) throws PluginLoadException {
        String pluginId = extractPluginId(pluginPath);
        
        if (plugins.containsKey(pluginId)) {
            throw new PluginLoadException("Plugin already loaded: " + pluginId);
        }
        
        try {
            PluginMetadata metadata = readPluginMetadata(pluginPath);
            if (metadata == null) {
                throw new PluginLoadException("Cannot read plugin metadata from: " + pluginPath);
            }
            
            URLClassLoader classLoader = createClassLoader(pluginPath);
            Class<?> pluginClass = classLoader.loadClass(metadata.getMainClass());
            
            if (!ToolPlugin.class.isAssignableFrom(pluginClass)) {
                throw new PluginLoadException("Plugin class must implement ToolPlugin interface");
            }
            
            ToolPlugin plugin = (ToolPlugin) pluginClass.getConstructor().newInstance();
            PluginContext context = new DefaultPluginContext(metadata.getPluginId(), this);
            
            PluginWrapper wrapper = new PluginWrapper(plugin, metadata, context, pluginPath, hotLoad);
            wrapper.setState(PluginState.LOADED);
            
            plugins.put(pluginId, wrapper);
            classLoaders.put(pluginId, classLoader);
            contexts.put(pluginId, context);
            
            initializePlugin(wrapper);
            
            notifyPluginLoaded(wrapper);
            
            logger.info("Plugin loaded successfully: {} v{}", metadata.getPluginName(), metadata.getVersion());
            return wrapper;
            
        } catch (PluginLoadException e) {
            throw e;
        } catch (Exception e) {
            throw new PluginLoadException("Failed to load plugin: " + e.getMessage(), e);
        }
    }

    private void initializePlugin(PluginWrapper wrapper) {
        try {
            wrapper.getPlugin().initialize(wrapper.getContext());
            wrapper.setState(PluginState.INITIALIZED);
            logger.info("Plugin initialized: {}", wrapper.getMetadata().getPluginName());
        } catch (Exception e) {
            wrapper.setState(PluginState.ERROR);
            logger.error("Failed to initialize plugin: {}", wrapper.getMetadata().getPluginName(), e);
        }
    }

    public void unloadPlugin(String pluginId) throws Exception {
        PluginWrapper wrapper = plugins.get(pluginId);
        if (wrapper == null) {
            return;
        }
        
        if (!wrapper.isHotLoadable()) {
            throw new Exception("Plugin does not support hot unloading: " + pluginId);
        }
        
        notifyPluginUnloading(wrapper);
        
        wrapper.getPlugin().onDeactivate();
        wrapper.getPlugin().destroy();
        wrapper.setState(PluginState.NOT_LOADED);
        
        URLClassLoader classLoader = classLoaders.remove(pluginId);
        if (classLoader != null) {
            classLoader.close();
        }
        
        plugins.remove(pluginId);
        contexts.remove(pluginId);
        
        notifyPluginUnloaded(wrapper);
        
        logger.info("Plugin unloaded: {}", wrapper.getMetadata().getPluginName());
    }

    public void unloadAllPlugins() {
        List<String> pluginIds = new ArrayList<>(plugins.keySet());
        for (String pluginId : pluginIds) {
            try {
                PluginWrapper wrapper = plugins.get(pluginId);
                wrapper.getPlugin().onDeactivate();
                wrapper.getPlugin().destroy();
                
                URLClassLoader classLoader = classLoaders.remove(pluginId);
                if (classLoader != null) {
                    classLoader.close();
                }
                
                plugins.remove(pluginId);
                contexts.remove(pluginId);
                
            } catch (Exception e) {
                logger.error("Error unloading plugin: {}", pluginId, e);
            }
        }
    }

    public void activatePlugin(String pluginId) {
        PluginWrapper wrapper = plugins.get(pluginId);
        if (wrapper == null || wrapper.getState() != PluginState.INITIALIZED) {
            return;
        }
        
        wrapper.getPlugin().onActivate();
        wrapper.setState(PluginState.ACTIVE);
        logger.info("Plugin activated: {}", wrapper.getMetadata().getPluginName());
    }

    public void deactivatePlugin(String pluginId) {
        PluginWrapper wrapper = plugins.get(pluginId);
        if (wrapper == null || wrapper.getState() != PluginState.ACTIVE) {
            return;
        }
        
        wrapper.getPlugin().onDeactivate();
        wrapper.setState(PluginState.INACTIVE);
        logger.info("Plugin deactivated: {}", wrapper.getMetadata().getPluginName());
    }

    private String extractPluginId(Path pluginPath) {
        String fileName = pluginPath.getFileName().toString();
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }

    private URLClassLoader createClassLoader(Path pluginPath) throws Exception {
        URL jarUrl = pluginPath.toUri().toURL();
        return new URLClassLoader(
            new URL[]{jarUrl},
            PluginManager.class.getClassLoader()
        );
    }

    private PluginMetadata readPluginMetadata(Path pluginPath) {
        try (JarFile jarFile = new JarFile(pluginPath.toFile())) {
            Manifest manifest = jarFile.getManifest();
            if (manifest == null) {
                return null;
            }
            
            Attributes attributes = manifest.getMainAttributes();
            
            PluginMetadata metadata = new PluginMetadata();
            metadata.setPluginId(attributes.getValue("Plugin-Id"));
            metadata.setPluginName(attributes.getValue("Plugin-Name"));
            metadata.setVersion(attributes.getValue("Plugin-Version"));
            metadata.setDescription(attributes.getValue("Plugin-Description"));
            metadata.setAuthor(attributes.getValue("Plugin-Author"));
            metadata.setMainClass(attributes.getValue("Plugin-Main-Class"));
            metadata.setHotLoadable(Boolean.parseBoolean(attributes.getValue("Plugin-Hot-Loadable")));
            metadata.setCategory(attributes.getValue("Plugin-Category"));
            metadata.setIconResource(attributes.getValue("Plugin-Icon"));
            
            if (metadata.getPluginId() == null || metadata.getMainClass() == null) {
                return null;
            }
            
            return metadata;
            
        } catch (Exception e) {
            logger.error("Failed to read plugin metadata", e);
            return null;
        }
    }

    public List<PluginWrapper> getLoadedPlugins() {
        return new ArrayList<>(plugins.values());
    }

    public List<PluginWrapper> getActivePlugins() {
        List<PluginWrapper> active = new ArrayList<>();
        for (PluginWrapper wrapper : plugins.values()) {
            if (wrapper.getState() == PluginState.ACTIVE) {
                active.add(wrapper);
            }
        }
        return active;
    }

    public PluginWrapper getPlugin(String pluginId) {
        return plugins.get(pluginId);
    }

    public Path getPluginDirectory() {
        return pluginDirectory;
    }

    public Path getDefaultPluginDirectory() {
        return defaultPluginDirectory;
    }

    public void addPluginListener(PluginListener listener) {
        listeners.add(listener);
    }

    public void removePluginListener(PluginListener listener) {
        listeners.remove(listener);
    }

    private void notifyPluginLoaded(PluginWrapper wrapper) {
        for (PluginListener listener : listeners) {
            Platform.runLater(() -> listener.onPluginLoaded(wrapper));
        }
    }

    private void notifyPluginUnloading(PluginWrapper wrapper) {
        for (PluginListener listener : listeners) {
            Platform.runLater(() -> listener.onPluginUnloading(wrapper));
        }
    }

    private void notifyPluginUnloaded(PluginWrapper wrapper) {
        for (PluginListener listener : listeners) {
            Platform.runLater(() -> listener.onPluginUnloaded(wrapper));
        }
    }

    @FunctionalInterface
    public interface PluginListener {
        void onPluginLoaded(PluginWrapper wrapper);
        
        default void onPluginUnloading(PluginWrapper wrapper) {}
        
        default void onPluginUnloaded(PluginWrapper wrapper) {}
    }
}
