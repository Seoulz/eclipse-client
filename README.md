# Eclipse Client

A full-featured Minecraft utility mod for **Minecraft 26.1** on **Fabric**.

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
| **Java JDK** | 25 or newer | [adoptium.net](https://adoptium.net/) |
| **Minecraft** | 26.1 | Official Minecraft Launcher |
| **Fabric Loader** | 0.18.5+ | [fabricmc.net/use/installer](https://fabricmc.net/use/installer/) |
| **Fabric API** | For MC 26.1 | [modrinth.com/mod/fabric-api](https://modrinth.com/mod/fabric-api) |

---

## Installation (Windows)

### 1. Install Java 25

1. Go to **https://adoptium.net/**
2. Click **Latest LTS** or find **JDK 25** for **Windows x64**
3. Download the **`.msi`** installer
4. Run it -- **CHECK** these boxes during install:
   - "Set JAVA_HOME variable"
   - "Add to PATH"
5. Open a **new** Command Prompt and type:
   ```
   java -version
   ```
   You should see version 25.

### 2. Build Eclipse Client

Open Command Prompt in the `eclipse-client` folder:

```cmd
cd eclipse-client
gradlew.bat build
```

The mod JAR will be at: `build\libs\eclipse-client-1.0.0.jar`

If `gradlew.bat` does not exist, first install Gradle 9.4:
1. Download from https://gradle.org/releases/
2. Extract to `C:\Gradle\gradle-9.4`
3. Add `C:\Gradle\gradle-9.4\bin` to your system PATH
4. Open a new Command Prompt and run:
   ```cmd
   cd eclipse-client
   gradle wrapper --gradle-version 9.4
   gradlew.bat build
   ```

### 3. Install Fabric Loader

1. Go to **https://fabricmc.net/use/installer/**
2. Download the installer (Universal `.jar`)
3. Double-click it
4. Select **Minecraft 26.1** and click **Install**

### 4. Install the Mod

Copy these two files into your mods folder:

```
%APPDATA%\.minecraft\mods\
```

- `eclipse-client-1.0.0.jar` (from build/libs/)
- `fabric-api-xxx.jar` (downloaded from Modrinth)

### 5. Launch

1. Open the **Minecraft Launcher**
2. Select the **fabric-loader-26.1** profile
3. Click **Play**

---

## Installation (macOS)

```bash
# Install Java 25
brew install --cask temurin

# Build
cd eclipse-client
gradle wrapper --gradle-version 9.4
./gradlew build

# Install
cp build/libs/eclipse-client-1.0.0.jar ~/.minecraft/mods/
```

Also install Fabric Loader and Fabric API as described above.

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
