package org.example.ui.controls;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaPlayer;
import org.example.event.FullscreenRequestEvent;

public class VolumeControls extends HBox {
    private static final String SPEAKER_ON_SYMBOL = "🔊";
    private static final String SPEAKER_OFF_SYMBOL = "\uD83D\uDD07"; // 🔇

    private static final double BUTTON_WIDTH = 35;
    private static final String BUTTON_STYLE = "-fx-font-size: 20px; -fx-padding: 0;";

    private static final double DEFAULT_VOLUME = 100;
    private static final double SLIDER_PREF_WIDTH = 70;
    private static final double SLIDER_MIN_WIDTH = 30;

    private final Button volumeButton = createButton(SPEAKER_ON_SYMBOL);
    private final Button fullscreenButton = createButton("⛶");
    private final Slider volumeSlider = new Slider(0, DEFAULT_VOLUME, DEFAULT_VOLUME);

    private final Tooltip muteTooltip = new Tooltip("Mute");
    private final Tooltip unmuteTooltip = new Tooltip("Unmute");
    private final Tooltip fullscreenTooltip = new Tooltip("Full screen");
    private final Tooltip exitFullscreenTooltip = new Tooltip("Exit full screen");

    private MediaPlayer mediaPlayer;

    public VolumeControls() {
        setSpacing(10);
        setAlignment(Pos.CENTER_RIGHT);

        volumeButton.setTooltip(muteTooltip);
        volumeButton.setOnAction(e -> toggleMute());

        volumeSlider.setPrefWidth(SLIDER_PREF_WIDTH);
        volumeSlider.setMinWidth(SLIDER_MIN_WIDTH);
        volumeSlider.valueProperty().addListener((obs, old, value) -> {
            if (volumeSlider.isPressed() && mediaPlayer != null) {
                mediaPlayer.setVolume(value.doubleValue() / 100.0);
            }
        });

        fullscreenButton.setTooltip(fullscreenTooltip);
        fullscreenButton.setOnAction(e -> fireEvent(new FullscreenRequestEvent()));

        getChildren().addAll(volumeButton, volumeSlider, fullscreenButton);
    }

    private static Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(BUTTON_WIDTH);
        button.setStyle(BUTTON_STYLE);
        return button;
    }

    public void bindTo(MediaPlayer player) {
        this.mediaPlayer = player;
        if (player != null) {
            player.muteProperty().addListener((obs, old, muted) -> syncMuteButton(muted));
            syncMuteButton(player.isMute());
        }
    }

    public void setFullscreen(boolean isFullscreen) {
        fullscreenButton.setTooltip(isFullscreen ? exitFullscreenTooltip : fullscreenTooltip);
    }

    private void toggleMute() {
        if (mediaPlayer == null) return;
        mediaPlayer.setMute(!mediaPlayer.isMute());
    }

    private void syncMuteButton(boolean muted) {
        volumeButton.setText(muted ? SPEAKER_OFF_SYMBOL : SPEAKER_ON_SYMBOL);
        volumeButton.setTooltip(muted ? unmuteTooltip : muteTooltip);
    }
}
