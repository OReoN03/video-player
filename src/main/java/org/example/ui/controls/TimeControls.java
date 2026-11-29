package org.example.ui.controls;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class TimeControls extends HBox {
    private final Slider timeSlider = new Slider();
    private final Label timeLabel = new Label("00:00:00 / 00:00:00");

    private MediaPlayer mediaPlayer;

    private final ChangeListener<Duration> timeListener = (obs, old, now) -> updateTime(now);
    private final ChangeListener<Number> sliderListener = (obs, old, val) -> {
        if (timeSlider.isPressed() && mediaPlayer != null) {
            mediaPlayer.seek(mediaPlayer.getTotalDuration().multiply(val.doubleValue() / 100.0));
        }
    };

    public TimeControls() {
        setSpacing(10);
        setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(timeSlider, Priority.ALWAYS);
        getChildren().addAll(timeSlider, timeLabel);
        timeSlider.valueProperty().addListener(sliderListener);
    }

    public void bindTo(MediaPlayer player) {
        this.mediaPlayer = player;
        player.currentTimeProperty().addListener(timeListener);
    }

    public ChangeListener<Duration> getTimeListener() { return timeListener; }

    public void reset() { timeSlider.setValue(0); }

    private void updateTime(Duration now) {
        if (mediaPlayer == null || mediaPlayer.getTotalDuration() == null) return;
        double progress = now.toMillis() / mediaPlayer.getTotalDuration().toMillis();
        timeSlider.setValue(progress * 100);
        timeLabel.setText(formatDuration(now) + " / " + formatDuration(mediaPlayer.getTotalDuration()));
    }

    private String formatDuration(Duration d) {
        if (d == null) return "00:00:00";
        long totalSeconds = (long) d.toSeconds();
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
