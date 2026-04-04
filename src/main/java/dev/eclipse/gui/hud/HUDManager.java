package dev.eclipse.gui.hud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.eclipse.gui.hud.elements.ArmorElement;
import dev.eclipse.gui.hud.elements.ArrayListElement;
import dev.eclipse.gui.hud.elements.BiomeElement;
import dev.eclipse.gui.hud.elements.CompassElement;
import dev.eclipse.gui.hud.elements.CoordinatesElement;
import dev.eclipse.gui.hud.elements.FPSElement;
import dev.eclipse.gui.hud.elements.InventoryViewerElement;
import dev.eclipse.gui.hud.elements.KeystrokesElement;
import dev.eclipse.gui.hud.elements.NotificationElement;
import dev.eclipse.gui.hud.elements.PingElement;
import dev.eclipse.gui.hud.elements.PopCounterElement;
import dev.eclipse.gui.hud.elements.PotionTimerElement;
import dev.eclipse.gui.hud.elements.ServerInfoElement;
import dev.eclipse.gui.hud.elements.SpeedElement;
import dev.eclipse.gui.hud.elements.TPSElement;
import dev.eclipse.gui.hud.elements.WatermarkElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HUDManager {

    private static final HUDManager INSTANCE = new HUDManager();

    private final List<HUDElement> elements = new ArrayList<>();

    private HUDManager() {}

    public static HUDManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        elements.add(new WatermarkElement());
        elements.add(new ArrayListElement());
        elements.add(new FPSElement());
        elements.add(new TPSElement());
        elements.add(new CoordinatesElement());
        elements.add(new SpeedElement());
        elements.add(new ArmorElement());
        elements.add(new PotionTimerElement());
        elements.add(new InventoryViewerElement());
        elements.add(new CompassElement());
        elements.add(new ServerInfoElement());
        elements.add(new NotificationElement());
        elements.add(new PopCounterElement());
        elements.add(new KeystrokesElement());
        elements.add(new PingElement());
        elements.add(new BiomeElement());
    }

    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.screen instanceof HUDEditorScreen) return;

        for (HUDElement element : elements) {
            if (element.isEnabled()) {
                element.render(graphics, tickDelta);
            }
        }
    }

    public List<HUDElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public HUDElement getElement(String name) {
        for (HUDElement element : elements) {
            if (element.getName().equalsIgnoreCase(name)) {
                return element;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends HUDElement> T getElement(Class<T> clazz) {
        for (HUDElement element : elements) {
            if (clazz.isInstance(element)) {
                return (T) element;
            }
        }
        return null;
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        JsonArray arr = new JsonArray();
        for (HUDElement element : elements) {
            arr.add(element.toJson());
        }
        obj.add("elements", arr);
        return obj;
    }

    public void fromJson(JsonObject obj) {
        if (obj == null || !obj.has("elements")) return;
        JsonArray arr = obj.getAsJsonArray("elements");
        for (JsonElement e : arr) {
            if (!e.isJsonObject()) continue;
            JsonObject eo = e.getAsJsonObject();
            if (!eo.has("name")) continue;
            String name = eo.get("name").getAsString();
            HUDElement element = getElement(name);
            if (element != null) {
                element.fromJson(eo);
            }
        }
    }
}
