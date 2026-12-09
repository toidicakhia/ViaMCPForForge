# ViaMCPForForge
A Minecraft Forge mod for **1.8.9** that allows you to connect to servers running any version from **1.8.x to 26.3**.

Built on top of [ViaMCP](https://github.com/ViaVersionMCP/ViaMCP) by FlorianMichael, integrating [ViaVersion](https://github.com/ViaVersion/ViaVersion), [ViaBackwards](https://github.com/ViaVersion/ViaBackwards), and [ViaRewind](https://github.com/ViaVersion/ViaRewind) for comprehensive protocol translation.

### Why ViaMCPForForge?
ViaForge has known issues such as anticheats flagging clients on version changes to 1.17 and above, and lack of custom packet support. ViaMCPForForge addresses these limitations.

### Requirements
- Minecraft **1.8.9**
- Forge **11.15.1.2318-1.8.9**
- Java **8** or newer

### Supported Server Versions
1.8.x → 26.3 (50 versions)

### Installation
1. Install [Minecraft Forge 11.15.1.2318 for 1.8.9](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.8.9.html)
2. Download the latest `viamcpforforge-*.jar` from [Actions](https://github.com/toidicakhia/ViaMCPForForge/actions)
3. Place the jar into your `.minecraft/mods` folder
4. Launch the game — use the in-game protocol selector to choose your target server version

### Building from Source
Requires **Java 17 or newer** to build (Gradle 9.9.3). The build toolchain uses `jvmdowngrader` to produce a Java 8-compatible jar.
```bash
git clone https://github.com/toidicakhia/ViaMCPForForge.git
cd ViaMCPForForge
./gradlew build
```
The output jar will be at `build/libs/viamcpforforge-*.jar`.

### Credits
- [FlorianMichael](https://github.com/FlorianMichael) — [ViaMCP](https://github.com/ViaVersionMCP/ViaMCP) and transaction fix
- [ViaVersion Team](https://github.com/ViaVersion) — [ViaVersion](https://github.com/ViaVersion/ViaVersion), [ViaBackwards](https://github.com/ViaVersion/ViaBackwards), [ViaRewind](https://github.com/ViaVersion/ViaRewind)
- [Aspw](https://github.com/Aspw-w) — fixes from [ViaForgePlus](https://github.com/Aspw-w/ViaForgePlus)
- Fyxar — 1.17 transaction fix
- [toidicakhia](https://github.com/toidicakhia) — Mixin code and Forge integration

### License
This project is licensed under the [GNU General Public License v3.0](LICENSE).