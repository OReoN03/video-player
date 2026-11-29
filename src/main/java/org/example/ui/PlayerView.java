package org.example.ui;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

public class PlayerView extends BorderPane {

    private final Pane mediaPane = new Pane();
    private final MediaBar mediaBar = new MediaBar(null);

    private Media media;
    private MediaPlayer mediaPlayer;
    private MediaView mediaView;

    public PlayerView() {
        mediaPane.setStyle("-fx-background-color: #bfc2c7;");
        setCenter(mediaPane);
        setBottom(mediaBar);
        setStyle("-fx-background-color: #bfc2c7;");

        mediaPane.widthProperty().addListener((obs, old, w) -> centerMediaView());
        mediaPane.heightProperty().addListener((obs, old, h) -> centerMediaView());
    }

    public PlayerView(String fileName) {
        this();
        loadMedia(fileName);
    }

    public void loadMedia(String uri) {
        releaseCurrentMedia();

        media = new Media(uri);
        mediaPlayer = new MediaPlayer(media);
        mediaView = new MediaView(mediaPlayer);
        mediaView.setPreserveRatio(true);
        mediaView.setSmooth(true);

        media.setOnError(() -> System.err.println("Media error: " + media.getError()));

        mediaPlayer.setOnReady(this::centerMediaView);

        mediaPane.getChildren().setAll(mediaView);

        mediaBar.updatePlayer(mediaPlayer);
        mediaPlayer.play();
    }

    private void releaseCurrentMedia() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        media = null;
        mediaView = null;
        mediaPane.getChildren().clear();
    }

    private void centerMediaView() {
        if (mediaView == null || media == null) return;

        double mediaWidth = media.getWidth();
        double mediaHeight = media.getHeight();
        if (mediaWidth <= 0 || mediaHeight <= 0) return;

        double paneWidth = mediaPane.getWidth();
        double paneHeight = mediaPane.getHeight();
        if (paneWidth <= 0 || paneHeight <= 0) return;

        double mediaRatio = mediaWidth / mediaHeight;
        double paneRatio = paneWidth / paneHeight;

        double fitWidth;
        double fitHeight;
        if (paneRatio > mediaRatio) {
            fitHeight = paneHeight;
            fitWidth = fitHeight * mediaRatio;
        } else {
            fitWidth = paneWidth;
            fitHeight = fitWidth / mediaRatio;
        }

        mediaView.setFitWidth(fitWidth);
        mediaView.setFitHeight(fitHeight);

        mediaView.setLayoutX((paneWidth - fitWidth) / 2);
        mediaView.setLayoutY((paneHeight - fitHeight) / 2);
    }

    public boolean hasMedia() {
        return mediaPlayer != null;
    }

    public void pause() {
        if (mediaPlayer != null) mediaPlayer.pause();
    }

    public void play() {
        if (mediaPlayer != null) mediaPlayer.play();
    }

    public void setFullscreen(boolean isFullscreen) {
        mediaBar.setFullscreen(isFullscreen);
    }
}