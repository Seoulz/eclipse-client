package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;

public class Spammer extends Module {

    private final StringSetting message = addSetting(
            new StringSetting("Message", "Message to spam", "Eclipse Client"));
    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Delay between messages in ms", 5000, 1000, 30000));

    private final TimerUtil timer = new TimerUtil();

    public Spammer() {
        super("Spammer", "Sends chat messages at intervals", Category.MISC, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        if (!timer.hasElapsed(delay.get())) return;

        timer.reset();
        String msg = message.get();
        if (!msg.isEmpty() && PlayerUtil.mc().getConnection() != null) {
            PlayerUtil.mc().getConnection().sendChat(msg);
        }
    }

    @Override
    public String getDisplayInfo() {
        return delay.get() + "ms";
    }
}
