package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;

public final class Step extends Module {

    private static final float DEFAULT_STEP_HEIGHT = 0.6f;

    private final FloatSetting height = addSetting(
            new FloatSetting("Height", "Maximum step-up height in blocks", 1.0f, 0.5f, 2.5f));

    public Step() {
        super("Step", "Step up blocks instantly", Category.MOVEMENT, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) return;
        PlayerUtil.player().maxUpStep = height.get();
    }

    @Override
    protected void onDisable() {
        if (!PlayerUtil.isInGame()) return;
        PlayerUtil.player().maxUpStep = DEFAULT_STEP_HEIGHT;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        PlayerUtil.player().maxUpStep = height.get();
    }
}
