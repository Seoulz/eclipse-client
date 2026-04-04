package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extends invulnerability ticks while standing in portal blocks (client-side feel only; server
 * decides damage).
 */
public final class PortalGodMode extends Module {

    public PortalGodMode() {
        super("PortalGodMode", "Extra i-frames while inside portals", Category.MISC, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        LocalPlayer p = PlayerUtil.player();
        BlockPos pos = p.blockPosition();
        BlockState st = PlayerUtil.world().getBlockState(pos);
        if (st.is(Blocks.NETHER_PORTAL) || st.is(Blocks.END_PORTAL) || st.is(Blocks.END_GATEWAY)) {
            p.invulnerableTime = Math.max(p.invulnerableTime, 12);
        }
    }
}
