package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.HashSet;
import java.util.Set;

public class StashFinder extends Module {

    private final IntSetting minChests = addSetting(
            new IntSetting("Min Chests", "Minimum storage blocks to flag", 5, 2, 20));

    private final Set<ChunkPos> scannedChunks = new HashSet<>();

    public StashFinder() {
        super("StashFinder", "Finds storage block clusters in chunks", Category.WORLD, -1);
    }

    @Override
    protected void onEnable() {
        scannedChunks.clear();
    }

    @Override
    protected void onDisable() {
        scannedChunks.clear();
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        ClientLevel level = mc.level;
        LocalPlayer player = PlayerUtil.player();

        int cx = player.chunkPosition().x;
        int cz = player.chunkPosition().z;
        int viewDist = mc.options.renderDistance().get();

        for (int x = cx - viewDist; x <= cx + viewDist; x++) {
            for (int z = cz - viewDist; z <= cz + viewDist; z++) {
                ChunkPos cp = new ChunkPos(x, z);
                if (!scannedChunks.add(cp)) continue;
                if (!level.hasChunk(x, z)) continue;

                LevelChunk chunk = level.getChunk(x, z);
                int storageCount = 0;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (isStorage(be)) storageCount++;
                }

                if (storageCount >= minChests.get()) {
                    int blockX = cp.getMinBlockX() + 8;
                    int blockZ = cp.getMinBlockZ() + 8;
                    player.displayClientMessage(
                            Component.literal(String.format(
                                    "[StashFinder] %d containers near (%d, %d)",
                                    storageCount, blockX, blockZ))
                                    .withStyle(ChatFormatting.GOLD),
                            false);
                }
            }
        }
    }

    private boolean isStorage(BlockEntity be) {
        return be instanceof ChestBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof ShulkerBoxBlockEntity
                || be instanceof DispenserBlockEntity
                || be instanceof HopperBlockEntity;
    }
}
