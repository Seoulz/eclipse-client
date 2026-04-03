package dev.eclipse.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import dev.eclipse.config.ConfigManager;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class WaypointManager {

    private static final WaypointManager INSTANCE = new WaypointManager();

    private final List<Waypoint> waypoints = new ArrayList<>();

    private WaypointManager() {}

    public static WaypointManager getInstance() {
        return INSTANCE;
    }

    public void addWaypoint(Waypoint waypoint) {
        waypoints.removeIf(w -> w.getName().equalsIgnoreCase(waypoint.getName()));
        waypoints.add(waypoint);
        ConfigManager.getInstance().saveWaypoints();
    }

    public boolean removeWaypoint(String name) {
        boolean removed = waypoints.removeIf(w -> w.getName().equalsIgnoreCase(name));
        if (removed) {
            ConfigManager.getInstance().saveWaypoints();
        }
        return removed;
    }

    public void clearWaypoints() {
        waypoints.clear();
        ConfigManager.getInstance().saveWaypoints();
    }

    public List<Waypoint> getWaypoints() {
        return Collections.unmodifiableList(waypoints);
    }

    public List<Waypoint> getWaypointsByDimension(String dimension) {
        String d = dimension.toLowerCase(Locale.ROOT);
        List<Waypoint> list = new ArrayList<>();
        for (Waypoint w : waypoints) {
            if (w.getDimension().equalsIgnoreCase(d)) {
                list.add(w);
            }
        }
        return Collections.unmodifiableList(list);
    }

    public JsonArray toJson() {
        JsonArray array = new JsonArray();
        for (Waypoint w : waypoints) {
            array.add(w.toJson());
        }
        return array;
    }

    public void fromJson(JsonArray array) {
        waypoints.clear();
        for (JsonElement e : array) {
            if (!e.isJsonObject()) {
                continue;
            }
            waypoints.add(Waypoint.fromJson(e.getAsJsonObject()));
        }
    }

    public static String dimensionKey(Level level) {
        if (level.dimension() == Level.OVERWORLD) {
            return "overworld";
        }
        if (level.dimension() == Level.NETHER) {
            return "nether";
        }
        if (level.dimension() == Level.END) {
            return "end";
        }
        return "overworld";
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        Level level = mc.level;
        if (level == null) {
            return;
        }

        String dim = dimensionKey(level);
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();

        event.matrices.pushPose();

        for (Waypoint wp : waypoints) {
            if (!wp.isEnabled() || !wp.getDimension().equalsIgnoreCase(dim)) {
                continue;
            }

            double cx = wp.getX() + 0.5;
            double cz = wp.getZ() + 0.5;
            Vec3 bottom = new Vec3(cx, minY, cz);
            Vec3 top = new Vec3(cx, maxY, cz);
            RenderUtil.drawLine(event.matrices, bottom, top, wp.getColor(), 2.0f);
        }

        event.matrices.popPose();

        for (Waypoint wp : waypoints) {
            if (!wp.isEnabled() || !wp.getDimension().equalsIgnoreCase(dim)) {
                continue;
            }

            double px = mc.player.getX();
            double py = mc.player.getY();
            double pz = mc.player.getZ();
            double dist = wp.distanceTo(px, py, pz);

            event.matrices.pushPose();
            event.matrices.translate(wp.getX() + 0.5, wp.getY() + 1.5, wp.getZ() + 0.5);
            event.matrices.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            event.matrices.scale(-0.025f, -0.025f, 0.025f);

            Font font = mc.font;
            String nameLine = wp.getName();
            String distLine = String.format(Locale.ROOT, "%.1f m", dist);
            float halfName = font.width(nameLine) / 2f;
            float halfDist = font.width(distLine) / 2f;
            Matrix4f matrix = event.matrices.last().pose();
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            int nameRgb = 0xFF000000 | (wp.getColor() & 0x00FFFFFF);

            font.drawInBatch(
                    nameLine,
                    -halfName,
                    -font.lineHeight,
                    nameRgb,
                    true,
                    matrix,
                    bufferSource,
                    Font.DisplayMode.NORMAL,
                    0x40000000,
                    0xF000F0);
            font.drawInBatch(
                    distLine,
                    -halfDist,
                    0,
                    0xFFFFFFFF,
                    true,
                    matrix,
                    bufferSource,
                    Font.DisplayMode.NORMAL,
                    0x40000000,
                    0xF000F0);
            bufferSource.endBatch();

            event.matrices.popPose();
        }
    }
}
