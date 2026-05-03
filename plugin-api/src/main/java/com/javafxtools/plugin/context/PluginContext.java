package com.javafxtools.plugin.context;

import java.util.Map;
import java.util.Optional;

public interface PluginContext {

    String getPluginId();

    <T> Optional<T> getService(Class<T> serviceType);

    void registerService(Class<?> serviceType, Object service);

    Object getSetting(String key);

    Object getSetting(String key, Object defaultValue);

    void setSetting(String key, Object value);

    Map<String, Object> getSettings();

    void logInfo(String message);

    void logError(String message, Throwable throwable);

    void showNotification(String title, String message);
}
