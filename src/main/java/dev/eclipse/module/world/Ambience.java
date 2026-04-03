package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.multiplayer.ClientLevel;

public class Ambience extends Module {

    public enum Weather { CLEAR, RAIN, THUNDER }

    private final EnumSetting<Weather> weather = addSetting(
            new EnumSetting<>("Weather", "Override weather", Weather.CLEAR, Weather.class));
    private final IntSetting time = addSetting(
            new IntSetting("Time", "Override time (-1 to disable)", -1, -1, 24000));

    public Ambience() {
        super("Ambience", "Overrides client-side weather and time", Category.WORLD, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        ClientLevel level = PlayerUtil.mc().level;

        switch (weather.get()) {
            case CLEAR -> {
                level.setRainLevel(0f);
                level.setThunderLevel(0f);
            }
            case RAIN -> {
                level.setRainLevel(1f);
                level.setThunderLevel(0f);
            }
            case THUNDER -> {
                level.setRainLevel(1f);
                level.setThunderLevel(1f);
            }
        }

        if (time.get() >= 0) {
            level.setDayTime(time.get());
        }
    }

    @Override
    public String getDisplayInfo() {
        return weather.get().name();
    }
}
