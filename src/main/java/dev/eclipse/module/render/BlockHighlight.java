package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.awt.Color;

public final class BlockHighlight extends Module {

    private final ColorSetting color = addSetting(
            new ColorSetting("Color", "Highlight color", new Color(255, 255, 255)));
    private final FloatSetting width = addSetting(
            new FloatSetting("Width", "Line width", 2.0f, 1.0f, 5.0f));

    public BlockHighlight() {
        super("BlockHighlight", "Custom block selection highlight", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        if (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK) return;

        BlockHitResult blockHit = (BlockHitResult) mc.hitResult;
        BlockPos pos = blockHit.getBlockPos();

        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;

        AABB box = shape.bounds().move(pos);

        event.matrices.pushPose();

        com.mojang.blaze3d.systems.RenderSystem.lineWidth(width.get());
        RenderUtil.drawBox(event.matrices, box, color.get().getRGB(), 1.0f);
        RenderUtil.drawFilledBox(event.matrices, box, color.get().getRGB(), 0.15f);

        event.matrices.popPose();
    }
}
