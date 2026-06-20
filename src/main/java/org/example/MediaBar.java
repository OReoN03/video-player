package org.example;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import static javafx.scene.media.MediaPlayer.Status.*;
import static javafx.scene.media.MediaPlayer.Status.PLAYING;

public class MediaBar extends VBox {
    private static final Duration SKIP_TIME_VALUE = Duration.seconds(15);
    private static final String MUTE_SPEAKER_SYMBOL = "\uD83D\uDD07";

    private Slider timeSlider;
    private Slider volumeSlider;
    private Button playButton;
    private Button fullscreenButton;
    private Button volumeButton;
    private Label timeLabel;

    private HBox volumeBox;
    private HBox controlsBox;
    private HBox timeInfoBox;

    MediaPlayer player;

    private ChangeListener<Duration> timeListener;
    private ChangeListener<Number> timeSliderListener;
    private ChangeListener<Number> volumeListener;

    private boolean isFullscreen = false;

    public MediaBar(MediaPlayer mediaPlayer) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(5, 10, 5, 10));
        setSpacing(10);

        initTimeBox();
        initVolumeBox();
        initControlsBox();

        controlsBox.getChildren().add(volumeBox);
        getChildren().addAll(timeInfoBox, controlsBox);

        initListeners();

        updatePlayer(mediaPlayer);
    }

    private void initTimeBox() {
        timeSlider = new Slider();
        HBox.setHgrow(timeSlider, Priority.ALWAYS);

        timeLabel = new Label("00:00:00 / 00:00:00");

        timeInfoBox = new HBox(10);
        timeInfoBox.setAlignment(Pos.TOP_LEFT);
        timeInfoBox.getChildren().addAll(timeSlider, timeLabel);
    }

    private void initControlsBox() {
        Tooltip playTooltip = new Tooltip("Play");
        Tooltip pauseTooltip = new Tooltip("Pause");

        playButton = new Button("⏸");
        playButton.setPrefWidth(35);
        playButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        playButton.setTooltip(pauseTooltip);
        playButton.setOnAction(e -> {
            if (player != null) {
                MediaPlayer.Status status = player.getStatus();
                if (status == PLAYING) {
                    if (player.getCurrentTime().greaterThanOrEqualTo(player.getTotalDuration())) {
                        player.seek(player.getStartTime());
                        player.play();
                    } else {
                        player.pause();
                        playButton.setText("▶");
                        playButton.setTooltip(playTooltip);
                    }
                } else if (status == HALTED || status == STOPPED || status == PAUSED) {
                    player.play();
                    playButton.setText("⏸");
                    playButton.setTooltip(pauseTooltip);
                }
            }
        });

        Tooltip forwardTooltip = new Tooltip("Forward");
        Button forwardButton = new Button("⏩");
        forwardButton.setPrefWidth(35);
        forwardButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        forwardButton.setTooltip(forwardTooltip);
        forwardButton.setOnAction(e -> {
            if (player != null) {
                player.seek(player.getCurrentTime().add(SKIP_TIME_VALUE));
            }
        });

        Tooltip backwardTooltip = new Tooltip("Backward");
        Button backwardButton = new Button("⏪");
        backwardButton.setPrefWidth(35);
        backwardButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        backwardButton.setTooltip(backwardTooltip);
        backwardButton.setOnAction(e -> {
            if (player != null) {
                player.seek(player.getCurrentTime().subtract(SKIP_TIME_VALUE));
            }
        });

        HBox playControlsContainer = new HBox(10);
        playControlsContainer.setAlignment(Pos.CENTER);
        playControlsContainer.getChildren().addAll(backwardButton, playButton, forwardButton);

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        controlsBox = new HBox(15);
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.setStyle("-fx-padding: 0 0 5 0;");
        controlsBox.getChildren().addAll(leftSpacer, playControlsContainer, rightSpacer);
    }

    private void initVolumeBox() {
        Tooltip muteTooltip = new Tooltip("Mute");
        Tooltip unmuteTooltip = new Tooltip("Unmute");
        volumeButton = new Button("🔊");
        volumeButton.setPrefWidth(35);
        volumeButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        volumeButton.setTooltip(muteTooltip);
        volumeButton.setOnAction(e -> {
            if (player != null) {
                if (player.isMute()) {
                    player.muteProperty().setValue(false);
                    volumeButton.setText("🔊");
                    volumeButton.setTooltip(muteTooltip);
                } else {
                    player.muteProperty().setValue(true);
                    volumeButton.setText(MUTE_SPEAKER_SYMBOL);
                    volumeButton.setTooltip(unmuteTooltip);
                }
            }
        });

        volumeSlider = new Slider();
        volumeSlider.setPrefWidth(70);
        volumeSlider.setMinWidth(30);
        volumeSlider.setValue(100);

        Tooltip fullscreenTooltip = new Tooltip("Full screen");
        Tooltip exitFullscreenTooltip = new Tooltip("Exit full screen");
        fullscreenButton = new Button("⛶");
        fullscreenButton.setPrefWidth(35);
        fullscreenButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        fullscreenButton.setTooltip(fullscreenTooltip);
        fullscreenButton.setOnAction(e -> {
            fireEvent(new FullscreenRequestEvent());
            if (isFullscreen) {
                isFullscreen = false;
                fullscreenButton.setTooltip(fullscreenTooltip);
            } else {
                isFullscreen = true;
                fullscreenButton.setTooltip(exitFullscreenTooltip);
            }
        });

        volumeBox = new HBox(10);
        volumeBox.setAlignment(Pos.CENTER_RIGHT);
        volumeBox.getChildren().addAll(volumeButton, volumeSlider, fullscreenButton);
    }

    private void initListeners() {
        timeListener = (observable, oldValue, newValue) -> {
            if (player != null && player.getMedia() != null && player.getTotalDuration() != null) {
                double progress = newValue.toMillis() / player.getTotalDuration().toMillis();
                timeSlider.setValue(progress * 100);

                String currentTime = formatDuration(newValue);
                String totalTime = formatDuration(player.getTotalDuration());
                timeLabel.setText(currentTime + " / " + totalTime);
            }
        };

        timeSliderListener = (observable, oldValue, newValue) -> {
            if (timeSlider.isPressed() && player != null && player.getMedia() != null) {
                double duration = player.getTotalDuration().toMillis();
                player.seek(Duration.millis(duration * (newValue.doubleValue() / 100.0)));
            }
        };

        volumeListener = (observable, oldValue, newValue) -> {
            if (volumeSlider.isPressed() && player != null) {
                player.setVolume(newValue.doubleValue() / 100.0);
            }
        };
    }

    private String formatDuration(Duration duration) {
        if (duration == null) return "00:00:00";
        int hours = (int) duration.toHours();
        int minutes = (int) duration.toMinutes();
        int seconds = (int) duration.toSeconds() % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public void updatePlayer(MediaPlayer newPlayer) {
        if (player != null) {
            player.currentTimeProperty().removeListener(timeListener);
            timeSlider.valueProperty().removeListener(timeSliderListener);
            volumeSlider.valueProperty().removeListener(volumeListener);
        }

        this.player = newPlayer;

        timeSlider.setValue(0);

        if (newPlayer != null) {
            newPlayer.currentTimeProperty().addListener(timeListener);
            timeSlider.valueProperty().addListener(timeSliderListener);
            volumeSlider.valueProperty().addListener(volumeListener);
        }
    }
}
