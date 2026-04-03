package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.mixin.accessor.IMultiPlayerGameModeAccessor;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;

public class FastBreak extends Module {

    public enum Mode { NORMAL, INSTANT }

    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "Break speed mode", Mode.NORMAL, Mode.class));

    public FastBreak() {
        super("FastBreak", "Speeds up block mining", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        if (mc.gameMode == null) return;

        IMultiPlayerGameModeAccessor accessor = (IMultiPlayerGameModeAccessor) mc.gameMode;

        switch (mode.get()) {
            case NORMAL -> accessor.eclipse$setDestroyDelay(0);
            case INSTANT -> {
                accessor.eclipse$setDestroyDelay(0);
                if (mc.gameMode.isDestroying()) {
                    accessor.eclipse$setDestroyProgress(1.0f);
                }
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
