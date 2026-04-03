package dev.eclipse.util;

import dev.eclipse.gui.hud.elements.NotificationElement;

public final class NotificationHelper {

    private NotificationHelper() {}

    public static void notify(String message) {
        NotificationElement.addNotification(message);
    }
}
