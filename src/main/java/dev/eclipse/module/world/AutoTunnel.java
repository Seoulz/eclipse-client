package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Mines a 1x2 tunnel in the direction you are looking. Only one block is advanced per wave so the
 * client keeps a single dig target.
 */
public final class AutoTunnel extends Module {

    private final IntSetting delay =
            addSetting(new IntSetting("Delay Ticks", "Between break waves", 2, 1, 10));
    private final BoolSetting requireTool =
            addSetting(new BoolSetting("Require Tool", "Only break when holding pickaxe", true));

    private int tick;
    private boolean mineUpper;

    public AutoTunnel() {
        super("AutoTunnel", "Digs a 1x2 tunnel forward", Category.WORLD, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        if (!mc.options.keyAttack.isDown() || mc.screen != null) {
            return;
        }
        if (tick++ % delay.get() != 0) {
            return;
        }

        LocalPlayer player = mc.player;
        if (requireTool.get()
                && !(player.getMainHandItem().getItem() instanceof net.minecraft.world.item.PickaxeItem)) {
            return;
        }

        if (!(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos base = bhr.getBlockPos();
        BlockPos target = mineUpper ? base.above() : base;
        mineUpper = !mineUpper;

        breakOne(mc, player, target, bhr.getDirection());
    }

    private static void breakOne(Minecraft mc, LocalPlayer player, BlockPos pos, Direction towardsPlayer) {
        BlockState st = mc.level.getBlockState(pos);
        if (st.isAir() || st.getDestroySpeed(mc.level, pos) < 0) {
            return;
        }
        double d = player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (d > player.blockInteractionRange() * player.blockInteractionRange()) {
            return;
        }
        if (mc.gameMode != null) {
            mc.gameMode.startDestroyBlock(pos, towardsPlayer);
            mc.gameMode.continueDestroyBlock(pos);
        }
    }
}
