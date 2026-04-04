package dev.eclipse.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.ColorUtil;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class BreadCrumbs extends Module {

    private final IntSetting maxPoints =
            addSetting(new IntSetting("Max Points", "Trail length", 200, 20, 800));
    private final IntSetting interval =
            addSetting(new IntSetting("Interval", "Ticks between points", 2, 1, 10));
    private final ColorSetting color =
            addSetting(new ColorSetting("Color", "Trail color", new Color(200, 120, 255)));

    private final List<Vec3> trail = new ArrayList<>();
    private int tick;

    public BreadCrumbs() {
        super("BreadCrumbs", "Draws a path behind you", Category.RENDER, -1);
    }

    @Override
    protected void onDisable() {
        trail.clear();
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        if (tick++ % interval.get() != 0) {
            return;
        }
        trail.add(PlayerUtil.player().position());
        while (trail.size() > maxPoints.get()) {
            trail.removeFirst();
        }
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (trail.size() < 2) {
            return;
        }
        int rgb = color.get().getRGB();
        float r = ColorUtil.getRed(rgb) / 255f;
        float g = ColorUtil.getGreen(rgb) / 255f;
        float b = ColorUtil.getBlue(rgb) / 255f;

        event.matrices.pushPose();
        Matrix4f m = event.matrices.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(2f);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (Vec3 p : trail) {
            buf.addVertex(m, (float) p.x, (float) (p.y + 0.05), (float) p.z).setColor(r, g, b, 0.85f);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.disableBlend();
        event.matrices.popPose();
    }
}
