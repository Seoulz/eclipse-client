package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public final class InventoryCleaner extends Module {

    private final IntSetting interval =
            addSetting(new IntSetting("Interval", "Ticks between drops", 20, 5, 200));

    private int tick;

    private static final Set<Item> JUNK =
            Set.of(
                    Items.ROTTEN_FLESH,
                    Items.STRING,
                    Items.BONE,
                    Items.SPIDER_EYE,
                    Items.POISONOUS_POTATO,
                    Items.WHEAT_SEEDS,
                    Items.BEETROOT_SEEDS,
                    Items.MELON_SEEDS,
                    Items.PUMPKIN_SEEDS,
                    Items.STICK);

    public InventoryCleaner() {
        super("InventoryCleaner", "Drops common junk from main inventory", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        if (tick++ % interval.get() != 0) {
            return;
        }
        LocalPlayer player = PlayerUtil.player();
        for (int i = 9; i < 36; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            if (JUNK.contains(s.getItem())) {
                ItemStack drop = s.copy();
                player.getInventory().setItem(i, ItemStack.EMPTY);
                player.drop(drop, true, false);
                return;
            }
        }
    }
}
