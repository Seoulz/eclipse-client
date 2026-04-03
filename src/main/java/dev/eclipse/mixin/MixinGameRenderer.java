package dev.eclipse.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eclipse.EclipseClient;
import dev.eclipse.event.events.Render2DEvent;
import dev.eclipse.event.events.Render3DEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Shadow
    @Final
    private GuiRenderState guiRenderState;

    @Shadow
    public abstract Camera getMainCamera();

    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("TAIL"))
    private void eclipse$onRender2D(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics graphics = new GuiGraphics(mc, guiRenderState);
        float tickDelta = deltaTracker.getGameTimeDeltaPartialTick(false);
        EclipseClient.getInstance().getEventBus().post(new Render2DEvent(graphics, tickDelta));
    }

    @Inject(method = "renderLevel(Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
    private void eclipse$onRender3D(DeltaTracker deltaTracker, CallbackInfo ci) {
        PoseStack poseStack = new PoseStack();
        Camera camera = getMainCamera();
        Vec3 cam = camera.getPosition();
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        float tickDelta = deltaTracker.getGameTimeDeltaPartialTick(false);
        EclipseClient.getInstance().getEventBus().post(new Render3DEvent(poseStack, tickDelta, camera));
    }
}
