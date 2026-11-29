package org.example.event;

import javafx.event.Event;
import javafx.event.EventType;

public class FullscreenRequestEvent extends Event {
    public static final EventType<FullscreenRequestEvent> FULLSCREEN_REQUEST =
            new EventType<>(Event.ANY, "FULLSCREEN_REQUEST");

    public FullscreenRequestEvent() {
        super(FULLSCREEN_REQUEST);
    }
}
