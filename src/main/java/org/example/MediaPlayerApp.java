package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.event.FullscreenRequestEvent;
import org.example.ui.PlayerView;
import org.example.ui.TitleBar;
import org.example.ui.window.WindowResizer;

import java.io.File;

public class MediaPlayerApp extends Application {
    private static final int DEFAULT_WIDTH = 1280;
    private static final int DEFAULT_HEIGHT = 720;

    private PlayerView playerView;
    private FileChooser fileChooser;

    private final MenuItem openItem = new MenuItem("Open");
    private final MenuItem enterFullscreenItem = new MenuItem("Fullscreen");
    private final MenuItem exitFullscreenItem = new MenuItem("Exit Fullscreen");

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        fileChooser = new FileChooser();
        playerView = new PlayerView();
        playerView.setTop(createMenuBar(stage));

        TitleBar titleBar = new TitleBar();
        titleBar.bindTo(stage);

        BorderPane root = new BorderPane();
        root.setTop(titleBar);
        root.setCenter(playerView);

        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT, Color.web("#bfc2c7"));
        stage.setScene(scene);
        stage.initStyle(StageStyle.UNDECORATED);

        new WindowResizer(stage, scene).install();

        stage.addEventHandler(FullscreenRequestEvent.FULLSCREEN_REQUEST, event -> toggleFullscreen(stage));
        stage.fullScreenProperty().addListener((obs, was, isNow) -> updateFullscreenMenuItems(isNow));

        stage.show();
    }

    private MenuBar createMenuBar(Stage stage) {
        openItem.setOnAction(e -> openFile(stage));
        enterFullscreenItem.setAccelerator(new KeyCodeCombination(KeyCode.F11));
        enterFullscreenItem.setOnAction(e -> toggleFullscreen(stage));
        exitFullscreenItem.setAccelerator(new KeyCodeCombination(KeyCode.ESCAPE));
        exitFullscreenItem.setOnAction(e -> toggleFullscreen(stage));
        exitFullscreenItem.setVisible(false);

        Menu menu = new Menu("Menu");
        menu.getItems().addAll(openItem, enterFullscreenItem, exitFullscreenItem);

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().add(menu);
        return menuBar;
    }

    private void openFile(Stage stage) {
        if (playerView.hasMedia()) {
            playerView.pause();
        }

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            playerView.loadMedia(file.toURI().toString());
        }
    }

    private void toggleFullscreen(Stage stage) {
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void updateFullscreenMenuItems(boolean isFullScreen) {
        enterFullscreenItem.setVisible(!isFullScreen);
        exitFullscreenItem.setVisible(isFullScreen);
    }
}