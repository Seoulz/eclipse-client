package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoGap extends Module {

    private final DoubleSetting health =
            addSetting(new DoubleSetting("Health", "Eat gapple below this HP", 14.0, 1.0, 20.0));

    private int previousSlot = -1;
    private boolean eating;

    public AutoGap() {
        super("AutoGap", "Eats golden apples when low on health", Category.COMBAT, -1);
    }

    @Override
    protected void onDisable() {
        stopEating();
    }

    private void stopEating() {
        if (eating && PlayerUtil.isInGame()) {
            PlayerUtil.mc().options.keyUse.setDown(false);
            if (previousSlot != -1) {
                PlayerUtil.player().getInventory().selected = previousSlot;
            }
        }
        eating = false;
        previousSlot = -1;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (player.getHealth() > health.get()) {
            if (eating) {
                stopEating();
            }
            return;
        }

        int gapSlot = findGappleSlot(player);
        if (gapSlot < 0) {
            stopEating();
            return;
        }

        if (!eating) {
            previousSlot = player.getInventory().selected;
        }
        player.getInventory().selected = gapSlot;
        mc.options.keyUse.setDown(true);
        eating = true;
    }

    private static int findGappleSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                return i;
            }
        }
        return -1;
    }
}
