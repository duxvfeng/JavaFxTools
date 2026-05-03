package com.javafxtools.main.controller;

import com.javafxtools.main.MainApp;
import com.javafxtools.main.plugin.PluginInstaller;
import com.javafxtools.main.plugin.PluginManager;
import com.javafxtools.main.plugin.PluginWrapper;
import com.javafxtools.plugin.model.PluginState;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class PluginManagerController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(PluginManagerController.class);

    @FXML
    private Button closeBtn;
    @FXML
    private Button refreshListBtn;
    @FXML
    private ListView<PluginWrapper> pluginListView;
    @FXML
    private VBox hotInstallContainer;
    @FXML
    private VBox dropZone;
    @FXML
    private Button selectFileBtn;
    @FXML
    private Label selectedFileLabel;
    @FXML
    private VBox installProgressPane;
    @FXML
    private Label installStatusLabel;
    @FXML
    private ProgressIndicator installProgressIndicator;
    @FXML
    private Label installProgressLabel;
    @FXML
    private VBox installResultPane;
    @FXML
    private Label installResultLabel;
    @FXML
    private Button continueBtn;

    private Stage stage;
    private MainApp mainApp;
    private PluginManager pluginManager;
    private PluginInstaller pluginInstaller;
    private ObservableList<PluginWrapper> pluginList;
    private Path selectedPluginPath;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.mainApp = MainApp.getInstance();
        this.pluginManager = mainApp.getPluginManager();
        this.pluginInstaller = new PluginInstaller(pluginManager);
        this.pluginList = FXCollections.observableArrayList();
        
        pluginListView.setItems(pluginList);
        pluginListView.setCellFactory(param -> new com.javafxtools.main.view.PluginListCell());
        
        setupDragAndDrop();
        setupProgressBinding();
        refreshPluginList();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void setupDragAndDrop() {
        dropZone.setOnDragOver(this::handleDragOver);
        dropZone.setOnDragEntered(this::handleDragEntered);
        dropZone.setOnDragExited(this::handleDragExited);
        dropZone.setOnDragDropped(this::handleDragDropped);
    }

    private void handleDragOver(DragEvent event) {
        Dragboard dragboard = event.getDragboard();
        if (dragboard.hasFiles()) {
            List<File> files = dragboard.getFiles();
            if (files.size() == 1 && files.get(0).getName().toLowerCase().endsWith(".jar")) {
                event.acceptTransferModes(TransferMode.COPY);
            }
        }
        event.consume();
    }

    private void handleDragEntered(DragEvent event) {
        if (event.getGestureSource() != dropZone) {
            dropZone.getStyleClass().add("drag-over");
        }
        event.consume();
    }

    private void handleDragExited(DragEvent event) {
        dropZone.getStyleClass().remove("drag-over");
        event.consume();
    }

    private void handleDragDropped(DragEvent event) {
        Dragboard dragboard = event.getDragboard();
        boolean success = false;
        
        if (dragboard.hasFiles()) {
            List<File> files = dragboard.getFiles();
            if (files.size() == 1) {
                File file = files.get(0);
                if (file.getName().toLowerCase().endsWith(".jar")) {
                    selectedPluginPath = file.toPath();
                    selectedFileLabel.setText("已选择: " + file.getName());
                    startInstallation(selectedPluginPath);
                    success = true;
                }
            }
        }
        
        event.setDropCompleted(success);
        event.consume();
        dropZone.getStyleClass().remove("drag-over");
    }

    private void setupProgressBinding() {
        installProgressIndicator.progressProperty().bind(pluginInstaller.progressProperty());
        installProgressLabel.textProperty().bind(
            pluginInstaller.progressProperty().multiply(100).asString("%.0f%%")
        );
    }

    @FXML
    private void refreshPluginList() {
        List<PluginWrapper> plugins = pluginManager.getLoadedPlugins();
        pluginList.setAll(plugins);
        logger.info("Refreshed plugin list, found {} plugins", plugins.size());
    }

    @FXML
    private void selectPluginFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择插件文件");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("插件文件 (*.jar)", "*.jar")
        );
        
        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {
            selectedPluginPath = selectedFile.toPath();
            selectedFileLabel.setText("已选择: " + selectedFile.getName());
            startInstallation(selectedPluginPath);
        }
    }

    private void startInstallation(Path pluginPath) {
        showProgressUI();
        
        pluginInstaller.installPlugin(pluginPath, true,
            wrapper -> {
                Platform.runLater(() -> showSuccessUI(wrapper));
            },
            error -> {
                Platform.runLater(() -> showErrorUI(error));
            }
        );
    }

    private void showProgressUI() {
        dropZone.setVisible(false);
        dropZone.setManaged(false);
        selectedFileLabel.setVisible(false);
        selectFileBtn.setVisible(false);
        
        installProgressPane.setVisible(true);
        installProgressPane.setManaged(true);
        installResultPane.setVisible(false);
        installResultPane.setManaged(false);
    }

    private void showSuccessUI(PluginWrapper wrapper) {
        installProgressPane.setVisible(false);
        installProgressPane.setManaged(false);
        
        installResultPane.setVisible(true);
        installResultPane.setManaged(true);
        
        installResultLabel.setText("安装成功！\n插件: " + wrapper.getPluginName() + " v" + wrapper.getVersion());
        installResultLabel.getStyleClass().remove("error");
        installResultLabel.getStyleClass().add("success");
        
        refreshPluginList();
    }

    private void showErrorUI(Exception error) {
        installProgressPane.setVisible(false);
        installProgressPane.setManaged(false);
        
        installResultPane.setVisible(true);
        installResultPane.setManaged(true);
        
        installResultLabel.setText("安装失败！\n" + error.getMessage());
        installResultLabel.getStyleClass().remove("success");
        installResultLabel.getStyleClass().add("error");
    }

    @FXML
    private void resetInstallUI() {
        installResultPane.setVisible(false);
        installResultPane.setManaged(false);
        installProgressPane.setVisible(false);
        installProgressPane.setManaged(false);
        
        dropZone.setVisible(true);
        dropZone.setManaged(true);
        selectedFileLabel.setVisible(true);
        selectedFileLabel.setText("未选择文件");
        selectFileBtn.setVisible(true);
        
        selectedPluginPath = null;
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        if (stage != null) {
            stage.close();
        }
    }
}
