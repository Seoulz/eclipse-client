package dev.eclipse.module.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class Nametags extends Module {

    private final BoolSetting health = addSetting(
            new BoolSetting("Health", "Show health value", true));
    private final BoolSetting armor = addSetting(
            new BoolSetting("Armor", "Show armor value", true));
    private final BoolSetting ping = addSetting(
            new BoolSetting("Ping", "Show latency", true));

    public Nametags() {
        super("Nametags", "Enhanced nametags for players", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();
        Vec3 cam = event.camera.getPosition();

        for (Player player : mc.level.players()) {
            if (player == mc.player) continue;

            Vec3 pos = RenderUtil.getInterpolatedPos(player, event.tickDelta);
            double renderX = pos.x;
            double renderY = pos.y + player.getBbHeight() + 0.5;
            double renderZ = pos.z;
            double dist = pos.distanceTo(cam);

            renderNametag(event.matrices, mc, player, renderX, renderY, renderZ, dist);
        }
    }

    private void renderNametag(PoseStack poseStack, Minecraft mc, Player player,
                               double x, double y, double z, double dist) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        float scale = 0.025f;
        float dynamicScale = (float) Math.max(scale, scale * dist / 10.0);
        poseStack.scale(-dynamicScale, -dynamicScale, dynamicScale);

        Font font = mc.font;
        StringBuilder tag = new StringBuilder();
        tag.append(player.getName().getString());

        if (health.get()) {
            float hp = player.getHealth();
            int hpColor = hp > 15 ? 0x55FF55 : hp > 8 ? 0xFFFF55 : 0xFF5555;
            tag.append(" \u00a7").append(colorCodeFromRGB(hpColor));
            tag.append(String.format("%.1f", hp)).append("\u2764");
        }

        if (armor.get()) {
            int armorValue = player.getArmorValue();
            if (armorValue > 0) {
                tag.append(" \u00a77").append(armorValue).append("\u2748");
            }
        }

        if (ping.get()) {
            PlayerInfo info = mc.getConnection() != null
                    ? mc.getConnection().getPlayerInfo(player.getUUID())
                    : null;
            if (info != null) {
                int latency = info.getLatency();
                tag.append(" \u00a77").append(latency).append("ms");
            }
        }

        String text = tag.toString();
        float halfWidth = font.width(text) / 2f;

        Matrix4f matrix = poseStack.last().pose();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        font.drawInBatch(text, -halfWidth, 0, 0xFFFFFFFF, true, matrix, bufferSource,
                Font.DisplayMode.NORMAL, 0x40000000, 0xF000F0);
        bufferSource.endBatch();

        if (armor.get()) {
            renderArmorItems(poseStack, mc, player, font, bufferSource);
        }

        poseStack.popPose();
    }

    private void renderArmorItems(PoseStack poseStack, Minecraft mc, Player player,
                                  Font font, MultiBufferSource.BufferSource bufferSource) {
        int slotOffset = 0;
        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.isEmpty()) {
                slotOffset++;
                continue;
            }
            String name = stack.getHoverName().getString();
            if (name.length() > 8) name = name.substring(0, 8);

            font.drawInBatch(name, -font.width(name) / 2f, 10 + slotOffset * 10,
                    0xFFAAAAAA, false, poseStack.last().pose(), bufferSource,
                    Font.DisplayMode.NORMAL, 0, 0xF000F0);
            slotOffset++;
        }
        bufferSource.endBatch();
    }

    private char colorCodeFromRGB(int rgb) {
        if (rgb == 0x55FF55) return 'a';
        if (rgb == 0xFFFF55) return 'e';
        return 'c';
    }
}
