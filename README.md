# ViaMCPForForge
A Minecraft Forge mod for **1.8.9** that allows you to connect to servers running any version from **1.8.x to 26.3**.

Built on top of [ViaMCP](https://github.com/ViaVersionMCP/ViaMCP) by FlorianMichael, integrating [ViaVersion](https://github.com/ViaVersion/ViaVersion), [ViaBackwards](https://github.com/ViaVersion/ViaBackwards), and [ViaRewind](https://github.com/ViaVersion/ViaRewind) for comprehensive protocol translation.

### Why ViaMCPForForge?
ViaForge has known issues such as anticheats flagging clients on version changes to 1.17 and above, and lack of custom packet support. ViaMCPForForge addresses these limitations.

### Ports from upstream ViaMCP
The client-side fixes from the [ViaMCP](https://github.com/ViaVersionMCP/ViaMCP) README are implemented as mixins:
- Attack order fix (`Minecraft.clickMouse`, `EntityPlayerSP.swingItem`)
- GrimAC PacketOrderB fix: raw 1.9 swing packet instead of the swing packet ViaRewind queues until the next movement packet (`AttackOrder.send1_9Animation`)
- Block sound fixes (`ItemBlock.onItemUse`, `World.destroyBlock`)
- Transaction fixes for 1.17+ (`S32`/`C0FPacketConfirmTransaction`, `NetHandlerPlayClient.handleConfirmTransaction`)
- SequenceId fix for 1.19+ (`PlayerControllerMP` dig/place/use packets carry an incrementing sequence id)
- Hypixel join fix: login `HELLO` rewrite plus `minecraft:brand`/`CLIENT_INFORMATION` packets during the configuration phase (sent once per connection, not every tick)
- 26.2 attributes fix: `air_drag_modifier`, `friction_modifier` and `bounciness` captured from `UPDATE_ATTRIBUTES` are used in place of the hard-coded 1.8 constants (0.98 / 0.91) for the local player

Intentionally not ported, because the bundled Via* libraries (>= 5.12 / ViaRewind 4.2) already handle them:
- Teleport confirmation for 1.9+ (ViaRewind queues pending teleports and confirms them itself; the upstream `fixTeleportId` uses a removed ViaRewind API)
- Client tick end for 1.21.2+ (ViaBackwards sends `CLIENT_TICK_END` automatically)
- 1.17 cursor item fix (removed upstream: the ViaVersion storage class it relied on is broken)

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