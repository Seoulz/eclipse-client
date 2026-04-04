package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.BlockPlaceUtil;
import dev.eclipse.util.CombatTargets;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

public final class AutoWeb extends Module {

    private final DoubleSetting range =
            addSetting(new DoubleSetting("Range", "Enemy search range", 4.5, 3.0, 6.0));

    public AutoWeb() {
        super("AutoWeb", "Places cobwebs on nearby enemies", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer self = mc.player;

        net.minecraft.world.entity.player.Player enemy =
                CombatTargets.nearestEnemyPlayer(mc, self, range.get());
        if (enemy == null) {
            return;
        }

        int slot = BlockPlaceUtil.findHotbarSlot(self, Blocks.COBWEB);
        if (slot < 0) {
            return;
        }

        BlockPos target = enemy.blockPosition().above();
        if (!mc.level.getBlockState(target).isAir()) {
            target = enemy.blockPosition();
            if (!mc.level.getBlockState(target).isAir()) {
                return;
            }
        }

        int prev = self.getInventory().selected;
        self.getInventory().selected = slot;
        BlockPlaceUtil.placeAt(mc, self, target, InteractionHand.MAIN_HAND);
        self.getInventory().selected = prev;
    }
}
