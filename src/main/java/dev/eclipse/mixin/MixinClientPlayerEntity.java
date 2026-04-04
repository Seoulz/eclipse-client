package dev.eclipse.mixin;

import dev.eclipse.EclipseClient;
import dev.eclipse.event.events.MotionEvent;
import dev.eclipse.module.render.FreeLook;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class MixinClientPlayerEntity {

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void eclipse$freeLookTurn(double yaw, double pitch, CallbackInfo ci) {
        if (FreeLook.shouldConsumeMouse()) {
            FreeLook.addMouseDelta((float) yaw, (float) pitch);
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void eclipse$motionPre(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        EclipseClient.getInstance()
                .getEventBus()
                .post(
                        new MotionEvent(
                                MotionEvent.Stage.PRE,
                                self.getX(),
                                self.getY(),
                                self.getZ(),
                                self.getYRot(),
                                self.getXRot(),
                                self.onGround()));
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void eclipse$motionPost(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        EclipseClient.getInstance()
                .getEventBus()
                .post(
                        new MotionEvent(
                                MotionEvent.Stage.POST,
                                self.getX(),
                                self.getY(),
                                self.getZ(),
                                self.getYRot(),
                                self.getXRot(),
                                self.onGround()));
    }
}
