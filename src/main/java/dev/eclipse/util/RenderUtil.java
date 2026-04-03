package dev.eclipse.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class RenderUtil {

    private RenderUtil() {}

    public static Vec3 getInterpolatedPos(Entity entity, float tickDelta) {
        double x = entity.xOld + (entity.getX() - entity.xOld) * tickDelta;
        double y = entity.yOld + (entity.getY() - entity.yOld) * tickDelta;
        double z = entity.zOld + (entity.getZ() - entity.zOld) * tickDelta;
        return new Vec3(x, y, z);
    }

    public static void drawBox(PoseStack poseStack, AABB box, int color, float alpha) {
        float r = ColorUtil.getRed(color) / 255f;
        float g = ColorUtil.getGreen(color) / 255f;
        float b = ColorUtil.getBlue(color) / 255f;

        setupRenderState();
        RenderSystem.lineWidth(1.5f);

        Matrix4f matrix = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;

        // Bottom face
        line(buffer, matrix, x0, y0, z0, x1, y0, z0, r, g, b, alpha);
        line(buffer, matrix, x1, y0, z0, x1, y0, z1, r, g, b, alpha);
        line(buffer, matrix, x1, y0, z1, x0, y0, z1, r, g, b, alpha);
        line(buffer, matrix, x0, y0, z1, x0, y0, z0, r, g, b, alpha);

        // Top face
        line(buffer, matrix, x0, y1, z0, x1, y1, z0, r, g, b, alpha);
        line(buffer, matrix, x1, y1, z0, x1, y1, z1, r, g, b, alpha);
        line(buffer, matrix, x1, y1, z1, x0, y1, z1, r, g, b, alpha);
        line(buffer, matrix, x0, y1, z1, x0, y1, z0, r, g, b, alpha);

        // Vertical edges
        line(buffer, matrix, x0, y0, z0, x0, y1, z0, r, g, b, alpha);
        line(buffer, matrix, x1, y0, z0, x1, y1, z0, r, g, b, alpha);
        line(buffer, matrix, x1, y0, z1, x1, y1, z1, r, g, b, alpha);
        line(buffer, matrix, x0, y0, z1, x0, y1, z1, r, g, b, alpha);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        restoreRenderState();
    }

    public static void drawFilledBox(PoseStack poseStack, AABB box, int color, float alpha) {
        float r = ColorUtil.getRed(color) / 255f;
        float g = ColorUtil.getGreen(color) / 255f;
        float b = ColorUtil.getBlue(color) / 255f;

        setupRenderState();

        Matrix4f matrix = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;

        // Bottom (-Y)
        quad(buffer, matrix, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, alpha);
        // Top (+Y)
        quad(buffer, matrix, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, r, g, b, alpha);
        // North (-Z)
        quad(buffer, matrix, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, r, g, b, alpha);
        // South (+Z)
        quad(buffer, matrix, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, alpha);
        // West (-X)
        quad(buffer, matrix, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, alpha);
        // East (+X)
        quad(buffer, matrix, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, r, g, b, alpha);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        restoreRenderState();
    }

    public static void drawLine(PoseStack poseStack, Vec3 from, Vec3 to, int color, float width) {
        float r = ColorUtil.getRed(color) / 255f;
        float g = ColorUtil.getGreen(color) / 255f;
        float b = ColorUtil.getBlue(color) / 255f;

        setupRenderState();
        RenderSystem.lineWidth(width);

        Matrix4f matrix = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        buffer.addVertex(matrix, (float) from.x, (float) from.y, (float) from.z).setColor(r, g, b, 1f);
        buffer.addVertex(matrix, (float) to.x, (float) to.y, (float) to.z).setColor(r, g, b, 1f);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        restoreRenderState();
    }

    private static void line(BufferBuilder buf, Matrix4f mat,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float r, float g, float b, float a) {
        buf.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
    }

    private static void quad(BufferBuilder buf, Matrix4f mat,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float r, float g, float b, float a) {
        buf.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        buf.addVertex(mat, x3, y3, z3).setColor(r, g, b, a);
        buf.addVertex(mat, x4, y4, z4).setColor(r, g, b, a);
    }

    private static void setupRenderState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }

    private static void restoreRenderState() {
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}
