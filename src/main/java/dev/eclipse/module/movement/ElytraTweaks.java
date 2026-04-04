package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class ElytraTweaks extends Module {

    private final BoolSetting autoFirework =
            addSetting(new BoolSetting("Auto Firework", "Use fireworks when sinking in elytra", true));
    private final IntSetting delay =
            addSetting(new IntSetting("Delay MS", "Between fireworks", 900, 200, 5000));

    private final TimerUtil timer = new TimerUtil();

    public ElytraTweaks() {
        super("ElytraTweaks", "Elytra quality-of-life helpers", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        if (!autoFirework.get()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (!player.isFallFlying()) {
            return;
        }
        if (player.getDeltaMovement().y > -0.25) {
            return;
        }
        if (!timer.hasElapsed(delay.get())) {
            return;
        }

        int slot = findFirework(player);
        if (slot < 0) {
            return;
        }
        int prev = player.getInventory().selected;
        player.getInventory().selected = slot;
        mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        player.getInventory().selected = prev;
        timer.reset();
    }

    private static int findFirework(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(Items.FIREWORK_ROCKET)) {
                return i;
            }
        }
        return -1;
    }
}
