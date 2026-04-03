package dev.eclipse;

import dev.eclipse.command.CommandManager;
import dev.eclipse.config.ConfigManager;
import dev.eclipse.event.EventBus;
import dev.eclipse.gui.hud.HUDManager;
import dev.eclipse.gui.hud.HUDRenderListener;
import dev.eclipse.module.ModuleManager;
import dev.eclipse.util.RotationManager;
import dev.eclipse.util.WaypointManager;
import net.fabricmc.api.ClientModInitializer;

public class EclipseClient implements ClientModInitializer {

    private static EclipseClient instance;
    private final EventBus eventBus = new EventBus();
    private final RotationManager rotationManager = RotationManager.getInstance();

    public EclipseClient() {
        instance = this;
    }

    public static EclipseClient getInstance() {
        return instance;
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public RotationManager getRotationManager() {
        return rotationManager;
    }

    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance().init();
        CommandManager.getInstance().init();
        HUDManager.getInstance().init();
        ConfigManager.getInstance().init();
        eventBus.subscribe(new HUDRenderListener());
        eventBus.subscribe(rotationManager);
        eventBus.subscribe(WaypointManager.getInstance());
    }
}
