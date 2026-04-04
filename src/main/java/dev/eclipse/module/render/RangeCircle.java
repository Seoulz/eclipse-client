package dev.eclipse.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.module.combat.Reach;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.ColorUtil;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.Color;

public final class RangeCircle extends Module {

    private final DoubleSetting radius =
            addSetting(new DoubleSetting("Radius", "Circle radius when Reach is off", 3.5, 1.0, 8.0));
    private final ColorSetting color =
            addSetting(new ColorSetting("Color", "Line color", new Color(100, 200, 255)));

    public RangeCircle() {
        super("RangeCircle", "Flat circle at feet for reach reference", Category.RENDER, -1);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1f", radius.get());
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Vec3 pos = RenderUtil.getInterpolatedPos(mc.player, event.tickDelta).add(0, 0.05, 0);

        double r = radius.get();
        Reach reachMod = Reach.getInstance();
        if (reachMod != null && reachMod.isEnabled()) {
            r = Reach.getReachDistance();
        }

        int rgb = color.get().getRGB();
        float cr = ColorUtil.getRed(rgb) / 255f;
        float cg = ColorUtil.getGreen(rgb) / 255f;
        float cb = ColorUtil.getBlue(rgb) / 255f;

        event.matrices.pushPose();
        event.matrices.translate(pos.x, pos.y, pos.z);

        Matrix4f m = event.matrices.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 0.75f);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        int segments = 72;
        for (int i = 0; i <= segments; i++) {
            double a = (i / (double) segments) * Math.PI * 2;
            float x = (float) (Mth.cos((float) a) * r);
            float z = (float) (Mth.sin((float) a) * r);
            buf.addVertex(m, x, 0, z).setColor(cr, cg, cb, 0.75f);
        }

        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        event.matrices.popPose();
    }
}
