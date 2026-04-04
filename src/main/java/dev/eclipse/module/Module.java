package dev.eclipse.module;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.eclipse.EclipseClient;
import dev.eclipse.config.ConfigManager;
import dev.eclipse.setting.Setting;
import dev.eclipse.util.NotificationHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private int keybind;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String name, String description, Category category, int defaultKeybind) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keybind = defaultKeybind;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) {
            onEnable();
            EclipseClient.getInstance().getEventBus().subscribe(this);
        } else {
            EclipseClient.getInstance().getEventBus().unsubscribe(this);
            onDisable();
        }
        NotificationHelper.notify(name + (enabled ? " enabled" : " disabled"));
        ConfigManager.getInstance().saveModules();
    }

    /** Disables without toast; used by panic / bulk disable. */
    public void forceDisable() {
        if (!enabled) {
            return;
        }
        enabled = false;
        EclipseClient.getInstance().getEventBus().unsubscribe(this);
        onDisable();
        ConfigManager.getInstance().saveModules();
    }

    protected void onEnable() {}

    protected void onDisable() {}

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isActive() {
        return enabled;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public int getKeybind() {
        return keybind;
    }

    public void setKeybind(int keybind) {
        this.keybind = keybind;
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    protected <T> Setting<T> addSetting(Setting<T> setting) {
        settings.add(setting);
        return setting;
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("enabled", enabled);
        o.addProperty("keybind", keybind);
        JsonArray arr = new JsonArray();
        for (Setting<?> s : settings) {
            JsonObject so = new JsonObject();
            so.addProperty("name", s.getName());
            so.add("value", s.toJson());
            arr.add(so);
        }
        o.add("settings", arr);
        return o;
    }

    public void fromJson(JsonObject obj) {
        if (obj.has("keybind")) {
            keybind = obj.get("keybind").getAsInt();
        }
        if (obj.has("settings") && obj.get("settings").isJsonArray()) {
            JsonArray arr = obj.getAsJsonArray("settings");
            for (JsonElement e : arr) {
                JsonObject so = e.getAsJsonObject();
                String n = so.get("name").getAsString();
                JsonElement val = so.get("value");
                for (Setting<?> s : settings) {
                    if (s.getName().equals(n)) {
                        s.fromJson(val);
                        break;
                    }
                }
            }
        }
        if (obj.has("enabled")) {
            boolean newEnabled = obj.get("enabled").getAsBoolean();
            if (newEnabled != enabled) {
                enabled = newEnabled;
                if (enabled) {
                    onEnable();
                    EclipseClient.getInstance().getEventBus().subscribe(this);
                } else {
                    EclipseClient.getInstance().getEventBus().unsubscribe(this);
                    onDisable();
                }
            }
        }
    }

    public String getDisplayInfo() {
        return null;
    }
}
