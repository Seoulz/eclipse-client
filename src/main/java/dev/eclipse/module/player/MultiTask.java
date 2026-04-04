package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * While holding use (eating / drinking), still sends attack when left click is held.
 */
public final class MultiTask extends Module {

    public MultiTask() {
        super("MultiTask", "Attack while using consumables", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (mc.screen != null || !player.isUsingItem()) {
            return;
        }
        if (!mc.options.keyAttack.isDown()) {
            return;
        }

        ItemStack stack = player.getUseItem();
        if (stack.isEmpty()) {
            return;
        }

        if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) {
            var eh = (net.minecraft.world.phys.EntityHitResult) mc.hitResult;
            if (eh.getEntity() instanceof net.minecraft.world.entity.LivingEntity living
                    && living.isAlive()
                    && living != player) {
                mc.gameMode.attack(player, living);
                player.swing(InteractionHand.MAIN_HAND);
            }
        }
    }
}
