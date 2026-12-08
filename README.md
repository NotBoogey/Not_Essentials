# ✦ Not_Essentials

![Version](https://img.shields.io/badge/version-v1.2-00D4FF?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-26.3-22C55E?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-F59E0B?style=for-the-badge)
![Platform](https://img.shields.io/badge/Paper%20%2F%20Purpur-API-8B5CF6?style=for-the-badge)

A lightweight, modern **Paper / Purpur 26.3** essentials, fast-travel, and anti-admin-abuse plugin featuring **3D-styled Waystones** (no resource pack or client mods required), **native Dialog menus**, **No Admin Abuse (`⚠ Forbidden`)**, **auto-named Villages**, **custom TAB**, **PlayerView**, and **Vanish**.

---

## ✨ Features

- 🧭 **Waystones & Fast Travel**
  - Custom 8-part `BlockDisplay` + `ItemDisplay` obelisk shrine with a 3×3 stone base, outer climbable stairs, 4-block Polished Andesite corner pillars, and Stone/Mossy Stone Brick top rim — works 100% vanilla with zero resource packs or mods.
  - **Per-Player Active/Inactive Skins:** Players who haven't activated a Waystone see the inactive skin, while players who have activated it see the active skin, glowing firefly & enchant particles, and a spiral activation animation.
  - **Configurable Textures:** Customize `waystones.inactive-texture` and `waystones.active-texture` in `config.yml` and refresh with `/ne reload`.
  - **Native Dialog Destination Menu:** `Select your destination` with `Current Location`, centered Waystone names, right-aligned distances, and Nether Portal travel sound on warp.
  - **Auto-generated Village Waystones:** Automatically detects vanilla & datapack villages (including *Villages Revamped* cherry & swamp villages) and assigns colored random village names.
- 🛡️ **No Admin Abuse (`⚠ Forbidden`)**
  - Any item obtained via **Creative mode** (including middle-click block-picking), `/give`, `/item`, `/i`, or console is permanently tagged with `⚠ Forbidden` (with no bypasses).
  - Persists through **crafting**, **smithing**, **anvils**, **smelting**, and **placing/breaking blocks**.
- 👤 **PlayerView (`/pv`)**
  - Inspect online & offline players' profiles and inventories in a clean GUI.
- 👻 **Vanish (`/vanish`)**
  - Toggle invisibility from other players cleanly.
- 📍 **Spawn System (`/setspawn`, `/spawn`)**
  - Set and teleport to the server spawn.
- 📋 **Custom TAB & Join/Leave Messages**
  - Configurable MiniMessage join/leave messages (`config.yml`) and custom TAB header/footer/formatting (`tabs.yml`).

---

## 📜 Commands & Permissions

| Command | Description | Permission |
|---|---|---|
| `/ne reload` | Reload all configs & refresh Waystone skins | `not.admin` |
| `/waystone create [x y z]` | Create a Waystone at your location or coordinates | `not.waystone.admin` |
| `/waystone list` | Open the admin Waystone management GUI | `not.waystone.admin` |
| `/pv <player>` | View a player's profile & inventory | `not.playerview` |
| `/setspawn` | Set the server spawn point | `not.setspawn` |
| `/spawn` | Teleport to spawn | `not.spawn` |
| `/vanish` | Toggle vanish mode | `not.vanish` |

---

## 🚀 Installation

1. Download `Not_Essentials-1.2.jar` from the [Releases](https://github.com/th11rushbase1234com-commits/Not_Essentials/releases) page.
2. Drop it into your server's `plugins/` folder (Paper or Purpur **26.3**, Java **25**).
3. Restart your server and configure `config.yml` & `tabs.yml` as needed.
