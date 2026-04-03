package dev.eclipse.event.events;

import dev.eclipse.event.Event;

public class MovementEvent extends Event {

    public enum Type {
        PRE,
        POST
    }

    public final Type type;

    public MovementEvent(Type type) {
        this.type = type;
    }
}
