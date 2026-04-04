package dev.eclipse.mixin;

import dev.eclipse.module.render.FreeLook;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class MixinCamera {

    @Inject(
            method =
                    "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At("TAIL"))
    private void eclipse$freeLook(CallbackInfo ci) {
        if (!FreeLook.shouldConsumeMouse()) {
            FreeLook.resetOffsets();
            return;
        }
        Camera self = (Camera) (Object) this;
        float y = self.getYRot() + FreeLook.getYawExtra();
        float p = Mth.clamp(self.getXRot() + FreeLook.getPitchExtra(), -90f, 90f);
        self.setRotation(y, p);
    }
}
