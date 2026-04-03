package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

public class AutoMine extends Module {

    private final DoubleSetting range = addSetting(
            new DoubleSetting("Range", "Mining range", 4.0, 3.0, 5.0));
    private final StringSetting blocks = addSetting(
            new StringSetting("Blocks", "Comma-separated block IDs (e.g. diamond_ore,iron_ore)", "diamond_ore"));

    private final Set<Block> targetBlocks = new HashSet<>();

    public AutoMine() {
        super("AutoMine", "Automatically mines specified blocks", Category.WORLD, -1);
    }

    @Override
    protected void onEnable() {
        parseBlocks();
    }

    private void parseBlocks() {
        targetBlocks.clear();
        for (String id : blocks.get().split(",")) {
            String trimmed = id.trim();
            if (trimmed.isEmpty()) continue;
            ResourceLocation loc = trimmed.contains(":")
                    ? new ResourceLocation(trimmed)
                    : new ResourceLocation("minecraft", trimmed);
            BuiltInRegistries.BLOCK.getOptional(loc).ifPresent(targetBlocks::add);
        }
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();
        BlockPos center = player.blockPosition();
        int r = (int) Math.ceil(range.get());
        double rangeSq = range.get() * range.get();

        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > rangeSq)
                continue;

            BlockState state = mc.level.getBlockState(pos);
            if (targetBlocks.contains(state.getBlock())) {
                BlockPos immutable = pos.immutable();
                mc.getConnection().send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, immutable, Direction.UP));
                mc.getConnection().send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, immutable, Direction.UP));
                return;
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return blocks.get();
    }
}
