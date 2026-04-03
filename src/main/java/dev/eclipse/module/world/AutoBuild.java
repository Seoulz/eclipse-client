package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class AutoBuild extends Module {

    public enum Structure { PORTAL, HOUSE }

    private final EnumSetting<Structure> structure = addSetting(
            new EnumSetting<>("Structure", "Structure to build", Structure.PORTAL, Structure.class));

    private final Deque<BlockPos> placeQueue = new ArrayDeque<>();

    private static final int[][] PORTAL_OFFSETS = {
            {1, 0, 0}, {2, 0, 0},
            {0, 1, 0}, {0, 2, 0}, {0, 3, 0},
            {3, 1, 0}, {3, 2, 0}, {3, 3, 0},
            {1, 4, 0}, {2, 4, 0}
    };

    public AutoBuild() {
        super("AutoBuild", "Builds predefined structures", Category.WORLD, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) {
            toggle();
            return;
        }
        buildQueue();
    }

    @Override
    protected void onDisable() {
        placeQueue.clear();
    }

    private void buildQueue() {
        placeQueue.clear();
        LocalPlayer player = PlayerUtil.player();
        BlockPos base = player.blockPosition().relative(player.getDirection(), 2);
        Direction facing = player.getDirection();

        int[][] offsets = structure.get() == Structure.PORTAL ? PORTAL_OFFSETS : generateHouseOffsets();
        for (int[] offset : offsets) {
            placeQueue.add(rotateOffset(base, offset, facing));
        }
    }

    private BlockPos rotateOffset(BlockPos base, int[] offset, Direction facing) {
        return switch (facing) {
            case NORTH -> base.offset(-offset[0], offset[1], -offset[2]);
            case SOUTH -> base.offset(offset[0], offset[1], offset[2]);
            case WEST -> base.offset(-offset[2], offset[1], offset[0]);
            case EAST -> base.offset(offset[2], offset[1], -offset[0]);
            default -> base.offset(offset[0], offset[1], offset[2]);
        };
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        if (placeQueue.isEmpty()) {
            toggle();
            return;
        }

        Minecraft mc = PlayerUtil.mc();
        BlockPos pos = placeQueue.poll();

        if (mc.level.getBlockState(pos).isAir()) {
            mc.gameMode.useItemOn(
                    mc.player,
                    InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos.below(), false));
        }
    }

    private static int[][] generateHouseOffsets() {
        List<int[]> offsets = new ArrayList<>();
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++)
                offsets.add(new int[]{x, 0, z});
        for (int y = 1; y <= 3; y++) {
            for (int x = 0; x < 5; x++) {
                offsets.add(new int[]{x, y, 0});
                offsets.add(new int[]{x, y, 4});
            }
            for (int z = 1; z < 4; z++) {
                offsets.add(new int[]{0, y, z});
                offsets.add(new int[]{4, y, z});
            }
        }
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++)
                offsets.add(new int[]{x, 4, z});
        return offsets.toArray(new int[0][]);
    }

    @Override
    public String getDisplayInfo() {
        return structure.get().name();
    }
}
