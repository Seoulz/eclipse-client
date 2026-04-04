package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.BlockPlaceUtil;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

public final class SelfWeb extends Module {

    private final IntSetting delay =
            addSetting(new IntSetting("Delay Ticks", "Ticks between webs", 10, 1, 40));

    private int cooldown;

    public SelfWeb() {
        super("SelfWeb", "Places cobwebs at your feet", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer self = mc.player;
        int slot = BlockPlaceUtil.findHotbarSlot(self, Blocks.COBWEB);
        if (slot < 0) {
            return;
        }

        BlockPos feet = self.blockPosition();
        if (!mc.level.getBlockState(feet).isAir()) {
            return;
        }

        int prev = self.getInventory().selected;
        self.getInventory().selected = slot;
        if (BlockPlaceUtil.placeAt(mc, self, feet, InteractionHand.MAIN_HAND)) {
            cooldown = delay.get();
        }
        self.getInventory().selected = prev;
    }
}
