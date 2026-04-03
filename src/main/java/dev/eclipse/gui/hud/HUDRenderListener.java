package dev.eclipse.gui.hud;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render2DEvent;

public class HUDRenderListener {

    @EventHandler
    public void onRender2D(Render2DEvent event) {
        HUDManager.getInstance().render(event.drawContext, event.tickDelta);
    }
}
