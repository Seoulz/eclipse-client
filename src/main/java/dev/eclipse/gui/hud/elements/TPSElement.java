package dev.eclipse.gui.hud.elements;

import dev.eclipse.EclipseClient;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class TPSElement extends HUDElement {

    private static final int SAMPLE_SIZE = 20;

    private long lastPacketTime = -1;
    private final long[] tickTimes = new long[SAMPLE_SIZE];
    private int tickIndex;
    private double tps = 20.0;

    public TPSElement() {
        super("TPS", 4, 36);
        EclipseClient.getInstance().getEventBus().subscribe(this);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST) return;

        long now = System.nanoTime();
        if (lastPacketTime != -1) {
            tickTimes[tickIndex % SAMPLE_SIZE] = now - lastPacketTime;
            tickIndex++;
        }
        lastPacketTime = now;

        if (tickIndex >= SAMPLE_SIZE) {
            long total = 0;
            for (long t : tickTimes) total += t;
            double avgMs = (total / (double) SAMPLE_SIZE) / 1_000_000.0;
            tps = Math.min(20.0, 1000.0 / avgMs);
        }
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();

        int color;
        if (tps > 18.0) color = 0xFF55FF55;
        else if (tps >= 15.0) color = 0xFFFFFF55;
        else color = 0xFFFF5555;

        String text = String.format("TPS: %.1f", tps);
        int x = (int) getX();
        int y = (int) getY();

        graphics.drawString(mc.font, text, x, y, color);

        this.width = mc.font.width(text);
        this.height = mc.font.lineHeight;
    }
}
