# ShOverlay

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Loader%200.17.3%2B-DBB69C)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/shadowis47/shoverlay?include_prereleases&label=release)](https://github.com/shadowis47/shoverlay/releases)
[![Build](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml/badge.svg)](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml)

[Русская версия](README.md)

**ShOverlay** is a lightweight client-side HUD mod for **Minecraft 1.21.11** on **Fabric**.
It shows an FPS counter, item counters and durability tooltips, and is configurable in-game.

## Features

- **FPS counter** — color, size (50–200%, step 25), text shadow, translucent background, "FPS:" label and drag-to-move.
- **Item counters** — arrows (all types), totems of undying, golden apples and enchanted golden apples: 16×16 icon + count below it. A counter hides at zero; all counters share one style and have individual positions.
- **Durability tooltips** — "Durability: left / max (%)" line colored by remaining durability: above 50% green, above 25% yellow, otherwise red.
- **Minecraft graphics presets** — "Maximum FPS" (render distance 6, FAST, no AO, shadows or clouds, 260 FPS limit), "Balanced" (render distance 12, FANCY, 5×5 biome blend, mipmap 2) and "Ultra graphics" (render distance 20, FABULOUS, 15×15 biome blend, mipmap 4). Clouds are disabled in every preset; only standard Minecraft settings (`options.txt`) are changed, keeping Sodium compatibility.
- **In-game settings** — press **H** (rebindable in Controls → ShOverlay) to open the settings screen with tabs FPS, Counters, Tooltips, Graphics and About.
- **Mod Menu** — optional full configuration screen integration.
- **Sodium** — optional integration with four settings pages via the official Sodium Config API (Sodium 0.8.12+).
- **ZakoOpt** — optional HUD cache compatibility and auto-hide of the ShOverlay FPS counter while ZakoOpt's monitoring overlay (`F6`) is enabled, on by default (ZakoOpt 2.0.4+).
- **ImmediatelyFast** — optional compatibility with HUD text and icon batching (ImmediatelyFast 1.14.5+).

## Requirements

| Component | Version |
|-----------|---------|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.17.3+ |
| Fabric API | 0.135.1+1.21.11 |
| Java | 21+ |
| Mod Menu (optional) | 17.0.1+ |
| Sodium (optional) | 0.8.12+mc1.21.11 |
| ZakoOpt (optional) | 2.0.4+ |
| ImmediatelyFast (optional) | 1.14.5+ |
| Placeholder API (optional) | 2.8.2+ |

The mod is **client-side** and does not need to be installed on the server.

## Compatibility & Integrations

All integrations are optional: ShOverlay works normally without them. In `fabric.mod.json` they are listed only under `suggests`, never as required dependencies.

| Mod | Version | Integration |
|-----|---------|-------------|
| **Sodium** | `0.8.12+` (tested on `0.8.15`) | Four built-in settings pages directly in the graphics settings (official Config API). |
| **Mod Menu** | `17.0.1+` (tested on `17.1.0-beta.2`) | A button to open ShOverlay settings from the mod list. |
| **ZakoOpt** | `2.0.4+` | Full HUD cache compatibility and automatic hiding of the ShOverlay FPS counter while ZakoOpt's monitoring overlay (`F6`) is enabled. Item counters keep working. |
| **ImmediatelyFast** | `1.14.5+` | Compatibility with HUD text and icon draw batching. |
| **Placeholder API** | `2.8.2+` | Full compatibility in client builds. |

- FPS auto-hide over ZakoOpt is enabled by default (`autoHideFpsOnZakoOpt: true`) and can be toggled on the **FPS** tab of the settings screen and on the Sodium page.
- The **About** tab shows the status of detected integrations: Sodium, Mod Menu, ZakoOpt and ImmediatelyFast.
- ZakoOpt and ImmediatelyFast support uses no hard class references (`FabricLoader.isModLoaded` plus safe cached reflection wrapped in `try-catch`), so installing neither mod or updating them never breaks ShOverlay. No ZakoOpt code is copied or linked, respecting ZakoOpt's LGPL-3.0 license.

## Installation

1. Download the latest `shoverlay-<version>.jar` from [Releases](https://github.com/shadowis47/shoverlay/releases/latest).
   Files ending with `-sources.jar` are sources for developers; do not put them into `mods`.
2. Install [Fabric Loader](https://fabricmc.net/use/installer/) and [Fabric API](https://modrinth.com/mod/fabric-api) for Minecraft 1.21.11.
3. Put the mod jar into your instance's `mods` folder.
4. Optionally install [Mod Menu](https://modrinth.com/mod/modmenu) 17.0.1+, [Sodium](https://modrinth.com/mod/sodium) 0.8.12+, ZakoOpt 2.0.4+, ImmediatelyFast 1.14.5+ and/or Placeholder API 2.8.2+.
5. Launch the game — the mod will appear in the mod list and in the controls menu.

## Usage

- **H** (default) opens the ShOverlay settings screen. Rebind it in Controls → ShOverlay.
- Drag the FPS counter and item counters with the mouse in the settings screen; change color, size, shadow, background and label.
- The **Graphics** tab applies the "Maximum FPS", "Balanced" and "Ultra graphics" presets and shows the current Minecraft values. Clouds are disabled in every preset.
- The **About** tab shows integration status for Sodium, Mod Menu, ZakoOpt and ImmediatelyFast. When ZakoOpt is installed and its monitoring overlay (`F6`) is active, the ShOverlay FPS counter is temporarily hidden; disable this with the "Auto-hide FPS when ZakoOpt overlay is on" toggle on the FPS tab or the Sodium page.
- ShOverlay settings are stored in `config/shoverlay.json` next to the `mods` folder. Old values from `config/fpsmod.json` are migrated on first launch. Graphics presets are saved to the standard Minecraft `options.txt`.
- All config fields and defaults are documented in [`docs/CONFIGURATION.md`](docs/CONFIGURATION.md) (in Russian).

## Building from source

Requires **JDK 25** for the Gradle build (mod bytecode targets Java 21):

```bat
build.bat
```

Or manually:

```bat
gradlew.bat clean build
gradlew.bat test
```

Output: `build\libs\shoverlay-<version>.jar` and `-sources.jar`.
See [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) for project layout, versioning and release process (in Russian).

## Documentation

- [`CHANGELOG.md`](CHANGELOG.md) — version history.
- [`IDEAS.md`](IDEAS.md) — ideas and roadmap.
- [`docs/CONFIGURATION.md`](docs/CONFIGURATION.md) — `config/shoverlay.json` reference.
- [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) — build, tests, development and release rules.
- [`docs/FAQ.md`](docs/FAQ.md) — frequently asked questions.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — how to report bugs and contribute.

## License

Licensed under the [MIT License](LICENSE).

Author: **shadowis47**.

ShOverlay is not an official Minecraft mod and is not affiliated with Mojang Studios or Microsoft.
