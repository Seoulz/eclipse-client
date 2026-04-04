package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

public final class BowSpam extends Module {

    private final IntSetting delayMs =
            addSetting(new IntSetting("Delay MS", "Between shots", 50, 0, 500));

    private final TimerUtil timer = new TimerUtil();

    public BowSpam() {
        super("BowSpam", "Rapid bow / crossbow shots at minimum draw", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (mc.screen != null || !mc.options.keyUse.isDown()) {
            return;
        }
        if (!timer.hasElapsed(delayMs.get())) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof BowItem) {
            if (player.isUsingItem()) {
                mc.gameMode.releaseUsingItem(player);
            }
            mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
            timer.reset();
        } else if (stack.getItem() instanceof CrossbowItem) {
            var charged = stack.get(DataComponents.CHARGED_PROJECTILES);
            boolean ready = charged != null && !charged.isEmpty();
            if (ready) {
                mc.gameMode.releaseUsingItem(player);
            } else {
                mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
            }
            timer.reset();
        }
    }
}
