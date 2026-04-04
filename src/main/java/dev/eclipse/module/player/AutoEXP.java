package dev.eclipse.module.player;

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
import net.minecraft.world.item.ItemStack;

public final class AutoEXP extends Module {

    private final IntSetting delay =
            addSetting(new IntSetting("Delay MS", "Between bottle throws", 200, 50, 2000));

    private final TimerUtil timer = new TimerUtil();

    public AutoEXP() {
        super("AutoEXP", "Throws XP bottles when you have damaged gear (mending prep)", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        if (!timer.hasElapsed(delay.get())) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (mc.screen != null) {
            return;
        }

        if (!hasDamagedGear(player)) {
            return;
        }

        int slot = findBottleSlot(player);
        if (slot < 0) {
            return;
        }

        int prev = player.getInventory().selected;
        player.getInventory().selected = slot;
        mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        player.getInventory().selected = prev;
        timer.reset();
    }

    private static boolean hasDamagedGear(LocalPlayer player) {
        for (ItemStack s : player.getInventory().armor) {
            if (!s.isEmpty() && s.isDamaged()) {
                return true;
            }
        }
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.isDamaged()) {
                return true;
            }
        }
        ItemStack off = player.getOffhandItem();
        return !off.isEmpty() && off.isDamaged();
    }

    private static int findBottleSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(net.minecraft.world.item.Items.EXPERIENCE_BOTTLE)) {
                return i;
            }
        }
        return -1;
    }
}
