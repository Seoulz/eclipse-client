package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.awt.Color;

public final class HoleESP extends Module {

    private final ColorSetting bedrockColor = addSetting(
            new ColorSetting("BedrockColor", "Color for bedrock holes", new Color(0, 255, 0)));
    private final ColorSetting obsidianColor = addSetting(
            new ColorSetting("ObsidianColor", "Color for obsidian holes", new Color(255, 165, 0)));
    private final IntSetting range = addSetting(
            new IntSetting("Range", "Scan range around player", 8, 1, 16));

    public HoleESP() {
        super("HoleESP", "Highlights safe holes for crystal PvP", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();
        BlockPos playerPos = mc.player.blockPosition();
        int r = range.get();

        event.matrices.pushPose();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    HoleType type = classifyHole(mc, pos);
                    if (type == HoleType.NONE) continue;

                    int color = (type == HoleType.BEDROCK)
                            ? bedrockColor.get().getRGB()
                            : obsidianColor.get().getRGB();

                    AABB box = new AABB(
                            pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1.0, pos.getY() + 0.05, pos.getZ() + 1.0);
                    RenderUtil.drawFilledBox(event.matrices, box, color, 0.5f);
                    RenderUtil.drawBox(event.matrices, box, color, 0.8f);
                }
            }
        }

        event.matrices.popPose();
    }

    private HoleType classifyHole(Minecraft mc, BlockPos pos) {
        if (!mc.level.getBlockState(pos).isAir()) return HoleType.NONE;
        if (!mc.level.getBlockState(pos.above()).isAir()) return HoleType.NONE;

        boolean allBedrock = true;
        BlockPos[] surrounding = {
                pos.below(), pos.north(), pos.south(), pos.east(), pos.west()
        };

        for (BlockPos check : surrounding) {
            BlockState state = mc.level.getBlockState(check);
            if (!isResistant(state)) return HoleType.NONE;
            if (!state.is(Blocks.BEDROCK)) allBedrock = false;
        }

        return allBedrock ? HoleType.BEDROCK : HoleType.OBSIDIAN;
    }

    private boolean isResistant(BlockState state) {
        return state.is(Blocks.BEDROCK)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || state.is(Blocks.NETHERITE_BLOCK);
    }

    private enum HoleType { NONE, BEDROCK, OBSIDIAN }
}
