# DiolezzAnchorOptimizer

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.x-brightgreen?style=flat-square)
![Fabric](https://img.shields.io/badge/Loader-Fabric-blue?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client--Side-orange?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

> A lightweight client-side Fabric mod that optimizes Respawn Anchor packet sequencing for high-latency PvP players.

---

## 🔥 What is this mod?

If you play PvP with **high ping (100ms+)**, you've probably noticed that using **Respawn Anchors** feels sluggish and unreliable compared to players with low latency. This is **not a server issue** — it's caused by artificial client-side delays that Minecraft adds before sending interaction packets to the server.

**DiolezzAnchorOptimizer** removes those unnecessary client-side stalls specifically for Respawn Anchor interactions, ensuring your packets are sent to the server the moment you click — just like a 0ms player experiences by default.

---

## ⚙️ What does it actually do?

Vanilla Minecraft has two client-side delays that hurt high-ping players:

| Delay | Field | Effect |
|---|---|---|
| Interaction cooldown | `blockBreakingCooldown` | Suppresses the interact packet for 1 tick after certain actions |
| Item use cooldown | `itemUseCooldown` | Adds a cosmetic arm-swing stall (~50ms) before dispatching the right-click packet |

For a player with **20ms ping**, these are barely noticeable. For a player with **200ms+ ping**, these delays **stack on top of real network latency** and cause visible desync, missed detonations, and failed charges.

This mod patches both delays **only when interacting with a Respawn Anchor**, so your client sends packets immediately on click.

---

## ✅ Is this fair / allowed?

Yes. Here is what this mod does **NOT** do:

- ❌ No automation or macros
- ❌ No multiple packets per click
- ❌ No bypassing server-side cooldowns or validation
- ❌ No modifications to any block other than Respawn Anchors
- ❌ No advantage over a low-ping player — it simply levels the playing field

The server **always** validates every interaction independently. This mod only affects *when* your client dispatches the packet, not what the server accepts. It is the Respawn Anchor equivalent of popular End Crystal optimizer mods.

---

## 📦 Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.x
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and place it in your `mods` folder
3. Drop `DiolezzAnchorOptimizer` into your `mods` folder
4. Launch Minecraft with the Fabric profile

---

## 🖥️ Requirements

| | |
|---|---|
| **Minecraft** | 1.21.x |
| **Mod Loader** | Fabric |
| **Fabric API** | Required |
| **Side** | Client-side only |
| **Server required** | No — works on any server |

---

## 🛠️ Building from Source

**Prerequisites:** JDK 21, Git

```bash
# Clone the repository
git clone https://github.com/Diolezz/DiolezzAnchorOptimizer.git
cd DiolezzAnchorOptimizer

# Generate IDE files (optional)
./gradlew genSources idea

# Build the mod
./gradlew build
```

Output JAR: `build/libs/diolezanchoroptimizer-1.0.0.jar`

---

## 🧠 Technical Details

The mod uses **Fabric Mixin** to inject into two places:

### `ClientPlayerInteractionManagerMixin`
Injects into `interactBlock` at `HEAD`. When the target block is a `RespawnAnchorBlock`, it clears `blockBreakingCooldown` before the vanilla cooldown check runs — ensuring the `PlayerInteractBlockC2SPacket` is dispatched this tick instead of being suppressed.

### `MinecraftClientMixin`
Injects into `tick` at `HEAD`. Each tick, if the player's crosshair is targeting a `RespawnAnchorBlock` and `itemUseCooldown > 0`, it is zeroed out — removing the cosmetic arm-swing delay that compounds with real network latency.

```
Vanilla flow (high ping):
  Click → itemUseCooldown stall (~50ms) → blockBreakingCooldown check → maybe packet sent

Optimized flow:
  Click → packet sent immediately
```

---

## 📁 Project Structure

```
src/main/
├── java/name/diolezanchoroptimizer/
│   ├── DiolezzAnchorOptimizer.java          # Mod entry point
│   ├── AnchorOptimizerConfig.java           # Config flags
│   └── mixin/
│       ├── ClientPlayerInteractionManagerMixin.java
│       └── MinecraftClientMixin.java
└── resources/
    ├── fabric.mod.json
    └── diolezanchoroptimizer.mixins.json
```

---

## ❓ FAQ

**Does this work on servers that don't have the mod installed?**
Yes. It is 100% client-side. No server-side installation needed.

**Will I get banned for using this?**
This mod does not modify packets, spoof data, or bypass server checks. It only corrects client-side timing. However, always check the rules of the specific server you play on.

**Does it work for End Crystals too?**
No, this mod is scoped specifically to Respawn Anchors. Use a dedicated End Crystal optimizer for crystals.

**Does it affect gameplay outside of PvP?**
No. The optimization only activates when your crosshair is targeting a Respawn Anchor block.

---

## 📜 License

This project is licensed under the [MIT License](LICENSE).

---

*Made by Diolezz — built for high-ping warriors.*
