package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import dev.eclipse.gui.hud.HUDManager;
import dev.eclipse.util.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class NotificationElement extends HUDElement {

    private static final int ACCENT = 0xFF8B5CF6;
    private static final int MAX_VISIBLE = 5;
    private static final int MAX_NOTIFICATIONS = 50;
    private static final long DISPLAY_TIME_MS = 3000;
    private static final int TOAST_HEIGHT = 24;

    private final List<Notification> notifications = new ArrayList<>();

    public NotificationElement() {
        super("Notifications", 10000, 10000);
    }

    public static void addNotification(String message) {
        HUDManager manager = HUDManager.getInstance();
        NotificationElement element = manager.getElement(NotificationElement.class);
        if (element != null) {
            element.notifications.add(new Notification(message));
            while (element.notifications.size() > MAX_NOTIFICATIONS) {
                element.notifications.remove(0);
            }
            element.cleanupExpired(System.currentTimeMillis());
        }
    }

    private void cleanupExpired(long now) {
        notifications.removeIf(n -> {
            long age = now - n.timestamp;
            return age > DISPLAY_TIME_MS + 600 && n.slideAnimation < 0.01;
        });
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        long now = System.currentTimeMillis();

        cleanupExpired(now);

        for (Notification n : notifications) {
            long age = now - n.timestamp;
            double target = age < DISPLAY_TIME_MS ? 1.0 : 0.0;
            n.slideAnimation = Animation.animate(n, n.slideAnimation, target, 10.0);
        }

        int count = Math.min(notifications.size(), MAX_VISIBLE);
        if (count == 0) {
            this.width = 0;
            this.height = 0;
            return;
        }

        int baseY = screenHeight - 40;
        int maxToastWidth = 200;

        for (int i = 0; i < count; i++) {
            Notification n = notifications.get(notifications.size() - count + i);
            int toastWidth = Math.max(mc.font.width(n.message) + 16, 120);
            maxToastWidth = Math.max(maxToastWidth, toastWidth);
        }

        this.width = maxToastWidth;
        this.height = count * (TOAST_HEIGHT + 2);
        setX(screenWidth - width - 4);
        setY(baseY - height);

        for (int i = 0; i < count; i++) {
            Notification n = notifications.get(notifications.size() - count + i);
            int toastWidth = Math.max(mc.font.width(n.message) + 16, 120);

            int drawX = (int) (screenWidth - toastWidth * n.slideAnimation);
            int drawY = baseY - (count - i) * (TOAST_HEIGHT + 2);

            graphics.fill(drawX, drawY, screenWidth, drawY + TOAST_HEIGHT, 0xE0181818);
            graphics.fill(drawX, drawY, drawX + 3, drawY + TOAST_HEIGHT, ACCENT);
            graphics.drawString(mc.font, n.message,
                    drawX + 8, drawY + (TOAST_HEIGHT - mc.font.lineHeight) / 2,
                    0xFFFFFFFF);
        }
    }

    public static class Notification {
        public final String message;
        public final long timestamp;
        public double slideAnimation;

        public Notification(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }
}
