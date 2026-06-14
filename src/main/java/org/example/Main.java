package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.MalformedURLException;

import static javafx.scene.paint.Color.BLACK;

public class Main extends Application {
    Player player;
    FileChooser fileChooser;

    Menu menu = new Menu("Menu");
    MenuBar menuBar = new MenuBar();
    MenuItem openItem = new MenuItem("Open");
    MenuItem fullscreenItem = new MenuItem("Fullscreen");
    MenuItem exitFullscreenItem = new MenuItem("Exit Fullscreen");

    @Override
    public void start(Stage stage) {
        exitFullscreenItem.setVisible(false);

        fullscreenItem.setAccelerator(new KeyCodeCombination(KeyCode.F11));
        exitFullscreenItem.setAccelerator(new KeyCodeCombination(KeyCode.ESCAPE));

        menu.getItems().add(openItem);
        menu.getItems().add(fullscreenItem);
        menu.getItems().add(exitFullscreenItem);
        menuBar.getMenus().add(menu);

        fileChooser = new FileChooser();

        player = new Player();
        player.setTop(menuBar);

        openItem.setOnAction(event -> {
            if (player.player != null) {
                player.player.pause();
            }
            File file = fileChooser.showOpenDialog(stage);

            if (file != null) {
                try {
                    player.loadMedia(file.toURI().toURL().toExternalForm());
                } catch (MalformedURLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        fullscreenItem.setOnAction(e -> toggleFullscreen(stage));
        exitFullscreenItem.setOnAction(e -> toggleFullscreen(stage));

        Scene scene = new Scene(player, 1280, 720, BLACK);
        stage.setScene(scene);

        stage.addEventHandler(FullscreenRequestEvent.FULLSCREEN_REQUEST, event -> toggleFullscreen(stage));
        stage.fullScreenProperty().addListener((obs, wasFullScreen, isNowFullScreen) ->
                updateFullscreenMenuItems(isNowFullScreen));

        stage.show();
    }

    private void toggleFullscreen(Stage stage) {
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void updateFullscreenMenuItems(boolean isFullScreen) {
        fullscreenItem.setVisible(!isFullScreen);
        exitFullscreenItem.setVisible(isFullScreen);
    }

    public static void main(String[] args) {
        launch(args);
    }
}