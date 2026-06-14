package org.example;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import static javafx.scene.media.MediaPlayer.Status.*;
import static javafx.scene.media.MediaPlayer.Status.PLAYING;

public class MediaBar extends VBox {
    private Slider timeSlider;
    private Slider volumeSlider;
    private Button playButton;
    private Button fullscreenButton;
    private Button volumeButton;
    private Label timeLabel;

    private HBox controlsBox;
    private HBox timeInfoBox;

    MediaPlayer player;

    private ChangeListener<Duration> timeListener;
    private ChangeListener<Number> timeSliderListener;
    private ChangeListener<Number> volumeListener;

    public MediaBar(MediaPlayer mediaPlayer) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(5, 10, 5, 10));
        setSpacing(10);

        initTimeBox();
        initControlsBox();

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
        playButton = new Button("⏸");
        playButton.setPrefWidth(35);
        playButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");

        // move to the right of window
        volumeButton = new Button("🔊");
        volumeButton.setPrefWidth(35);
        volumeButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        volumeButton.setOnAction(e -> {
            if (player != null) {
                player.muteProperty().setValue(!player.isMute());
            }
        });

        volumeSlider = new Slider();
        volumeSlider.setPrefWidth(70);
        volumeSlider.setMinWidth(30);
        volumeSlider.setValue(100);

        fullscreenButton = new Button("⛶");
        fullscreenButton.setPrefWidth(35);
        fullscreenButton.setStyle("-fx-font-size: 20px; -fx-padding: 0;");
        fullscreenButton.setOnAction(e -> fireEvent(new FullscreenRequestEvent()));

        controlsBox = new HBox(15);
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.getChildren().addAll(playButton, volumeButton, volumeSlider, fullscreenButton);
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

            playButton.setOnAction(e -> {
                MediaPlayer.Status status = player.getStatus();
                if (status == PLAYING) {
                    if (player.getCurrentTime().greaterThanOrEqualTo(player.getTotalDuration())) {
                        player.seek(player.getStartTime());
                        player.play();
                    } else {
                        player.pause();
                        playButton.setText("▶");
                    }
                } else if (status == HALTED || status == STOPPED || status == PAUSED) {
                    player.play();
                    playButton.setText("⏸");
                }
            });
        } else {
            playButton.setOnAction(e -> {});
        }
    }
}
