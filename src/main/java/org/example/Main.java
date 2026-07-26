package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

import static javafx.scene.paint.Color.BLACK;

public class Main extends Application {
    Player player;
    FileChooser fileChooser;

    @Override
    public void start(Stage stage) {
        Menu menuFile = new Menu("File");
        MenuBar menuBar = new MenuBar();
        MenuItem open = new MenuItem("Open");

        menuFile.getItems().add(open);
        menuBar.getMenus().add(menuFile);

        fileChooser = new FileChooser();

        player = new Player();
        player.setTop(menuBar);

        open.setOnAction(event -> {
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

        Scene scene = new Scene(player, 1280, 720, BLACK);
        stage.setScene(scene);
        //stage.setFullScreen(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}