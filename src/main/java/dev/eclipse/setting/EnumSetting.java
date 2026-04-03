package dev.eclipse.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class EnumSetting<E extends Enum<E>> extends Setting<E> {
    private final Class<E> enumClass;

    public EnumSetting(String name, String description, E defaultValue, Class<E> enumClass) {
        super(name, description, defaultValue);
        this.enumClass = enumClass;
    }

    public Class<E> getEnumClass() {
        return enumClass;
    }

    public E[] getValues() {
        return enumClass.getEnumConstants();
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get().name());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        try {
            set(Enum.valueOf(enumClass, element.getAsString()));
        } catch (IllegalArgumentException ignored) {
            // keep current value
        } catch (RuntimeException ignored) {
            // malformed element
        }
    }
}
