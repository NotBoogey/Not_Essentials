# ✦ Not_Essentials

![Version](https://img.shields.io/badge/version-v1.2-00D4FF?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-26.3-22C55E?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-F59E0B?style=for-the-badge)
![Platform](https://img.shields.io/badge/Paper%20%2F%20Purpur-API-8B5CF6?style=for-the-badge)

A lightweight **Paper / Purpur 26.3** essentials, fast-travel, and anti-admin-abuse plugin with **Waystones**, **No Admin Abuse (`⚠ Forbidden`)**, **PlayerView**, **Vanish**, **Spawn**, and **Custom TAB** — working 100% vanilla with no client mods or resource packs.

---

## ✨ Features

- 🧭 **Waystones & Fast Travel**
  - Activate Waystones by right-clicking them to unlock fast travel between locations.
  - Clean destination menu showing unlocked Waystones and distances.
  - Auto-generates named Waystones in villages (including datapack villages).
- 🛡️ **No Admin Abuse (`⚠ Forbidden`)**
  - Items obtained through Creative mode or admin/console commands are permanently marked `⚠ Forbidden` so players can tell them apart from survival items.
- 👤 **PlayerView (`/pv`)**
  - Inspect online and offline players' profiles and inventories.
- 👻 **Vanish (`/vanish`)**
  - Toggle invisibility from other players.
- 📍 **Spawn (`/setspawn`, `/spawn`)**
  - Set and teleport to the server spawn.
- 📋 **Custom TAB & Join/Leave Messages**
  - Configurable join/leave messages (`config.yml`) and custom TAB formatting (`tabs.yml`).

---

## 📜 Commands & Permissions

| Command | Description | Permission |
|---|---|---|
| `/ne reload` | Reload plugin configurations | `not.admin` |
| `/waystone create [x y z]` | Create a Waystone at your location or coordinates | `not.waystone.admin` |
| `/waystone list` | Open the admin Waystone management menu | `not.waystone.admin` |
| `/pv <player>` | View a player's profile & inventory | `not.playerview` |
| `/setspawn` | Set the server spawn point | `not.setspawn` |
| `/spawn` | Teleport to spawn | `not.spawn` |
| `/vanish` | Toggle vanish mode | `not.vanish` |

---

## 🚀 Installation

1. Download `Not_Essentials-1.2.jar` from the [Releases](https://github.com/th11rushbase1234com-commits/Not_Essentials/releases) page.
2. Place it in your server's `plugins/` folder (Paper or Purpur **26.3**, Java **25**).
3. Restart your server and edit `config.yml` / `tabs.yml` as needed.
