package org.example.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.example.ui.controls.WindowControls;

public class TitleBar extends BorderPane {
    private static final String BACKGROUND_STYLE = "-fx-background-color: #bfc2c7;";
    private static final String TITLE_STYLE = "-fx-text-fill: #333333; -fx-font-size: 13px;";
    private static final double HEIGHT = 32;

    private final Label titleLabel = new Label("Media Player");
    private final WindowControls windowControls = new WindowControls();

    private Stage stage;
    private double dragOffsetX;
    private double dragOffsetY;

    public TitleBar() {
        setPrefHeight(HEIGHT);
        setStyle(BACKGROUND_STYLE);
        setPadding(new Insets(0, 0, 0, 10));

        titleLabel.setStyle(TITLE_STYLE);

        setLeft(titleLabel);
        setRight(windowControls);
        BorderPane.setAlignment(titleLabel, Pos.CENTER_LEFT);
        BorderPane.setAlignment(windowControls, Pos.CENTER_RIGHT);

        installDragHandlers();
    }

    public void bindTo(Stage stage) {
        this.stage = stage;
        windowControls.bindTo(stage);
    }

    private void installDragHandlers() {
        setOnMousePressed(e -> {
            if (stage == null) return;
            dragOffsetX = e.getScreenX() - stage.getX();
            dragOffsetY = e.getScreenY() - stage.getY();
        });

        setOnMouseDragged(e -> {
            if (stage == null) return;
            if (stage.isFullScreen() || stage.isMaximized()) return;
            stage.setX(e.getScreenX() - dragOffsetX);
            stage.setY(e.getScreenY() - dragOffsetY);
        });

        setOnMouseClicked(e -> {
            if (stage == null) return;
            if (e.getClickCount() == 2) {
                stage.setMaximized(!stage.isMaximized());
            }
        });
    }
}