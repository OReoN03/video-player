package org.example.ui.window;

import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class WindowResizer {
    private static final int RESIZE_MARGIN = 6;

    private enum Edge {NONE, N, S, E, W, NE, NW, SE, SW}

    private final Stage stage;
    private final Scene scene;

    private Edge currentEdge = Edge.NONE;

    private double startX;
    private double startY;
    private double startStageX;
    private double startStageY;
    private double startWidth;
    private double startHeight;

    public WindowResizer(Stage stage, Scene scene) {
        this.stage = stage;
        this.scene = scene;
    }

    public void install() {
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, this::onMouseMoved);
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, this::onMousePressed);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::onMouseDragged);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, this::onMouseReleased);
    }

    private Edge resolveEdge(double sceneX, double sceneY) {
        double w = scene.getWidth();
        double h = scene.getHeight();
        boolean left = sceneX < RESIZE_MARGIN;
        boolean right = sceneX > w - RESIZE_MARGIN;
        boolean top = sceneY < RESIZE_MARGIN;
        boolean bottom = sceneY > h - RESIZE_MARGIN;

        if (top && left) return Edge.NW;
        if (top && right) return Edge.NE;
        if (bottom && left) return Edge.SW;
        if (bottom && right) return Edge.SE;
        if (top) return Edge.N;
        if (bottom) return Edge.S;
        if (left) return Edge.W;
        if (right) return Edge.E;

        return Edge.NONE;
    }

    private static Cursor cursorFor(Edge edge) {
        return switch (edge) {
            case N, S -> Cursor.N_RESIZE;
            case E, W -> Cursor.E_RESIZE;
            case NE, SW -> Cursor.NE_RESIZE;
            case NW, SE -> Cursor.NW_RESIZE;
            default -> Cursor.DEFAULT;
        };
    }

    private void onMouseMoved(MouseEvent e) {
        if (currentEdge != Edge.NONE || e.isPrimaryButtonDown()) return;
        Edge edge = resolveEdge(e.getSceneX(), e.getSceneY());
        scene.setCursor(cursorFor(edge));
    }

    private void onMousePressed(MouseEvent e) {
        Edge edge = resolveEdge(e.getSceneX(), e.getSceneY());
        if (edge == Edge.NONE) return;

        currentEdge = edge;
        startX = e.getSceneX();
        startY = e.getSceneY();
        startStageX = stage.getX();
        startStageY = stage.getY();
        startWidth = stage.getWidth();
        startHeight = stage.getHeight();
        e.consume();
    }

    private void onMouseDragged(MouseEvent e) {
        if (currentEdge == Edge.NONE) return;

        double dx = e.getScreenX() - startX;
        double dy = e.getScreenY() - startY;

        double newX = startStageX;
        double newY = startStageY;
        double newW = startWidth;
        double newH = startHeight;

        switch (currentEdge) {
            case E  -> newW = startWidth + dx;
            case S  -> newH = startHeight + dy;
            case W  -> { newW = startWidth - dx; newX = startStageX + dx; }
            case N  -> { newH = startHeight - dy; newY = startStageY + dy; }
            case SE -> { newW = startWidth + dx; newH = startHeight + dy; }
            case SW -> { newW = startWidth - dx; newH = startHeight + dy; newX = startStageX + dx; }
            case NE -> { newW = startWidth + dx; newH = startHeight - dy; newY = startStageY + dy; }
            case NW -> { newW = startWidth - dx; newH = startHeight - dy; newX = startStageX + dx; newY = startStageY + dy; }
            default -> { }
        }

        double minW = stage.getMinWidth() > 0 ? stage.getMinWidth() : 320;
        double minH = stage.getMinHeight() > 0 ? stage.getMinHeight() : 200;

        if (newW < minW) {
            if (currentEdge == Edge.W || currentEdge == Edge.NW || currentEdge == Edge.SW) {
                newX = startStageX + (startWidth - minW);
            }
            newW = minW;
        }

        if (newH < minH) {
            if (currentEdge == Edge.N || currentEdge == Edge.NW || currentEdge == Edge.NE) {
                newY = startStageY + (startHeight - minH);
            }
            newH = minH;
        }

        stage.setX(newX);
        stage.setY(newY);
        stage.setWidth(newW);
        stage.setHeight(newH);
        e.consume();
    }

    private void onMouseReleased(MouseEvent e) {
        if (currentEdge != Edge.NONE) {
            currentEdge = Edge.NONE;
            e.consume();
        }
    }
}
