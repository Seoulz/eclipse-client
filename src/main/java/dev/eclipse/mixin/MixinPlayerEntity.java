package dev.eclipse.mixin;

import dev.eclipse.module.combat.Reach;
import dev.eclipse.module.player.GhostHand;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class MixinPlayerEntity {

    @Inject(method = "getEntityInteractionRange", at = @At("RETURN"), cancellable = true)
    private void eclipse$entityInteractionRange(CallbackInfoReturnable<Double> cir) {
        if (!((Object) this instanceof LocalPlayer)) {
            return;
        }
        double v = cir.getReturnValue();
        Reach r = Reach.getInstance();
        if (r != null && r.isEnabled()) {
            v = Reach.getReachDistance();
        }
        if (GhostHand.isActive()) {
            v += GhostHand.getEntityBonus();
        }
        cir.setReturnValue(v);
    }

    @Inject(method = "getBlockInteractionRange", at = @At("RETURN"), cancellable = true)
    private void eclipse$blockInteractionRange(CallbackInfoReturnable<Double> cir) {
        if (!((Object) this instanceof LocalPlayer)) {
            return;
        }
        double v = cir.getReturnValue();
        Reach r = Reach.getInstance();
        if (r != null && r.isEnabled()) {
            v = Reach.getBlockReach();
        }
        if (GhostHand.isActive()) {
            v += GhostHand.getBlockBonus();
        }
        cir.setReturnValue(v);
    }
}
