# Hardcore Tinker Tweaks

Hardcore progression inspired by classic **Iguana's Tinker Tweaks (1.7.10)**, adapted for **Tinkers' Construct 3** (`1.20.1` Forge) and **NeoTinkers** (`1.21.1` NeoForge).

> **Note:** Mod ID remains `tinkerstweaks`. Tetra integration is currently paused and preserved on the `feature/tetra-1.20.1` and `feature/tetra-1.21.1` branches for future *Hardcore Tool Tweaks* / Tetra integration.

## Features

- **8-tier harvest progression** (`wood` -> `flint` -> `stone`/Copper -> `iron` -> `tin`/Bronze -> `diamond`/Alumite -> `cobalt` -> `netherite`).
- **Classic ITT mining boost XP curve**: pickaxes and hammers start 1 harvest tier below their head material and earn mining XP based on material tier and mining speed (e.g. Flint `~135`, Copper `~231`, Iron `~288`, Bronze `~345`, Alumite `~491`, Cobalt `~580`, Manyullyn `~682`; 3x3 broad mining tools scale by `x5.1`).
  - Zero-hardness blocks do not award XP.
  - Swapping a pickaxe head resets XP and strips `Honed`; swapping handles or bindings preserves progress.
  - Non-pickaxe harvest tools receive their full nominal tier immediately (and recalculate on head swap).
- **Part crafting & casting restrictions**:
  - Regular stone parts are craftable in the Part Builder as casting molds for Gold/Sand Casts; assembled stone tools shatter on use (mining & combat), returning their parts. Flint is restricted to early pickaxe/axe/arrow parts.
  - Basic `tool_handle` is organic-only (wood, bamboo, bone, etc.); metal `tough_handle` is Smeltery-cast only.
  - `tool_binding` and `tough_binding` are flexible-only (string, vine, leather, slimeskin, hides, etc.).
  - Banned junk materials (`livingrock`, `whitestone`, `seared_stone`, `scorched_stone`) are hidden without breaking TC3 tags or redirects.
- **Alumite alloy & `Old Friend` trait**: full ingot/nugget/block/fluid cycle with `+20%` mining speed per level on classic blocks.
- **Vanilla & non-modular tool nerf**: mining speed `0.05` with zero drops, `0` sword damage, and disabled hoe tilling (wooden hoe remains usable for early farming).
- **Modded material presets**: curated tier mappings for Tinkers' Construct addons and popular tech/magic mods (Create, Mekanism, Immersive Engineering, Botania, Malum, Twilight Forest, Ad Astra, etc.).
- **Optional Jade integration**: progression-aware pickaxe harvestability hints.

## 8-Tier Progression Table

| Tier | Harvest Level | Example Materials | Key Unlocks |
| :---: | :--- | :--- | :--- |
| 0 | Basic (`minecraft:wood`) -> Flint (`tinkerstweaks:flint`) | Flint | Coal, Copper, Lead (stone) |
| 1 | Flint -> Copper (`minecraft:stone`) | Copper, Rose Gold, Lead, Andesite Alloy | Iron, Lapis, Aluminum, Silver (stone) |
| 2 | Copper -> Iron (`minecraft:iron`) | Iron, Silver, Brass, Zinc, Slimesteel | Deepslate, Gold, Nickel, Tin, Zinc, Osmium |
| 3 | Iron -> Bronze (`tinkerstweaks:tin`) | Bronze, Amethyst Bronze, Electrum, Invar, Osmium | Redstone, Obsidian, Deepslate ores |
| 4 | Bronze -> Alumite (`minecraft:diamond`) | Alumite, Steel, Fiery, Terrasteel, Neptunium | Diamonds, Emeralds, Uranium, Cobalt |
| 5 | Alumite -> Cobalt (`tinkerstweaks:cobalt`) | Cobalt, Hepatizon, Knightslime, Void Metal | Ancient Debris (Netherite) |
| 6 | Cobalt -> Netherite (`minecraft:netherite`) | Manyullyn, Ancient, Queen's Slime, Enderium | All blocks |

## Branches

- `master` — **Minecraft 1.20.1 (Forge)** -> `hardcore_tinker_tweaks-1.20.1-1.0.0.jar`
- `mc-1.21.1` — **Minecraft 1.21.1 (NeoForge)** -> `hardcore_tinker_tweaks-1.21.1-1.0.0.jar`
- `feature/tetra-1.20.1` / `feature/tetra-1.21.1` — archived Tetra integration WIP

## Building

Third-party mod JARs are not committed to Git. Place the target version's Tinkers' Construct and Mantle JARs into `libs/`:

- **1.20.1 (Forge, JDK 17):** `TConstruct-1.20.1-3.11.2.166.jar`, `Mantle-1.20.1-1.11.104.jar` -> run `./gradlew build`
- **1.21.1 (NeoForge, JDK 21):** `NeoTinkers-inner.jar`, `NeoMantle-inner.jar` -> run `./gradlew build`

## License

[MIT](LICENSE) — Copyright (c) 2026 MrLogiousBanana.
