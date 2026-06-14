package org.example;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import static javafx.scene.media.MediaPlayer.Status.*;
import static javafx.scene.media.MediaPlayer.Status.PLAYING;

public class MediaBar extends HBox {
    Slider timeSlider = new Slider();
    Slider volumeSlider = new Slider();
    Button playButton = new Button("||");
    Button fullscreenButton = new Button("⛶");
    Label volumeLabel = new Label("Volume:");
    MediaPlayer player;

    ChangeListener<Duration> timeListener;
    ChangeListener<Number> timeSliderListener;
    ChangeListener<Number> volumeListener;

    public MediaBar(MediaPlayer mediaPlayer) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(5, 10, 5, 10));

        volumeSlider.setPrefWidth(70);
        volumeSlider.setMinWidth(30);
        volumeSlider.setValue(100);

        HBox.setHgrow(timeSlider, Priority.ALWAYS);
        playButton.setPrefWidth(30);
        fullscreenButton.setPrefWidth(30);
        fullscreenButton.setOnAction(e -> {
            fireEvent(new FullscreenRequestEvent());
        });

        getChildren().addAll(playButton, timeSlider, volumeLabel, volumeSlider, fullscreenButton);

        initListeners();

        updatePlayer(mediaPlayer);
    }

    public void initListeners() {
        timeListener = (observable, oldValue, newValue) -> {
            if (player != null && player.getMedia() != null && player.getTotalDuration() != null) {
                timeSlider.setValue(player.getCurrentTime().toMillis() / player.getTotalDuration().toMillis() * 100.0);
            }
        };

        timeSliderListener = (observable, oldValue, newValue) -> {
            if (timeSlider.isPressed() && player != null && player.getMedia() != null) {
                player.seek(player.getMedia().getDuration().multiply(timeSlider.getValue() / 100));
            }
        };

        volumeListener = (observable, oldValue, newValue) -> {
            if (volumeSlider.isPressed() && player != null) {
                player.setVolume(newValue.doubleValue() / 100.0);
            }
        };
    }


    public void updatePlayer(MediaPlayer newPlayer) {
        if (player != null) {
            player.currentTimeProperty().removeListener(timeListener);
            timeSlider.valueProperty().removeListener(timeSliderListener);
            volumeSlider.valueProperty().removeListener(volumeListener);
        }

        this.player = newPlayer;

        timeSlider.setValue(0);
        playButton.setText("||");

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
                        playButton.setText(">");
                    }
                } else if (status == HALTED || status == STOPPED || status == PAUSED) {
                    player.play();
                    playButton.setText("||");
                }
            });
        } else {
            playButton.setOnAction(e -> {});
        }
    }
}
