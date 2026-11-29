package org.example.ui.controls;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class WindowControls extends HBox {
    private static final double BUTTON_WIDTH  = 46;
    private static final double BUTTON_HEIGHT = 30;
    private static final String BASE_STYLE = "-fx-background-color: transparent; -fx-font-size: 14px; "
            + "-fx-text-fill: #333333; -fx-border-color: transparent;";
    private static final String HOVER_STYLE = "-fx-background-color: #a8abb0; -fx-font-size: 14px; "
            + "-fx-text-fill: #333333; -fx-border-color: transparent;";
    private static final String CLOSE_STYLE = "-fx-background-color: #f2515e; -fx-font-size: 14px; "
            + "-fx-text-fill: white; -fx-border-color: transparent;";
    private static final String CLOSE_HOVER_STYLE = "-fx-background-color: #e03e4b; -fx-font-size: 14px; "
            + "-fx-text-fill: white; -fx-border-color: transparent;";

    private final Button minimizeButton = createButton("—", BASE_STYLE, HOVER_STYLE);
    private final Button maximizeButton = createButton("☐", BASE_STYLE, HOVER_STYLE);
    private final Button closeButton = createButton("✕", CLOSE_STYLE, CLOSE_HOVER_STYLE);

    private Stage stage;

    public WindowControls() {
        setAlignment(Pos.CENTER_RIGHT);
        setSpacing(0);
        getChildren().addAll(minimizeButton, maximizeButton, closeButton);

        minimizeButton.setOnAction(e -> { if (stage != null) stage.setIconified(true); });
        maximizeButton.setOnAction(e -> { if (stage != null) stage.setMaximized(!stage.isMaximized()); });
        closeButton.setOnAction(e -> { if (stage != null) stage.close(); });
    }

    private static Button createButton(String text, String baseStyle, String hoverStyle) {
        Button button = new Button(text);
        button.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        button.setFocusTraversable(false);
        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
        return button;
    }

    public void bindTo(Stage stage) {
        this.stage = stage;
        if (stage == null) return;

        stage.maximizedProperty().addListener((obs, was, isNow) -> maximizeButton.setText(isNow ? "❐" : "☐"));
    }
}
