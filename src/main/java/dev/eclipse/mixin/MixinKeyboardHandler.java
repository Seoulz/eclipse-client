package dev.eclipse.mixin;

import dev.eclipse.EclipseClient;
import dev.eclipse.event.events.KeyEvent;
import dev.eclipse.module.ModuleManager;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class MixinKeyboardHandler {

    @Inject(
            method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V",
            at = @At("HEAD"))
    private void eclipse$keyPress(long window, int action, net.minecraft.client.input.KeyEvent input, CallbackInfo ci) {
        int key = input.key();
        int scancode = input.scancode();
        EclipseClient.getInstance().getEventBus().post(new KeyEvent(key, scancode, action));

        Minecraft mc = Minecraft.getInstance();
        if (action == GLFW.GLFW_PRESS && mc.screen == null) {
            ModuleManager.getInstance().onKeyPress(key);
        }
    }
}
