package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.mixin.accessor.IMinecraftAccessor;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;

public class FastPlace extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Placement delay in ticks", 0, 0, 4));

    public FastPlace() {
        super("FastPlace", "Reduces block placement delay", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        ((IMinecraftAccessor) mc).eclipse$setRightClickDelay(delay.get());
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(delay.get());
    }
}
