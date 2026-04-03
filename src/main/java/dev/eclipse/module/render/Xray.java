package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

public final class Xray extends Module {

    private final BoolSetting diamond = addSetting(new BoolSetting("Diamond", "Show diamond ore", true));
    private final BoolSetting emerald = addSetting(new BoolSetting("Emerald", "Show emerald ore", true));
    private final BoolSetting gold = addSetting(new BoolSetting("Gold", "Show gold ore", true));
    private final BoolSetting iron = addSetting(new BoolSetting("Iron", "Show iron ore", true));
    private final BoolSetting coal = addSetting(new BoolSetting("Coal", "Show coal ore", true));
    private final BoolSetting lapis = addSetting(new BoolSetting("Lapis", "Show lapis ore", true));
    private final BoolSetting redstone = addSetting(new BoolSetting("Redstone", "Show redstone ore", true));
    private final BoolSetting ancientDebris = addSetting(new BoolSetting("AncientDebris", "Show ancient debris", true));

    private final Set<Block> visibleBlocks = new HashSet<>();

    public Xray() {
        super("Xray", "See ores through blocks", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        rebuildVisibleSet();
        scheduleChunkRebuild();
    }

    @Override
    protected void onDisable() {
        visibleBlocks.clear();
        scheduleChunkRebuild();
    }

    public void rebuildVisibleSet() {
        visibleBlocks.clear();
        if (diamond.get()) {
            visibleBlocks.add(Blocks.DIAMOND_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        }
        if (emerald.get()) {
            visibleBlocks.add(Blocks.EMERALD_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_EMERALD_ORE);
        }
        if (gold.get()) {
            visibleBlocks.add(Blocks.GOLD_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_GOLD_ORE);
            visibleBlocks.add(Blocks.NETHER_GOLD_ORE);
        }
        if (iron.get()) {
            visibleBlocks.add(Blocks.IRON_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_IRON_ORE);
        }
        if (coal.get()) {
            visibleBlocks.add(Blocks.COAL_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_COAL_ORE);
        }
        if (lapis.get()) {
            visibleBlocks.add(Blocks.LAPIS_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_LAPIS_ORE);
        }
        if (redstone.get()) {
            visibleBlocks.add(Blocks.REDSTONE_ORE);
            visibleBlocks.add(Blocks.DEEPSLATE_REDSTONE_ORE);
        }
        if (ancientDebris.get()) {
            visibleBlocks.add(Blocks.ANCIENT_DEBRIS);
        }
    }

    public boolean isVisible(BlockState state) {
        return visibleBlocks.contains(state.getBlock());
    }

    public Set<Block> getVisibleBlocks() {
        return visibleBlocks;
    }

    private void scheduleChunkRebuild() {
        Minecraft mc = PlayerUtil.mc();
        if (mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }
}
