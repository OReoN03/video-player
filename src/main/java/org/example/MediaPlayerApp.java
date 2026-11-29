package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.event.FullscreenRequestEvent;
import org.example.ui.Player;

import java.io.File;

public class MediaPlayerApp extends Application {
    private static final int DEFAULT_WIDTH = 1280;
    private static final int DEFAULT_HEIGHT = 720;

    private Player player;
    private FileChooser fileChooser;

    private final MenuItem openItem = new MenuItem("Open");
    private final MenuItem enterFullscreenItem = new MenuItem("Fullscreen");
    private final MenuItem exitFullscreenItem = new MenuItem("Exit Fullscreen");

    @Override
    public void start(Stage stage) {
        fileChooser = new FileChooser();
        player = new Player();
        player.setTop(createMenuBar(stage));

        Scene scene = new Scene(player, DEFAULT_WIDTH, DEFAULT_HEIGHT, Color.web("#bfc2c7"));
        stage.setScene(scene);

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
        if (player.hasMedia()) {
            player.pause();
        }

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            player.loadMedia(file.toURI().toString());
        }
    }

    private void toggleFullscreen(Stage stage) {
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void updateFullscreenMenuItems(boolean isFullScreen) {
        enterFullscreenItem.setVisible(!isFullScreen);
        exitFullscreenItem.setVisible(isFullScreen);
    }

    public static void main(String[] args) {
        launch(args);
    }
}