package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import java.awt.Color;
import java.util.Map;

public final class StorageESP extends Module {

    private final BoolSetting chests = addSetting(
            new BoolSetting("Chests", "Highlight chests", true));
    private final ColorSetting chestColor = addSetting(
            new ColorSetting("ChestColor", "Chest highlight color", new Color(255, 255, 0)));
    private final BoolSetting enderChests = addSetting(
            new BoolSetting("EnderChests", "Highlight ender chests", true));
    private final ColorSetting enderChestColor = addSetting(
            new ColorSetting("EnderChestColor", "Ender chest color", new Color(128, 0, 255)));
    private final BoolSetting shulkers = addSetting(
            new BoolSetting("Shulkers", "Highlight shulker boxes", true));
    private final ColorSetting shulkerColor = addSetting(
            new ColorSetting("ShulkerColor", "Shulker box color", new Color(255, 105, 180)));

    public StorageESP() {
        super("StorageESP", "Highlights storage blocks through walls", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        event.matrices.pushPose();

        int viewDist = mc.options.renderDistance().get();
        int cx = mc.player.chunkPosition().x;
        int cz = mc.player.chunkPosition().z;

        for (int x = cx - viewDist; x <= cx + viewDist; x++) {
            for (int z = cz - viewDist; z <= cz + viewDist; z++) {
                LevelChunk chunk = mc.level.getChunkSource().getChunk(x, z, false);
                if (chunk == null) continue;

                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    BlockEntity be = entry.getValue();
                    int color = getColorForBlockEntity(be);
                    if (color == 0) continue;

                    BlockPos pos = entry.getKey();
                    AABB box = new AABB(pos);
                    RenderUtil.drawBox(event.matrices, box, color, 0.8f);
                }
            }
        }

        event.matrices.popPose();
    }

    private int getColorForBlockEntity(BlockEntity be) {
        if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && chests.get()) {
            return chestColor.get().getRGB();
        }
        if (be instanceof EnderChestBlockEntity && enderChests.get()) {
            return enderChestColor.get().getRGB();
        }
        if (be instanceof ShulkerBoxBlockEntity && shulkers.get()) {
            return shulkerColor.get().getRGB();
        }
        return 0;
    }
}
