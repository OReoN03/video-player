package org.example;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

public class Player extends BorderPane {
    Media media;
    MediaPlayer player;
    MediaView mediaView;
    Pane mPane;
    MediaBar bar;

    public Player() {
        mPane = new Pane();
        setCenter(mPane);
        bar = new MediaBar(null);
        setBottom(bar);
        setStyle("-fx-background-color: #bfc2c7");

        mPane.widthProperty().addListener((obs, oldVal, newVal) -> centerMediaView());
        mPane.heightProperty().addListener((obs, oldVal, newVal) -> centerMediaView());
    }

    public Player(String fileName) {
        this();
        if (fileName != null && !fileName.isEmpty()) {
            loadMedia(fileName);
        }
    }

    public void loadMedia(String fileName) {
        if (player != null) {
            player.stop();
            player.dispose();
        }

        media = new Media(fileName);
        player = new MediaPlayer(media);
        mediaView = new MediaView(player);

        mediaView.fitWidthProperty().bind(mPane.widthProperty());
        mediaView.fitHeightProperty().bind(mPane.heightProperty());

        mPane.getChildren().clear();
        mPane.getChildren().add(mediaView);

        bar.updatePlayer(player);

        player.play();
    }

    // TODO center when start
    private void centerMediaView() {
        if (mediaView != null) {
            mediaView.setX((mPane.getWidth() - mediaView.getBoundsInLocal().getWidth()) / 2);
            mediaView.setY((mPane.getHeight() - mediaView.getBoundsInLocal().getHeight()) / 2);
        }
    }
}
