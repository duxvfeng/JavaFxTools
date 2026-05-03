package com.javafxtools.plugin.json;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONTokener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class JsonFormatterController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(JsonFormatterController.class);

    @FXML
    private TextArea inputArea;
    @FXML
    private TextArea outputArea;
    @FXML
    private Label statusLabel;
    @FXML
    private Button formatBtn;
    @FXML
    private Button minifyBtn;
    @FXML
    private Button validateBtn;
    @FXML
    private Button copyBtn;
    @FXML
    private Button clearBtn;
    @FXML
    private ComboBox<Integer> indentSizeCombo;

    private static final int DEFAULT_INDENT = 4;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        indentSizeCombo.getItems().addAll(2, 4, 8);
        indentSizeCombo.setValue(DEFAULT_INDENT);
        
        inputArea.setPromptText("请在此输入或粘贴 JSON 字符串...");
        outputArea.setPromptText("处理结果将显示在这里...");
        outputArea.setEditable(false);
        
        statusLabel.setText("就绪");
        
        logger.info("JSON Formatter controller initialized");
    }

    @FXML
    private void handleFormat(ActionEvent event) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            showError("请输入 JSON 字符串");
            return;
        }
        
        try {
            int indentSize = indentSizeCombo.getValue();
            String formatted = formatJson(input, indentSize);
            outputArea.setText(formatted);
            showSuccess("格式化成功");
            logger.info("JSON formatted successfully");
        } catch (JSONException e) {
            showError("JSON 格式错误: " + e.getMessage());
            logger.error("JSON format error", e);
        }
    }

    @FXML
    private void handleMinify(ActionEvent event) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            showError("请输入 JSON 字符串");
            return;
        }
        
        try {
            String minified = minifyJson(input);
            outputArea.setText(minified);
            showSuccess("压缩成功，共 " + minified.length() + " 字符");
            logger.info("JSON minified successfully");
        } catch (JSONException e) {
            showError("JSON 格式错误: " + e.getMessage());
            logger.error("JSON minify error", e);
        }
    }

    @FXML
    private void handleValidate(ActionEvent event) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            showError("请输入 JSON 字符串");
            return;
        }
        
        try {
            validateJson(input);
            outputArea.setText("JSON 格式有效！\n\n输入的 JSON 字符串语法正确。");
            showSuccess("JSON 格式有效");
            logger.info("JSON validated successfully");
        } catch (JSONException e) {
            outputArea.setText("JSON 格式错误！\n\n错误信息: " + e.getMessage());
            showError("JSON 格式无效: " + e.getMessage());
            logger.error("JSON validation error", e);
        }
    }

    @FXML
    private void handleCopy(ActionEvent event) {
        String output = outputArea.getText();
        if (output == null || output.isEmpty()) {
            showError("没有可复制的内容");
            return;
        }
        
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(output);
        clipboard.setContent(content);
        
        showSuccess("已复制到剪贴板");
        logger.info("Output copied to clipboard");
    }

    @FXML
    private void handleClear(ActionEvent event) {
        inputArea.clear();
        outputArea.clear();
        showSuccess("已清空");
        logger.info("Areas cleared");
    }

    private String formatJson(String jsonString, int indentSize) throws JSONException {
        Object json = parseJson(jsonString);
        if (json instanceof JSONObject) {
            return ((JSONObject) json).toString(indentSize);
        } else if (json instanceof JSONArray) {
            return ((JSONArray) json).toString(indentSize);
        }
        return jsonString;
    }

    private String minifyJson(String jsonString) throws JSONException {
        Object json = parseJson(jsonString);
        if (json instanceof JSONObject) {
            return ((JSONObject) json).toString();
        } else if (json instanceof JSONArray) {
            return ((JSONArray) json).toString();
        }
        return jsonString;
    }

    private void validateJson(String jsonString) throws JSONException {
        parseJson(jsonString);
    }

    private Object parseJson(String jsonString) throws JSONException {
        String trimmed = jsonString.trim();
        if (trimmed.startsWith("{")) {
            return new JSONObject(trimmed);
        } else if (trimmed.startsWith("[")) {
            return new JSONArray(trimmed);
        } else {
            throw new JSONException("无效的 JSON 格式: 必须以 '{' 或 '[' 开头");
        }
    }

    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #27ae60;");
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
    }
}
