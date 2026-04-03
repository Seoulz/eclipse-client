package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class NewChunks extends Module {

    private final Set<ChunkPos> newChunks = new HashSet<>();
    private final Set<ChunkPos> oldChunks = new HashSet<>();
    private final Queue<ChunkPos> pendingChunks = new ArrayDeque<>();

    public NewChunks() {
        super("NewChunks", "Detects newly generated chunks", Category.WORLD, -1);
    }

    @Override
    protected void onEnable() {
        newChunks.clear();
        oldChunks.clear();
        pendingChunks.clear();
    }

    @Override
    protected void onDisable() {
        newChunks.clear();
        oldChunks.clear();
        pendingChunks.clear();
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (event.packet instanceof ClientboundLevelChunkWithLightPacket pkt) {
            pendingChunks.add(new ChunkPos(pkt.getX(), pkt.getZ()));
        }
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST) return;
        if (!PlayerUtil.isInGame()) return;

        ClientLevel level = PlayerUtil.mc().level;
        ChunkPos cp;
        while ((cp = pendingChunks.poll()) != null) {
            if (!level.hasChunk(cp.x, cp.z)) continue;
            LevelChunk chunk = level.getChunk(cp.x, cp.z);
            if (hasNoFlowingLiquids(chunk, cp)) {
                newChunks.add(cp);
            } else {
                oldChunks.add(cp);
            }
        }
    }

    private boolean hasNoFlowingLiquids(LevelChunk chunk, ChunkPos pos) {
        int minY = chunk.getMinBuildHeight();
        int maxY = Math.min(chunk.getMaxBuildHeight(), minY + 128);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    FluidState fluid = chunk.getFluidState(
                            new BlockPos(pos.getMinBlockX() + x, y, pos.getMinBlockZ() + z));
                    if (!fluid.isEmpty() && !fluid.isSource()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public Set<ChunkPos> getNewChunks() {
        return Collections.unmodifiableSet(newChunks);
    }

    public Set<ChunkPos> getOldChunks() {
        return Collections.unmodifiableSet(oldChunks);
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(newChunks.size());
    }
}
