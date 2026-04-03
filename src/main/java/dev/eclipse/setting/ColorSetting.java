package dev.eclipse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.Color;

public class ColorSetting extends Setting<Color> {
    public ColorSetting(String name, String description, Color defaultValue) {
        super(name, description, defaultValue);
    }

    public int getRed() {
        return get().getRed();
    }

    public int getGreen() {
        return get().getGreen();
    }

    public int getBlue() {
        return get().getBlue();
    }

    public int getAlpha() {
        return get().getAlpha();
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get().getRGB());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        try {
            set(new Color(element.getAsInt(), true));
        } catch (RuntimeException ignored) {
        }
    }
}
