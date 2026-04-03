package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

public class ChestStealer extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Ticks between steals", 1, 0, 10));
    private final BoolSetting stealOnOpen = addSetting(
            new BoolSetting("Steal On Open", "Auto steal when chest opens", true));

    private final TimerUtil timer = new TimerUtil();

    public ChestStealer() {
        super("ChestStealer", "Quickly steals items from containers", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        if (!stealOnOpen.get()) return;

        Minecraft mc = PlayerUtil.mc();
        if (!(mc.screen instanceof AbstractContainerScreen<?>)) return;
        if (!(mc.player.containerMenu instanceof ChestMenu chest)) return;

        if (!timer.hasElapsed(delay.get() * 50L)) return;

        int containerSlots = chest.getRowCount() * 9;
        for (int i = 0; i < containerSlots; i++) {
            Slot slot = chest.getSlot(i);
            if (slot.hasItem()) {
                mc.gameMode.handleInventoryMouseClick(
                        chest.containerId, i, 0, ClickType.QUICK_MOVE, mc.player);
                timer.reset();
                return;
            }
        }
    }
}
