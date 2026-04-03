package dev.eclipse.event.events;

import dev.eclipse.event.Event;
import net.minecraft.client.gui.GuiGraphics;

public class Render2DEvent extends Event {

    public final GuiGraphics drawContext;
    public final float tickDelta;

    public Render2DEvent(GuiGraphics drawContext, float tickDelta) {
        this.drawContext = drawContext;
        this.tickDelta = tickDelta;
    }
}
