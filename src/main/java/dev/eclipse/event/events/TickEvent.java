package dev.eclipse.event.events;

import dev.eclipse.event.Event;

public class TickEvent extends Event {

    public enum Stage {
        PRE,
        POST
    }

    public final Stage stage;

    public TickEvent(Stage stage) {
        this.stage = stage;
    }
}
