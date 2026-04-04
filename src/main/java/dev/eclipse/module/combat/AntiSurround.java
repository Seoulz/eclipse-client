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

/** Mines obsidian forming a ring around a nearby enemy. */
public final class AntiSurround extends Module {

    private final DoubleSetting range =
            addSetting(new DoubleSetting("Range", "Enemy search range", 5.0, 3.0, 8.0));

    private BlockPos current;

    public AntiSurround() {
        super("AntiSurround", "Mines enemy surround obsidian", Category.COMBAT, -1);
    }

    @Override
    protected void onDisable() {
        current = null;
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
            current = null;
            return;
        }

        BlockPos center = enemy.blockPosition();
        BlockPos found = null;
        Direction hitFace = Direction.UP;

        outer:
        for (int dy = 0; dy <= 2; dy++) {
            for (Direction h : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                BlockPos p = center.relative(h).above(dy);
                BlockState st = mc.level.getBlockState(p);
                if (!st.is(Blocks.OBSIDIAN)) {
                    continue;
                }
                double d = self.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
                if (d > 36) {
                    continue;
                }
                found = p;
                hitFace = h.getOpposite();
                break outer;
            }
        }

        if (found == null) {
            current = null;
            return;
        }

        if (current == null || !current.equals(found)) {
            current = found.immutable();
            mc.gameMode.startDestroyBlock(current, hitFace);
        } else {
            mc.gameMode.continueDestroyBlock(current);
        }

        if (mc.level.getBlockState(current).isAir()) {
            current = null;
        }
    }
}
