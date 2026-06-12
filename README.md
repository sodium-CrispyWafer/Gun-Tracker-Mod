# CrispyWafer Gun Tracker Mod

[![Minecraft Version](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen)]()
[![Forge Version](https://img.shields.io/badge/Forge-47.3.22+-orange)]()
[![License](https://img.shields.io/badge/License-MIT-blue)]()

A **client‑side** aiming assistance mod for **Minecraft 1.20.1 (Forge)** that automatically tracks the heads of other players and hostile mobs. Designed for gun mods, PvP, and any situation where quick, precise aiming matters.

- **Lightweight** – Runs entirely on the client, no server installation required.
- **Smooth** – Configurable sub‑step interpolation eliminates jitter.
- **Customizable** – All speeds and smoothness levels adjustable in‑game.

---

## 📦 Features

### 🎯 Dual Aim Modes

| Mode | Default Key | Behaviour |
|------|-------------|-----------|
| **Continuous Aim** | `Left Alt` (toggle) | Crosshair smoothly follows the nearest target’s head. Toggle on/off. |
| **Flick Aim** | `Mouse Button 5` (hold) | Instant snap to target while held; returns smoothly when released. |

### 🧠 Smart Targeting

- **Prioritises other players** (closest first).
- If no player is found, locks onto the nearest **hostile mob** (zombies, skeletons, creepers, spiders, endermen, vindicators, etc.).
- Ignores passive animals, dropped items, and armour stands.

### 🎛️ Fully Configurable

All settings can be changed in‑game via the `Mods` → `Config` screen – no file editing needed.

| Setting | Range | Description |
|---------|-------|-------------|
| Continuous Aim Speed | 0.0 – 1.0 | How fast the crosshair follows in toggle mode. |
| Flick Speed | 0.0 – 1.0 | Snap speed when holding the flick key. `1.0` = instant. |
| Return Speed | 0.0 – 1.0 | How quickly the camera returns after releasing flick. |
| Smooth Sub‑steps | 2 – 8 | Micro‑steps per game tick for butter‑smooth tracking. |

### ⚡ Performance

- Zero extra network packets – works on any server (even vanilla/Realms).
- Minimal CPU impact; no FPS drop on modern hardware.

---

## 📥 Installation

1. **Install Minecraft Forge** for **1.20.1** (version `47.3.22` or later).
2. Download the mod `.jar` file from the [Releases](../../releases) page.
3. Place the `.jar` into your `.minecraft/mods` folder.
4. Launch the game.

> **Note:** This mod is **client‑side only**. You can safely use it on any multiplayer server.

---

## 🎮 How to Use

### Key Bindings

You can change them in `Options` → `Controls` → `CrispyWafer Gun Tracker Mod`.

| Action | Default Key |
|--------|-------------|
| Toggle Continuous Aim | `Left Alt` |
| Hold Flick Aim | `Mouse Button 5` |

### In‑Game

- **Press `Left Alt`** once: your crosshair will start following the nearest player or monster. Press again to stop.
- **Hold `Mouse Button 5`**: camera snaps to the target. Release to return to your original view.
- Works with any weapon (bows, guns, melee, etc.). It only moves the camera – it does not auto‑shoot.

### Configuration

1. From the main menu, click `Mods`.
2. Find `CrispyWafer Gun Tracker Mod` and click `Config`.
3. Adjust the sliders – changes take effect **immediately**.

---

## 🛠️ Building from Source

If you want to compile the mod yourself:

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/CrispyWaferGunTrackerMod.git
