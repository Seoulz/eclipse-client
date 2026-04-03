package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.block.state.BlockState;

public class Nuker extends Module {

    public enum Mode { ALL, FLATTEN, SELECTION }

    private final DoubleSetting range = addSetting(
            new DoubleSetting("Range", "Breaking range", 4.0, 3.0, 6.0));
    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "Nuker mode", Mode.ALL, Mode.class));
    private final IntSetting blocksPerTick = addSetting(
            new IntSetting("Blocks Per Tick", "Max blocks broken per tick", 3, 1, 10));

    private BlockState selectionState;

    public Nuker() {
        super("Nuker", "Breaks blocks around you", Category.WORLD, -1);
    }

    @Override
    protected void onEnable() {
        selectionState = null;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();
        BlockPos center = player.blockPosition();
        int r = (int) Math.ceil(range.get());
        double rangeSq = range.get() * range.get();
        int broken = 0;

        if (mode.get() == Mode.SELECTION && selectionState == null) {
            if (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult bhr
                    && bhr.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                BlockState target = mc.level.getBlockState(bhr.getBlockPos());
                if (!target.isAir()) {
                    selectionState = target;
                }
            }
            return;
        }

        for (int y = r; y >= -r && broken < blocksPerTick.get(); y--) {
            for (int x = -r; x <= r && broken < blocksPerTick.get(); x++) {
                for (int z = -r; z <= r && broken < blocksPerTick.get(); z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > rangeSq)
                        continue;

                    BlockState state = mc.level.getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(mc.level, pos) < 0) continue;

                    switch (mode.get()) {
                        case FLATTEN -> { if (pos.getY() < center.getY()) continue; }
                        case SELECTION -> { if (!state.is(selectionState.getBlock())) continue; }
                        default -> {}
                    }

                    mc.getConnection().send(new ServerboundPlayerActionPacket(
                            ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos.immutable(), Direction.UP));
                    mc.getConnection().send(new ServerboundPlayerActionPacket(
                            ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, pos.immutable(), Direction.UP));
                    broken++;
                }
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
