package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.ColorUtil;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.world.phys.AABB;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public final class BreakESP extends Module {

    private final Map<BlockPos, BreakProgress> breakingBlocks = new ConcurrentHashMap<>();

    public BreakESP() {
        super("BreakESP", "Shows block breaking progress by other players", Category.RENDER, -1);
    }

    @Override
    protected void onDisable() {
        breakingBlocks.clear();
    }

    @EventHandler
    public void onPacketReceive(PacketEvent.Receive event) {
        if (!(event.packet instanceof ClientboundBlockDestructionPacket packet)) return;

        Minecraft mc = PlayerUtil.mc();
        if (mc.player != null && packet.getId() == mc.player.getId()) return;

        BlockPos pos = packet.getPos();
        int progress = packet.getProgress();

        if (progress >= 0 && progress <= 9) {
            breakingBlocks.put(pos, new BreakProgress(progress, System.currentTimeMillis()));
        } else {
            breakingBlocks.remove(pos);
        }
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame() || breakingBlocks.isEmpty()) return;
        long now = System.currentTimeMillis();

        event.matrices.pushPose();

        var iter = breakingBlocks.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<BlockPos, BreakProgress> entry = iter.next();
            if (now - entry.getValue().timestamp > 5000) {
                iter.remove();
                continue;
            }

            BlockPos pos = entry.getKey();
            float progress = entry.getValue().stage / 9f;
            int color = ColorUtil.interpolate(0xFF00FF00, 0xFFFF0000, progress);

            AABB box = new AABB(pos);
            float shrink = (1f - progress) * 0.05f;
            AABB shrunken = box.inflate(-shrink);

            RenderUtil.drawBox(event.matrices, shrunken, color, 0.9f);
            RenderUtil.drawFilledBox(event.matrices, shrunken, color, progress * 0.4f);
        }

        event.matrices.popPose();
    }

    private record BreakProgress(int stage, long timestamp) {}
}
