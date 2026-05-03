package com.javafxtools.plugin.exception;

public class PluginUnloadException extends Exception {

    public PluginUnloadException(String message) {
        super(message);
    }

    public PluginUnloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
