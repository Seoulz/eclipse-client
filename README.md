# Eclipse Client

A full-featured Minecraft utility mod for **Minecraft 1.21.1** on **Fabric**.

**117 modules** | **16 HUD elements** | **11 commands** | Polished ClickGUI with animations

---

## Features

### Combat (23 modules)
KillAura, AutoCrystal, BedAura, AnchorAura, Surround, HoleFill, AutoTotem, Velocity, Criticals, Reach, AimAssist, AutoArmor, Offhand, AutoTrap, BowAimbot, **TriggerBot**, **BowSpam**, **AutoCity**, **PopCounter**, **AutoWeb**, **AntiSurround**, **SelfWeb**, **AutoGap**

### Movement (20 modules)
Sprint, Speed, Flight, ElytraFly, Step, NoFall, NoSlow, LongJump, Jesus, SafeWalk, Strafe, AntiVoid, Phase, Scaffold, BoatFly, EntitySpeed, **AntiLevitation**, **Parkour**, **TickShift**, **ElytraTweaks**

### Render (26 modules)
ESP, StorageESP, HoleESP, Tracers, Nametags, Xray, Fullbright, Chams, FreeCam, CameraClip, NoRender, Trajectories, BlockHighlight, BreakESP, LogoutSpots, Zoom, CustomFOV, Animations, TimeChanger, HandView, **Hitmarkers**, **RangeCircle**, **FreeLook**, **BreadCrumbs**, ClickGUI, HUDEditor

### Player (22 modules)
AutoEat, AutoTool, AutoFish, FastPlace, FastBreak, AntiHunger, NoRotate, AutoRespawn, ChestStealer, InventorySorter, AutoWalk, Blink, FakeLag, PacketMine, Rotation, **HotbarReplenish**, **MultiTask**, **InventoryMove**, **AutoEXP**, **XCarry**, **InventoryCleaner**, **GhostHand**

### World (12 modules)
Nuker, AutoSign, AutoBuild, Timer, StashFinder, NewChunks, Ambience, AutoMine, **AirPlace**, **ForcePlace**, **LiquidInteract**, **AutoTunnel**

### Misc (14 modules)
FakePlayer, MiddleClickFriend, AutoDisconnect, AntiAFK, ChatSuffix, Spammer, AutoReconnect, NameProtect, SkinBlinker, PacketLogger, ClickTP, **AntiSpam**, **PingSpoof**, **PortalGodMode**

### HUD Elements
Watermark, ArrayList (animated), Coordinates, FPS, TPS, Speed, Armor, Potion Timers, Inventory Viewer, Compass, Server Info, Notifications (toast system), **TotemPops** (pop list), **Keystrokes**, **Ping**, **Biome**

### Commands
`.toggle`, `.bind`, `.prefix`, `.friend`, `.help`, `.hclip`, `.vclip`, `.config`, `.waypoint`, **`.panic`**, **`.peek`**

---

## Requirements

| Software | Version | Download |
|----------|---------|----------|
| **Java JDK** | **21** (LTS) | [adoptium.net](https://adoptium.net/) — Temurin 21 |
| **Minecraft** | **1.21.1** | Official Minecraft Launcher |
| **Fabric Loader** | **0.16.9** (see `gradle.properties`) | [fabricmc.net/use/installer](https://fabricmc.net/use/installer/) |
| **Fabric API** | Matches **1.21.1** (see `gradle.properties`) | [modrinth.com/mod/fabric-api](https://modrinth.com/mod/fabric-api) |

**Why Java?** Minecraft uses its own bundled runtime to *play* the game. Building this mod from source needs a **JDK** on your PC (Gradle compiles the code). Any vendor is fine (Eclipse Temurin, Microsoft Build of OpenJDK, etc.); the README uses Temurin as an example.

---

## Installing Java (Windows, Eclipse Temurin MSI)

When the installer asks which features to install:

| Option | Recommendation |
|--------|------------------|
| **Modify PATH variable** | **Enable** — so `java` and `javac` work in Command Prompt |
| **Set or override JAVA_HOME variable** | **Enable** — so Gradle and IDEs find the JDK |
| **Associate .jar** | Optional — only if you want double‑click to run `.jar` files with Java |
| **JavaSoft (Oracle) registry keys** | Optional — not required for Gradle/Fabric |

If a feature shows a tree icon, choose **“Entire feature will be installed on local hard drive”** so it is actually turned on.

After install, open a **new** Command Prompt and verify:

```cmd
java -version
echo %JAVA_HOME%
```

You should see **Java 21** and a folder path under `Program Files` (or similar).

---

## Building (Windows)

From the **repository root** (the folder that contains `gradlew.bat` and `build.gradle`):

```cmd
cd path\to\eclipse-client
gradlew.bat build
```

Output JAR:

`build\libs\eclipse-client-1.0.0.jar`

This repo includes the **Gradle Wrapper** (`gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar`), so you do **not** need to install Gradle separately for a normal build.

### Building (macOS / Linux)

```bash
cd eclipse-client
chmod +x gradlew   # once, if needed
./gradlew build
```

---

## Installing Fabric and playing

1. Install **Fabric Loader** for **Minecraft 1.21.1** using the [Fabric installer](https://fabricmc.net/use/installer/).
2. Download **Fabric API** for **1.21.1** from [Modrinth](https://modrinth.com/mod/fabric-api) (version must match the game, e.g. `0.116.x+1.21.1`).
3. Copy `eclipse-client-1.0.0.jar` and `fabric-api-….jar` into your mods folder:

   - **Windows:** `%APPDATA%\.minecraft\mods\`
   - **macOS:** `~/Library/Application Support/minecraft/mods/`

4. Launch the **Fabric** profile for **1.21.1** in the launcher.

---

## Troubleshooting builds

### `Cannot use Mojang mappings in a non-obfuscated environment`

That comes from **Fabric Loom** when the **Minecraft version + Loom version** in `gradle.properties` do not match a valid obfuscated release the toolchain expects. This project targets **1.21.1** with **Loom 1.7**; use the versions committed in the repo and run `gradlew.bat build` again after `git pull`.

### `gradlew.bat` is not recognized / wrapper errors

- Run commands from the folder that contains `gradlew.bat`.
- Ensure `gradle\wrapper\gradle-wrapper.jar` is present (it is committed in this repo). If you downloaded a ZIP that omitted it, clone from Git or re-download the repo.

### Still stuck?

Paste the **full** error from the terminal (or run `gradlew.bat build --stacktrace`) when asking for help.

---

## Keybinds

| Key | Action |
|-----|--------|
| **RIGHT SHIFT** | Open ClickGUI |
| **` (backtick)** | Open HUD Editor |

## Chat Commands

| Command | Description |
|---------|-------------|
| `.help` | List all commands |
| `.toggle <module>` | Toggle a module on/off |
| `.bind <module> <key>` | Set a keybind |
| `.friend add <name>` | Add a friend |
| `.friend list` | List friends |
| `.wp add <name>` | Create waypoint at current position |
| `.wp list` | List all waypoints |
| `.config save` | Save current config |
| `.config load` | Load saved config |
| `.panic` | Instantly disable all modules |
| `.peek` | Show contents of held container (shulker, bundle) |

---

## Intended Use

This client is designed for use on **anarchy servers** (like 2b2t) where utility mods are permitted, and for **single-player** worlds. Always check server rules before using.

---

## License

GPL-3.0
