package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;

public final class Sprint extends Module {

    private final BoolSetting omnidirectional = addSetting(
            new BoolSetting("Omnidirectional", "Sprint in all directions, not just forward", false));

    public Sprint() {
        super("Sprint", "Automatically sprints when moving", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (player.input == null) return;

        float forward = player.input.forwardImpulse;
        float strafe = player.input.leftImpulse;
        boolean moving = forward != 0 || strafe != 0;

        if (!moving || player.isCrouching() || player.getFoodData().getFoodLevel() <= 6) return;

        if (omnidirectional.get()) {
            player.setSprinting(true);
        } else if (forward > 0) {
            player.setSprinting(true);
        }
    }

    @Override
    public String getDisplayInfo() {
        return omnidirectional.get() ? "Omni" : "Normal";
    }
}
