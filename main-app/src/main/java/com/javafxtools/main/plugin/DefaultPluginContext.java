package com.javafxtools.main.plugin;

import com.javafxtools.plugin.context.PluginContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultPluginContext implements PluginContext {

    private static final Logger logger = LoggerFactory.getLogger(DefaultPluginContext.class);
    
    private final String pluginId;
    private final PluginManager pluginManager;
    private final Map<String, Object> settings;
    private final Map<Class<?>, Object> services;

    public DefaultPluginContext(String pluginId, PluginManager pluginManager) {
        this.pluginId = pluginId;
        this.pluginManager = pluginManager;
        this.settings = new ConcurrentHashMap<>();
        this.services = new ConcurrentHashMap<>();
    }

    @Override
    public String getPluginId() {
        return pluginId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> getService(Class<T> serviceType) {
        Object service = services.get(serviceType);
        if (service != null) {
            return Optional.of((T) service);
        }
        return Optional.empty();
    }

    @Override
    public void registerService(Class<?> serviceType, Object service) {
        if (serviceType.isInstance(service)) {
            services.put(serviceType, service);
            logger.debug("Service registered: {} for plugin: {}", serviceType.getName(), pluginId);
        }
    }

    @Override
    public Object getSetting(String key) {
        return settings.get(key);
    }

    @Override
    public Object getSetting(String key, Object defaultValue) {
        return settings.getOrDefault(key, defaultValue);
    }

    @Override
    public void setSetting(String key, Object value) {
        settings.put(key, value);
    }

    @Override
    public Map<String, Object> getSettings() {
        return new ConcurrentHashMap<>(settings);
    }

    @Override
    public void logInfo(String message) {
        logger.info("[{}] {}", pluginId, message);
    }

    @Override
    public void logError(String message, Throwable throwable) {
        logger.error("[{}] {}", pluginId, message, throwable);
    }

    @Override
    public void showNotification(String title, String message) {
        logger.info("Notification [{}]: {} - {}", pluginId, title, message);
    }
}
