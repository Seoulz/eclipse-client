package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class NoSlow extends Module {

    private final BoolSetting items = addSetting(
            new BoolSetting("Items", "Remove item use slowdown", true));
    private final BoolSetting webs = addSetting(
            new BoolSetting("Webs", "Remove cobweb slowdown", false));

    public NoSlow() {
        super("NoSlow", "Removes movement slowdowns", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();

        if (items.get() && player.isUsingItem() && player.input != null) {
            player.input.forwardImpulse /= 0.2f;
            player.input.leftImpulse /= 0.2f;

            player.input.forwardImpulse = clampInput(player.input.forwardImpulse);
            player.input.leftImpulse = clampInput(player.input.leftImpulse);
        }

        if (webs.get()) {
            BlockPos pos = player.blockPosition();
            if (mc.level.getBlockState(pos).is(Blocks.COBWEB)) {
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x * 5.0, motion.y, motion.z * 5.0);
            }
        }
    }

    private static float clampInput(float value) {
        return Math.max(-1.0f, Math.min(1.0f, value));
    }
}
