package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.CombatTargets;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mines horizontal obsidian next to an enemy's feet (classic "city" expose).
 */
public final class AutoCity extends Module {

    private final DoubleSetting range =
            addSetting(new DoubleSetting("Range", "Enemy search range", 5.0, 3.0, 8.0));

    private BlockPos miningPos;
    private Direction miningFace = Direction.UP;

    public AutoCity() {
        super("AutoCity", "Breaks obsidian beside nearby enemies", Category.COMBAT, -1);
    }

    @Override
    protected void onDisable() {
        miningPos = null;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer self = mc.player;

        net.minecraft.world.entity.player.Player enemy =
                CombatTargets.nearestEnemyPlayer(mc, self, range.get());
        if (enemy == null) {
            miningPos = null;
            return;
        }

        BlockPos feet = enemy.blockPosition();
        BlockPos target = null;
        Direction face = Direction.UP;

        for (Direction horiz : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos side = feet.relative(horiz);
            BlockPos sideUp = side.above();
            for (BlockPos c : new BlockPos[] {side, sideUp}) {
                BlockState st = mc.level.getBlockState(c);
                if (st.is(Blocks.OBSIDIAN)) {
                    target = c;
                    face = horiz.getOpposite();
                    break;
                }
            }
            if (target != null) {
                break;
            }
        }

        if (target == null) {
            miningPos = null;
            return;
        }

        double d = self.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (d > 25) {
            miningPos = null;
            return;
        }

        if (miningPos == null || !miningPos.equals(target)) {
            miningPos = target.immutable();
            miningFace = face;
            mc.gameMode.startDestroyBlock(miningPos, miningFace);
        } else {
            mc.gameMode.continueDestroyBlock(miningPos);
        }

        if (mc.level.getBlockState(miningPos).isAir()) {
            miningPos = null;
        }
    }
}
