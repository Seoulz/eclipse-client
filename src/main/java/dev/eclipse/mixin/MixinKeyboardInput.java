package dev.eclipse.mixin;

import dev.eclipse.module.player.InventoryMove;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class MixinKeyboardInput {

    @Shadow @Final
    private Options options;

    /** Older / alternate KeyboardInput entry points (MC version dependent). */
    @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void eclipse$inventoryMoveNoArgs(CallbackInfo ci) {
        applyInventoryMove(ci);
    }

    @Inject(method = "tick(ZF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void eclipse$inventoryMoveSlowed(boolean slow, float factor, CallbackInfo ci) {
        applyInventoryMove(ci);
    }

    private void applyInventoryMove(CallbackInfo ci) {
        if (!InventoryMove.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof AbstractContainerScreen<?>)) {
            return;
        }

        ClientInput self = (ClientInput) (Object) this;
        Options o = this.options;
        self.forwardImpulse = o.keyUp.isDown() == o.keyDown.isDown() ? 0.0F : (o.keyUp.isDown() ? 1.0F : -1.0F);
        self.leftImpulse = o.keyLeft.isDown() == o.keyRight.isDown() ? 0.0F : (o.keyLeft.isDown() ? 1.0F : -1.0F);
        self.jumping = o.keyJump.isDown();
        self.shiftKeyDown = o.keyShift.isDown();

        ci.cancel();
    }
}
