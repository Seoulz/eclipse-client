package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;

public class AutoFish extends Module {

    private boolean caughtFish;
    private int recastTimer;

    public AutoFish() {
        super("AutoFish", "Automatically reels in and recasts fishing rod", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        caughtFish = false;
        recastTimer = 0;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();

        if (recastTimer > 0) {
            recastTimer--;
            if (recastTimer == 0) {
                useRod(mc, player);
            }
            return;
        }

        FishingHook hook = player.fishing;
        if (hook == null) {
            caughtFish = false;
            return;
        }

        if (hook.getDeltaMovement().y < -0.04 && !caughtFish) {
            caughtFish = true;
            useRod(mc, player);
            recastTimer = 15;
        }
    }

    private void useRod(Minecraft mc, LocalPlayer player) {
        InteractionHand hand = player.getMainHandItem().getItem() instanceof FishingRodItem
                ? InteractionHand.MAIN_HAND
                : InteractionHand.OFF_HAND;
        mc.gameMode.useItem(player, hand);
    }
}
