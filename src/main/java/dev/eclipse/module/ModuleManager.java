package dev.eclipse.module;

import dev.eclipse.module.combat.*;
import dev.eclipse.module.movement.*;
import dev.eclipse.module.render.Animations;
import dev.eclipse.module.render.BlockHighlight;
import dev.eclipse.module.render.BreadCrumbs;
import dev.eclipse.module.render.BreakESP;
import dev.eclipse.module.render.CameraClip;
import dev.eclipse.module.render.Chams;
import dev.eclipse.module.render.CustomFOV;
import dev.eclipse.module.render.ESP;
import dev.eclipse.module.render.FreeCam;
import dev.eclipse.module.render.FreeLook;
import dev.eclipse.module.render.Fullbright;
import dev.eclipse.module.render.HandView;
import dev.eclipse.module.render.Hitmarkers;
import dev.eclipse.module.render.HoleESP;
import dev.eclipse.module.render.LogoutSpots;
import dev.eclipse.module.render.Nametags;
import dev.eclipse.module.render.NoRender;
import dev.eclipse.module.render.RangeCircle;
import dev.eclipse.module.render.StorageESP;
import dev.eclipse.module.render.TimeChanger;
import dev.eclipse.module.render.Tracers;
import dev.eclipse.module.render.Trajectories;
import dev.eclipse.module.render.Xray;
import dev.eclipse.module.render.Zoom;

import dev.eclipse.module.misc.*;
import dev.eclipse.module.player.*;
import dev.eclipse.module.world.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.lwjgl.glfw.GLFW;

public final class ModuleManager {

    private static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {}

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        // Render modules
        modules.add(new ESP());
        modules.add(new StorageESP());
        modules.add(new HoleESP());
        modules.add(new Tracers());
        modules.add(new Nametags());
        modules.add(new Xray());
        modules.add(new Fullbright());
        modules.add(new Chams());
        modules.add(new FreeCam());
        modules.add(new CameraClip());
        modules.add(new NoRender());
        modules.add(new Trajectories());
        modules.add(new BlockHighlight());
        modules.add(new BreakESP());
        modules.add(new LogoutSpots());
        modules.add(new Zoom());
        modules.add(new CustomFOV());
        modules.add(new Animations());
        modules.add(new TimeChanger());
        modules.add(new HandView());
        modules.add(new Hitmarkers());
        modules.add(new RangeCircle());
        modules.add(new FreeLook());
        modules.add(new BreadCrumbs());
        modules.add(new ClickGuiModule());
        modules.add(new HUDEditorModule());

        // Combat modules
        modules.add(new KillAura());
        modules.add(new AutoCrystal());
        modules.add(new BedAura());
        modules.add(new AnchorAura());
        modules.add(new Surround());
        modules.add(new HoleFill());
        modules.add(new AutoTotem());
        modules.add(new Velocity());
        modules.add(new Criticals());
        modules.add(new Reach());
        modules.add(new AimAssist());
        modules.add(new AutoArmor());
        modules.add(new Offhand());
        modules.add(new AutoTrap());
        modules.add(new BowAimbot());
        modules.add(new TriggerBot());
        modules.add(new BowSpam());
        modules.add(new AutoCity());
        modules.add(new PopCounter());
        modules.add(new AutoWeb());
        modules.add(new AntiSurround());
        modules.add(new SelfWeb());
        modules.add(new AutoGap());

        // Movement modules
        modules.add(new Sprint());
        modules.add(new Speed());
        modules.add(new Flight());
        modules.add(new ElytraFly());
        modules.add(new Step());
        modules.add(new NoFall());
        modules.add(new NoSlow());
        modules.add(new LongJump());
        modules.add(new Jesus());
        modules.add(new SafeWalk());
        modules.add(new Strafe());
        modules.add(new AntiVoid());
        modules.add(new Phase());
        modules.add(new Scaffold());
        modules.add(new BoatFly());
        modules.add(new EntitySpeed());
        modules.add(new AntiLevitation());
        modules.add(new Parkour());
        modules.add(new TickShift());
        modules.add(new ElytraTweaks());

        // Player modules
        modules.add(new AutoEat());
        modules.add(new AutoTool());
        modules.add(new AutoFish());
        modules.add(new FastPlace());
        modules.add(new FastBreak());
        modules.add(new AntiHunger());
        modules.add(new NoRotate());
        modules.add(new AutoRespawn());
        modules.add(new ChestStealer());
        modules.add(new InventorySorter());
        modules.add(new AutoWalk());
        modules.add(new Blink());
        modules.add(new FakeLag());
        modules.add(new PacketMine());
        modules.add(new Rotation());
        modules.add(new HotbarReplenish());
        modules.add(new MultiTask());
        modules.add(new InventoryMove());
        modules.add(new AutoEXP());
        modules.add(new XCarry());
        modules.add(new InventoryCleaner());
        modules.add(new GhostHand());

        // World modules
        modules.add(new Nuker());
        modules.add(new AutoSign());
        modules.add(new AutoBuild());
        modules.add(new Timer());
        modules.add(new StashFinder());
        modules.add(new NewChunks());
        modules.add(new Ambience());
        modules.add(new AutoMine());
        modules.add(new AirPlace());
        modules.add(new ForcePlace());
        modules.add(new LiquidInteract());
        modules.add(new AutoTunnel());

        // Misc modules
        modules.add(new FakePlayer());
        modules.add(new MiddleClickFriend());
        modules.add(new AutoDisconnect());
        modules.add(new AntiAFK());
        modules.add(new ChatSuffix());
        modules.add(new Spammer());
        modules.add(new AutoReconnect());
        modules.add(new NameProtect());
        modules.add(new SkinBlinker());
        modules.add(new PacketLogger());
        modules.add(new ClickTP());
        modules.add(new AntiSpam());
        modules.add(new PingSpoof());
        modules.add(new PortalGodMode());
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public Module getModule(String name) {
        Objects.requireNonNull(name, "name");
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    public Module getModule(Class<? extends Module> clazz) {
        Objects.requireNonNull(clazz, "clazz");
        for (Module m : modules) {
            if (clazz.isInstance(m)) {
                return m;
            }
        }
        return null;
    }

    public List<Module> getModulesByCategory(Category cat) {
        Objects.requireNonNull(cat, "cat");
        return modules.stream().filter(m -> m.getCategory() == cat).collect(Collectors.toList());
    }

    public void onKeyPress(int key) {
        for (Module m : modules) {
            int kb = m.getKeybind();
            if (kb != GLFW.GLFW_KEY_UNKNOWN && kb != -1 && kb == key) {
                m.toggle();
            }
        }
    }
}
