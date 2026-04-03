package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LogoutSpots extends Module {

    private static final int GHOST_COLOR = new Color(255, 0, 0).getRGB();

    private final Map<UUID, LogoutEntry> logoutSpots = new ConcurrentHashMap<>();
    private final Set<UUID> previousPlayers = new HashSet<>();

    public LogoutSpots() {
        super("LogoutSpots", "Shows where players logged out", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        logoutSpots.clear();
        previousPlayers.clear();
        if (PlayerUtil.isInGame()) {
            Minecraft mc = PlayerUtil.mc();
            for (Player p : mc.level.players()) {
                if (p != mc.player) {
                    previousPlayers.add(p.getUUID());
                }
            }
        }
    }

    @Override
    protected void onDisable() {
        logoutSpots.clear();
        previousPlayers.clear();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST || !PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        Set<UUID> currentPlayers = new HashSet<>();
        Map<UUID, PlayerSnapshot> snapshots = new HashMap<>();

        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            UUID uuid = p.getUUID();
            currentPlayers.add(uuid);
            snapshots.put(uuid, new PlayerSnapshot(p.getName().getString(), p.position(), p.getBbHeight()));
        }

        for (UUID uuid : previousPlayers) {
            if (!currentPlayers.contains(uuid)) {
                PlayerSnapshot snap = snapshots.getOrDefault(uuid, null);
                if (snap == null) {
                    for (var entry : logoutSpots.entrySet()) {
                        if (entry.getKey().equals(uuid)) break;
                    }
                } else {
                    logoutSpots.put(uuid, new LogoutEntry(
                            snap.name, snap.pos, snap.height, System.currentTimeMillis()));
                }
            }
        }

        for (UUID uuid : currentPlayers) {
            logoutSpots.remove(uuid);
        }

        previousPlayers.clear();
        previousPlayers.addAll(currentPlayers);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame() || logoutSpots.isEmpty()) return;
        Minecraft mc = PlayerUtil.mc();

        event.matrices.pushPose();

        for (LogoutEntry entry : logoutSpots.values()) {
            AABB box = new AABB(
                    entry.pos.x - 0.3, entry.pos.y, entry.pos.z - 0.3,
                    entry.pos.x + 0.3, entry.pos.y + entry.height, entry.pos.z + 0.3);

            RenderUtil.drawBox(event.matrices, box, GHOST_COLOR, 0.7f);
            RenderUtil.drawFilledBox(event.matrices, box, GHOST_COLOR, 0.2f);
        }

        event.matrices.popPose();

        for (LogoutEntry entry : logoutSpots.values()) {
            event.matrices.pushPose();
            event.matrices.translate(
                    entry.pos.x, entry.pos.y + entry.height + 0.5, entry.pos.z);
            event.matrices.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            event.matrices.scale(-0.025f, -0.025f, 0.025f);

            Font font = mc.font;
            String text = entry.name + " logged out";
            float halfWidth = font.width(text) / 2f;
            Matrix4f matrix = event.matrices.last().pose();
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

            font.drawInBatch(text, -halfWidth, 0, 0xFFFF5555, true, matrix, bufferSource,
                    Font.DisplayMode.NORMAL, 0x40000000, 0xF000F0);
            bufferSource.endBatch();

            event.matrices.popPose();
        }
    }

    private record PlayerSnapshot(String name, Vec3 pos, float height) {}

    private record LogoutEntry(String name, Vec3 pos, float height, long timestamp) {}
}
