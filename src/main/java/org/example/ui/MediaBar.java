package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import org.example.ui.controls.PlaybackControls;
import org.example.ui.controls.TimeControls;
import org.example.ui.controls.VolumeControls;

public class MediaBar extends VBox {
    private static final Duration SKIP_TIME = Duration.seconds(15);

    private final TimeControls timeControls = new TimeControls();
    private final PlaybackControls playbackControls = new PlaybackControls();
    private final VolumeControls volumeControls = new VolumeControls();

    private MediaPlayer mediaPlayer;

    public MediaBar(MediaPlayer mediaPlayer) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(5, 10, 10, 10));
        setSpacing(10);

        playbackControls.setOnForward(() -> seekBy(SKIP_TIME));
        playbackControls.setOnBackward(() -> seekBy(SKIP_TIME.negate()));

        StackPane controlsRow = new StackPane();
        StackPane.setAlignment(playbackControls, Pos.CENTER);
        StackPane.setAlignment(volumeControls, Pos.CENTER_RIGHT);
        controlsRow.getChildren().addAll(playbackControls, volumeControls);

        getChildren().addAll(timeControls, controlsRow);

        updatePlayer(mediaPlayer);
    }

    private void seekBy(Duration delta) {
        if (mediaPlayer != null) {
            mediaPlayer.seek(mediaPlayer.getCurrentTime().add(delta));
        }
    }

    public void updatePlayer(MediaPlayer newPlayer) {
        if (mediaPlayer != null) {
            mediaPlayer.currentTimeProperty().removeListener(timeControls.getTimeListener());
        }
        mediaPlayer = newPlayer;
        timeControls.reset();

        if (newPlayer != null) {
            timeControls.bindTo(newPlayer);
            playbackControls.bindTo(newPlayer);
            volumeControls.bindTo(newPlayer);
        }
    }

    public void setFullscreen(boolean isFullscreen) {
        volumeControls.setFullscreen(isFullscreen);
    }
}