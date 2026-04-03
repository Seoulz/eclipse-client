package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionTimerElement extends HUDElement {

    public PotionTimerElement() {
        super("Potions", 4, 84);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        List<MobEffectInstance> effects = new ArrayList<>(player.getActiveEffects());
        if (effects.isEmpty()) {
            this.width = 0;
            this.height = 0;
            return;
        }

        effects.sort(Comparator.comparingInt(MobEffectInstance::getDuration));

        int x = (int) getX();
        int y = (int) getY();
        int lineHeight = mc.font.lineHeight + 2;
        int maxWidth = 0;

        for (int i = 0; i < effects.size(); i++) {
            MobEffectInstance effect = effects.get(i);
            int effectColor = effect.getEffect().value().getColor();
            if (effectColor == 0) effectColor = 0xFFFFFF;

            graphics.fill(x, y + i * lineHeight,
                    x + 4, y + i * lineHeight + mc.font.lineHeight,
                    effectColor | 0xFF000000);

            String name = Component.translatable(
                    effect.getEffect().value().getDescriptionId()).getString();
            int amp = effect.getAmplifier();
            if (amp > 0) name += " " + (amp + 1);

            String time;
            if (effect.isInfiniteDuration()) {
                time = "\u221E";
            } else {
                int ticks = effect.getDuration();
                int totalSec = ticks / 20;
                time = String.format("%d:%02d", totalSec / 60, totalSec % 60);
            }

            String text = name + "  " + time;
            graphics.drawString(mc.font, text, x + 7, y + i * lineHeight, 0xFFFFFFFF);
            maxWidth = Math.max(maxWidth, mc.font.width(text) + 7);
        }

        this.width = maxWidth;
        this.height = effects.size() * lineHeight;
    }
}
