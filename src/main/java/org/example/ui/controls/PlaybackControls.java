package org.example.ui.controls;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaPlayer;

import static javafx.scene.media.MediaPlayer.Status.HALTED;
import static javafx.scene.media.MediaPlayer.Status.PAUSED;
import static javafx.scene.media.MediaPlayer.Status.PLAYING;
import static javafx.scene.media.MediaPlayer.Status.STOPPED;

public class PlaybackControls extends HBox {
    private static final String PLAY_SYMBOL  = "▶";
    private static final String PAUSE_SYMBOL = "⏸";
    private static final String FORWARD_SYMBOL  = "⏩";
    private static final String BACKWARD_SYMBOL = "⏪";

    private static final double BUTTON_WIDTH = 35;
    private static final String BUTTON_STYLE = "-fx-font-size: 20px; -fx-padding: 0;";

    private final Button playButton = createButton(PAUSE_SYMBOL);
    private final Button forwardButton = createButton(FORWARD_SYMBOL);
    private final Button backwardButton = createButton(BACKWARD_SYMBOL);

    private final Tooltip playTooltip  = new Tooltip("Play");
    private final Tooltip pauseTooltip = new Tooltip("Pause");

    private MediaPlayer mediaPlayer;
    private Runnable onForward  = () -> {};
    private Runnable onBackward = () -> {};

    public PlaybackControls() {
        setSpacing(10);
        setAlignment(Pos.CENTER);

        playButton.setTooltip(pauseTooltip);
        forwardButton.setTooltip(new Tooltip("Forward"));
        backwardButton.setTooltip(new Tooltip("Backward"));

        playButton.setOnAction(e -> togglePlayPause());
        forwardButton.setOnAction(e -> onForward.run());
        backwardButton.setOnAction(e -> onBackward.run());

        getChildren().addAll(backwardButton, playButton, forwardButton);
    }

    private static Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(BUTTON_WIDTH);
        button.setStyle(BUTTON_STYLE);
        return button;
    }

    public void setOnForward(Runnable action)  { this.onForward = action; }
    public void setOnBackward(Runnable action) { this.onBackward = action; }

    public void bindTo(MediaPlayer player) {
        this.mediaPlayer = player;
        if (player != null) {
            player.statusProperty().addListener((obs, old, status) -> syncPlayButton(status));
            syncPlayButton(player.getStatus());
        }
    }

    private void syncPlayButton(MediaPlayer.Status status) {
        boolean playing = status == PLAYING;
        playButton.setText(playing ? PAUSE_SYMBOL : PLAY_SYMBOL);
        playButton.setTooltip(playing ? pauseTooltip : playTooltip);
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) return;

        MediaPlayer.Status status = mediaPlayer.getStatus();
        if (status == PLAYING) {
            if (mediaPlayer.getCurrentTime().greaterThanOrEqualTo(mediaPlayer.getTotalDuration())) {
                mediaPlayer.seek(mediaPlayer.getStartTime());
                mediaPlayer.play();
            } else {
                mediaPlayer.pause();
            }
        } else if (status == HALTED || status == STOPPED || status == PAUSED) {
            mediaPlayer.play();
        }
    }
}
