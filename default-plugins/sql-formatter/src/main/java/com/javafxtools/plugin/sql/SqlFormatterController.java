package com.javafxtools.plugin.sql;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class SqlFormatterController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(SqlFormatterController.class);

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
    private Button copyBtn;
    @FXML
    private Button clearBtn;
    @FXML
    private ComboBox<Integer> indentSizeCombo;
    @FXML
    private CheckBox uppercaseKeywordsCheck;
    @FXML
    private CheckBox addLineBreaksCheck;

    private static final int DEFAULT_INDENT = 2;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        indentSizeCombo.getItems().addAll(2, 4, 8);
        indentSizeCombo.setValue(DEFAULT_INDENT);
        
        uppercaseKeywordsCheck.setSelected(true);
        addLineBreaksCheck.setSelected(true);
        
        inputArea.setPromptText("请在此输入或粘贴 SQL 语句...\n\n例如:\nSELECT * FROM users WHERE age > 18 ORDER BY name");
        outputArea.setPromptText("处理结果将显示在这里...");
        outputArea.setEditable(false);
        
        statusLabel.setText("就绪");
        
        logger.info("SQL Formatter controller initialized");
    }

    @FXML
    private void handleFormat(ActionEvent event) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            showError("请输入 SQL 语句");
            return;
        }
        
        try {
            int indentSize = indentSizeCombo.getValue();
            boolean uppercase = uppercaseKeywordsCheck.isSelected();
            boolean addLineBreaks = addLineBreaksCheck.isSelected();
            
            String formatted = formatSql(input, indentSize, uppercase, addLineBreaks);
            outputArea.setText(formatted);
            showSuccess("格式化成功");
            logger.info("SQL formatted successfully");
        } catch (Exception e) {
            showError("格式化错误: " + e.getMessage());
            logger.error("SQL format error", e);
        }
    }

    @FXML
    private void handleMinify(ActionEvent event) {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            showError("请输入 SQL 语句");
            return;
        }
        
        try {
            String minified = minifySql(input);
            outputArea.setText(minified);
            showSuccess("压缩成功，共 " + minified.length() + " 字符");
            logger.info("SQL minified successfully");
        } catch (Exception e) {
            showError("压缩错误: " + e.getMessage());
            logger.error("SQL minify error", e);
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

    private String formatSql(String sql, int indentSize, boolean uppercase, boolean addLineBreaks) {
        String trimmed = sql.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        
        String processed = trimmed;
        if (uppercase) {
            processed = normalizeKeywords(processed);
        }
        
        if (addLineBreaks) {
            processed = addLineBreaks(processed, indentSize);
        }
        
        return processed;
    }

    private String normalizeKeywords(String sql) {
        String[] keywords = {
            "SELECT", "FROM", "WHERE", "AND", "OR", "NOT", "IN", "LIKE", "ORDER", "BY",
            "GROUP", "HAVING", "JOIN", "LEFT", "RIGHT", "INNER", "OUTER", "FULL", "ON",
            "UNION", "ALL", "DISTINCT", "AS", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
            "DELETE", "CREATE", "TABLE", "DROP", "ALTER", "ADD", "COLUMN", "INDEX",
            "PRIMARY", "KEY", "FOREIGN", "CONSTRAINT", "DEFAULT", "NULL", "IS", "BETWEEN",
            "EXISTS", "CASE", "WHEN", "THEN", "ELSE", "END", "LIMIT", "OFFSET", "TOP",
            "TRUNCATE", "COMMIT", "ROLLBACK", "SAVEPOINT", "GRANT", "REVOKE", "WITH"
        };
        
        String result = sql;
        for (String keyword : keywords) {
            result = result.replaceAll("(?i)\\b" + keyword + "\\b", keyword);
        }
        return result;
    }

    private String addLineBreaks(String sql, int indentSize) {
        StringBuilder result = new StringBuilder();
        String indent = " ".repeat(indentSize);
        
        String[] lineBreakKeywords = {
            "FROM", "WHERE", "AND", "OR", "ORDER BY", "GROUP BY", "HAVING",
            "LEFT JOIN", "RIGHT JOIN", "INNER JOIN", "JOIN", "ON",
            "UNION", "UNION ALL", "VALUES", "SET"
        };
        
        String processed = sql;
        for (String keyword : lineBreakKeywords) {
            String pattern = "(?i)(?<!\\S)(" + keyword.replace(" ", "\\s+") + ")(?!\\S)";
            processed = processed.replaceAll(pattern, "\n" + indent + keyword.toUpperCase());
        }
        
        if (processed.toUpperCase().startsWith("SELECT")) {
            int selectEnd = processed.indexOf("\n");
            if (selectEnd == -1) {
                selectEnd = processed.length();
            }
            String selectPart = processed.substring(0, selectEnd);
            if (selectPart.contains(",")) {
                String columns = selectPart.substring(6);
                selectPart = "SELECT" + columns.replace(",", ",\n" + indent + "    ");
                if (selectEnd < processed.length()) {
                    processed = selectPart + processed.substring(selectEnd);
                } else {
                    processed = selectPart;
                }
            }
        }
        
        return processed.trim();
    }

    private String minifySql(String sql) {
        String result = sql.trim();
        result = result.replaceAll("\\s+", " ");
        result = result.replaceAll("\\s*([,;=()])\\s*", "$1");
        return result;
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
