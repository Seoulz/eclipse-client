package dev.eclipse.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.eclipse.gui.hud.HUDManager;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;
import dev.eclipse.util.WaypointManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;

public final class ConfigManager {

    private static final ConfigManager INSTANCE = new ConfigManager();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private File configDir;
    private final Set<String> friends = new LinkedHashSet<>();

    private ConfigManager() {}

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    public File getConfigDir() {
        return configDir;
    }

    public void init() {
        this.configDir = new File(Minecraft.getInstance().gameDirectory, "eclipse");
        if (!configDir.exists() && !configDir.mkdirs()) {
            throw new IllegalStateException("Failed to create config directory: " + configDir.getAbsolutePath());
        }
        loadAll();
    }

    public void saveAll() {
        saveModules();
        saveFriends();
        saveWaypoints();
        saveGui();
    }

    public void loadAll() {
        loadModules();
        loadFriends();
        loadWaypoints();
        loadGui();
    }

    public void saveModules() {
        JsonArray array = new JsonArray();
        for (Module module : ModuleManager.getInstance().getModules()) {
            array.add(module.toJson());
        }
        try {
            writeJson(new File(configDir, "modules.json"), array);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save modules", e);
        }
    }

    public void loadModules() {
        File file = new File(configDir, "modules.json");
        JsonElement root = readJson(file);
        if (root == null || !root.isJsonArray()) {
            return;
        }
        JsonArray array = root.getAsJsonArray();
        for (JsonElement e : array) {
            if (!e.isJsonObject()) {
                continue;
            }
            JsonObject obj = e.getAsJsonObject();
            if (!obj.has("name")) {
                continue;
            }
            String name = obj.get("name").getAsString();
            Module module = ModuleManager.getInstance().getModule(name);
            if (module != null) {
                module.fromJson(obj);
            }
        }
    }

    public void saveFriends() {
        JsonArray array = new JsonArray();
        for (String name : friends) {
            array.add(new JsonPrimitive(name));
        }
        try {
            writeJson(new File(configDir, "friends.json"), array);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save friends", e);
        }
    }

    public void loadFriends() {
        friends.clear();
        File file = new File(configDir, "friends.json");
        JsonElement root = readJson(file);
        if (root == null || !root.isJsonArray()) {
            return;
        }
        for (JsonElement e : root.getAsJsonArray()) {
            if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
                friends.add(e.getAsString());
            }
        }
    }

    public void saveWaypoints() {
        JsonArray array = WaypointManager.getInstance().toJson();
        try {
            writeJson(new File(configDir, "waypoints.json"), array);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save waypoints", e);
        }
    }

    public void loadWaypoints() {
        File file = new File(configDir, "waypoints.json");
        JsonElement root = readJson(file);
        if (root == null || !root.isJsonArray()) {
            return;
        }
        WaypointManager.getInstance().fromJson(root.getAsJsonArray());
    }

    public void saveProfile(String name) {
        Objects.requireNonNull(name, "name");
        if (!isValidProfileName(name)) {
            throw new IllegalArgumentException("Invalid profile name: " + name);
        }
        File profilesDir = new File(configDir, "profiles");
        JsonArray array = new JsonArray();
        for (Module module : ModuleManager.getInstance().getModules()) {
            array.add(module.toJson());
        }
        try {
            writeJson(new File(profilesDir, name + ".json"), array);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save profile: " + name, e);
        }
    }

    public void loadProfile(String name) {
        Objects.requireNonNull(name, "name");
        if (!isValidProfileName(name)) {
            throw new IllegalArgumentException("Invalid profile name: " + name);
        }
        File file = new File(new File(configDir, "profiles"), name + ".json");
        JsonElement root = readJson(file);
        if (root == null || !root.isJsonArray()) {
            return;
        }
        JsonArray array = root.getAsJsonArray();
        for (JsonElement e : array) {
            if (!e.isJsonObject()) {
                continue;
            }
            JsonObject obj = e.getAsJsonObject();
            if (!obj.has("name")) {
                continue;
            }
            String moduleName = obj.get("name").getAsString();
            Module module = ModuleManager.getInstance().getModule(moduleName);
            if (module != null) {
                module.fromJson(obj);
            }
        }
    }

    public List<String> getProfiles() {
        File profilesDir = new File(configDir, "profiles");
        if (!profilesDir.isDirectory()) {
            return List.of();
        }
        File[] files = profilesDir.listFiles((dir, n) -> n.endsWith(".json"));
        if (files == null) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (File f : files) {
            String n = f.getName();
            names.add(n.substring(0, n.length() - ".json".length()));
        }
        Collections.sort(names);
        return Collections.unmodifiableList(names);
    }

    public boolean deleteProfile(String name) {
        Objects.requireNonNull(name, "name");
        if (!isValidProfileName(name)) {
            return false;
        }
        File file = new File(new File(configDir, "profiles"), name + ".json");
        return file.exists() && file.delete();
    }

    private static boolean isValidProfileName(String name) {
        if (name.isEmpty()) {
            return false;
        }
        if (name.contains("..") || name.indexOf('/') >= 0 || name.indexOf('\\') >= 0) {
            return false;
        }
        return true;
    }

    public void saveGui() {
        JsonObject obj = HUDManager.getInstance().toJson();
        try {
            writeJson(new File(configDir, "gui.json"), obj);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save gui", e);
        }
    }

    public void loadGui() {
        File file = new File(configDir, "gui.json");
        JsonElement root = readJson(file);
        if (root != null && root.isJsonObject()) {
            HUDManager.getInstance().fromJson(root.getAsJsonObject());
        }
    }

    public void addFriend(String name) {
        Objects.requireNonNull(name, "name");
        if (!name.isEmpty()) {
            friends.add(name);
        }
    }

    public void removeFriend(String name) {
        Objects.requireNonNull(name, "name");
        friends.remove(name);
    }

    public boolean isFriend(String name) {
        return name != null && friends.contains(name);
    }

    public Set<String> getFriends() {
        return Collections.unmodifiableSet(friends);
    }

    public void writeJson(File file, JsonElement element) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            gson.toJson(element, writer);
        }
    }

    public JsonElement readJson(File file) {
        if (!file.exists()) {
            return null;
        }
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        } catch (IOException | JsonParseException e) {
            return null;
        }
    }
}
