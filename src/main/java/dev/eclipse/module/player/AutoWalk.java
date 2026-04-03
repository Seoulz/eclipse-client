package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;

public class AutoWalk extends Module {

    public AutoWalk() {
        super("AutoWalk", "Automatically walks forward", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        if (PlayerUtil.isInGame()) {
            PlayerUtil.mc().options.keyUp.setDown(false);
        }
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        PlayerUtil.mc().options.keyUp.setDown(true);
    }
}
