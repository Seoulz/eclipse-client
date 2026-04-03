package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class PacketMine extends Module {

    private final DoubleSetting range = addSetting(
            new DoubleSetting("Range", "Mining range", 5.0, 3.0, 8.0));
    private final BoolSetting instant = addSetting(
            new BoolSetting("Instant", "Instantly mine blocks", false));

    private BlockPos targetPos;
    private Direction targetFace = Direction.UP;
    private float mineProgress;

    public PacketMine() {
        super("PacketMine", "Mine blocks at distance with packets", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        targetPos = null;
        mineProgress = 0;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();

        if (mc.options.keyAttack.isDown()
                && mc.hitResult instanceof BlockHitResult bhr
                && bhr.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = bhr.getBlockPos();
            double distSq = player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distSq <= range.get() * range.get() && !pos.equals(targetPos)) {
                targetPos = pos.immutable();
                targetFace = bhr.getDirection();
                mineProgress = 0;
                mc.getConnection().send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, targetPos, targetFace));
            }
        }

        if (targetPos == null) return;

        BlockState state = mc.level.getBlockState(targetPos);
        if (state.isAir()) {
            targetPos = null;
            mineProgress = 0;
            return;
        }

        double distSq = player.distanceToSqr(
                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5);
        if (distSq > range.get() * range.get()) {
            mc.getConnection().send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, targetPos, targetFace));
            targetPos = null;
            mineProgress = 0;
            return;
        }

        if (instant.get()) {
            mc.getConnection().send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, targetPos, targetFace));
            targetPos = null;
            mineProgress = 0;
        } else {
            mineProgress += state.getDestroyProgress(player, mc.level, targetPos);
            if (mineProgress >= 1.0f) {
                mc.getConnection().send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, targetPos, targetFace));
                targetPos = null;
                mineProgress = 0;
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return instant.get() ? "Instant" : "Normal";
    }
}
