package dev.eclipse.event.events;

import dev.eclipse.event.Event;

public class KeyEvent extends Event {

    public final int key;
    public final int scancode;
    public final int action;

    public KeyEvent(int key, int scancode, int action) {
        this.key = key;
        this.scancode = scancode;
        this.action = action;
    }
}
