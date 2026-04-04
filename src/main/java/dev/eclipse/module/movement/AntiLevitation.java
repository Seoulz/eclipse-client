package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.world.effect.MobEffects;

public final class AntiLevitation extends Module {

    public AntiLevitation() {
        super("AntiLevitation", "Removes levitation (e.g. shulkers)", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        PlayerUtil.player().removeEffect(MobEffects.LEVITATION);
    }
}
