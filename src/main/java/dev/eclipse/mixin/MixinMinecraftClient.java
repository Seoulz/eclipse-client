package dev.eclipse.mixin;

import dev.eclipse.EclipseClient;
import dev.eclipse.event.events.TickEvent;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraftClient {

    @Inject(method = "tick", at = @At("HEAD"))
    private void eclipse$tickPre(CallbackInfo ci) {
        EclipseClient.getInstance().getEventBus().post(new TickEvent(TickEvent.Stage.PRE));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void eclipse$tickPost(CallbackInfo ci) {
        EclipseClient.getInstance().getEventBus().post(new TickEvent(TickEvent.Stage.POST));
    }
}
