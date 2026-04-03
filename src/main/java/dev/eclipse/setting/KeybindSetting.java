package dev.eclipse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, String description) {
        super(name, description, -1);
    }

    public boolean isUnbound() {
        return get() == -1;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        try {
            set(element.getAsInt());
        } catch (RuntimeException ignored) {
        }
    }
}
