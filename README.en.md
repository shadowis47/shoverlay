# ShOverlay

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Loader%200.17.3%2B-DBB69C)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/shadowis47/shoverlay?label=release)](https://github.com/shadowis47/shoverlay/releases/latest)
[![Build](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml/badge.svg)](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml)

[Русская версия](README.md)

**ShOverlay** is a lightweight client-side HUD mod for **Minecraft 1.21.11** on **Fabric**.
It shows FPS, CPS, coordinates, item counters, a reference overlay (images and local videos) and durability tooltips, supports client-side night vision and HUD layout profiles and is configurable in-game.

> Current version: **0.1.1**. Download and browse builds on [Releases](https://github.com/shadowis47/shoverlay/releases).

## Features

- **FPS counter** — color, size (50–200%, step 25), text shadow, translucent background and "FPS" label.
- **Compact labels and two-color text** — by default (`compactLabels: true`) a compact format without a colon is used: `FPS 120`, `CPS 12 | 8`, `XYZ 120, 64, -340`, `Facing N`. Labels are drawn in muted gray, while numbers and values use the selected bright color. Turning the option off in the Appearance section (or in Sodium) restores the colon format: `FPS: 120`, `CPS: 12 | 8`, etc.
- **CPS** — clicks per second in a sliding 1000 ms window: `CPS 12 | 8` (LMB and RMB) or LMB only (`CPS 12`), toggleable in settings.
- **Coordinates** — `XYZ 120, 64, -340` plus facing direction (`N/NE/E/SE/S/SW/W/NW` or 4-way), with optional facing and one- or two-line format.
- **Shared CPS and Coordinates style** — color, size 50–200% (step 25), text shadow and translucent background; rendering is safe for ZakoOpt and ImmediatelyFast (`GuiGraphics.nextStratum()` between background and text).
- **Uniform background padding** — backgrounds of FPS, item counters, CPS and coordinates are built with shared rules (`ShOverlayLayout.paddedBounds`): equal padding on all sides, scaling together with the widget.
- **HUD profiles** — one-click switch between **PvP** (FPS, CPS and all item counters; coordinates off), **Building** (FPS and coordinates with facing; combat counters off) and **Minimal** (only a compact corner FPS counter). Each profile stores its own visibility, positions and styles; the current profile can be reset to its default layout.
- **Dedicated HUD editor** — the "Edit HUD" button opens a clean screen with no overlapping settings: only the game world, live widgets (FPS, counters, CPS, coordinates), magnetic grid and alignment guides are visible. A compact bottom bar offers "Grid: ON/OFF", "Reset positions" and "Back".
- **Magnetic grid and alignment guides** — dragging any widget in the HUD editor snaps to a grid (step 4/8/16 px) and shows thin alignment guides for screen center and other widget edges; holding **Shift** disables snapping.
- **Item counters** — arrows (all types), totems of undying, golden apples, enchanted golden apples, ender pearls, fireworks and golden carrots: 16×16 icon + count below it. A counter hides at zero; all counters share one style and have individual positions. In `0.1.0` configs the new counters stay disabled after updating; new configs enable them by default.
- **Reference overlay** — one active reference shown over the screen: PNG/JPG images and animated GIF (local file, direct URL or a Pinterest page with best-effort `og:image` parsing), plus local MP4/MOV (H.264) videos with AAC sound. A file can also be dragged and dropped into the game window. Visibility is toggled by a setting or a dedicated key (default **Right Alt**, rebindable in Controls), with position, scale 10–200% (step 5%), opacity 10–100% (step 5%), horizontal mirroring, and (in the experimental section) video pause, loop and seek. At 100% the reference fits into half the GUI width and height; it can be dragged in the HUD editor. The reference is not tied to HUD profiles but is reset by the position reset action. Video and AAC audio are decoded by bundled JCodec (no ffmpeg/VLC required) and the sound is played through Java Sound in sync with the video; its volume follows Minecraft's Master slider, and Minecraft background music is automatically muted while a video is shown (game settings and sliders are not changed); WebP and video URLs are not supported, and URL images are cached in `config/shoverlay-references/`.
- **Durability tooltips** — "Durability: left / max (%)" line colored by remaining durability: above 50% green, above 25% yellow, otherwise red. With AppleSkin installed, the line is inserted before AppleSkin's built-in FoodOverlay line so its block is not split.
- **Five Minecraft graphics presets** — from absolute minimum to maximum: "Minimum" (render distance 2, simulation 5, FAST, no AO, shadows, biome blend or mipmaps), "Low" (render distance 6, simulation 5, FAST, 3×3 biome blend, mipmap 1), "Medium" (render distance 12, simulation 8, FANCY, 5×5 biome blend, mipmap 2), "High" (render distance 16, simulation 10, FANCY, 9×9 biome blend, mipmap 3) and "Maximum" (render distance 24, simulation 16, FABULOUS, 15×15 biome blend, mipmap 4). Clouds are disabled, V-Sync is off and the FPS limit is 260 in every preset; only standard Minecraft settings (`options.txt`) are changed, keeping Sodium compatibility.
- **Main menu customization (off by default)** — the `mainMenu` config block replaces the `TitleScreen` panorama with a tiled 32×32 block texture (`RANDOM`, `DIRT`, `COBBLESTONE`, `END_STONE`, `NETHERRACK`, `VANILLA`) with a 50% dark overlay, fully hides the MINECRAFT logo and Edition subtitle, separately hides only the yellow splash text (`hideSplash`), hides the version and loader line (`hideVersion`), the copyright notice (`hideCopyright`) and the Realms button (`hideRealms`) with compact reflow of the remaining buttons, and left-aligns all main menu buttons with a 28 px margin and vertical centering. `mainMenu.enabled` is `false` by default, so the main menu stays completely vanilla until enabled manually. `RANDOM` picks a block once per screen open. Compatible with Mod Menu (all button layouts, keeping the Mods button when `hideRealms` is on), ImmediatelyFast and Resourcify.
- **Interface tweaks (off by default)** — the `interfaceTweaks` config block with five toggles in the Main menu section and on Sodium's "ShOverlay: Main menu" page: hide the "Telemetry..." and "Credits & Attribution..." buttons on the Minecraft options screen (`hideOptionsExtraButtons`); skip the backup prompt when joining a world with a version mismatch or experimental/customized world generation settings (`skipWorldBackupPrompt`, the world loads immediately without creating a backup; incompatible worlds still show the warning and Optimize World is untouched); hide the built-in High Contrast and Programmer Art resource packs from the Available list only, keeping selected packs in Selected (`hideBuiltInResourcePacks`); remove the red fill and selection confirmation for incompatible resource packs while keeping the hover warning (`hideIncompatiblePackHighlight`); completely remove the Narrator feature, including its toggles in Accessibility, Chat settings and onboarding, Ctrl+B and narration (`removeNarrator`). All five options are off by default.
- **Client-side night vision (Night Vision, not gamma)** — the `nightVision` toggle (off by default) in the Graphics section and on Sodium's "ShOverlay: Graphics" page. It enables the real Night Vision effect on your client only, without a potion and without changing gamma or `options.txt`: the world becomes bright in darkness and caves. The client mixins `LivingEntityMixin` and `GameRendererMixin` do not affect the server, other players or world logic.
- **RU / EN language switch** — quickly switches the game language between Russian (`ru_ru`) and English (`en_us`) in the Graphics section and on Sodium's "ShOverlay: Graphics" page. It uses Minecraft's standard mechanism (`options.languageCode`, `options.save()`, `languageManager.setSelected(...)`, `reloadResourcePacks()`), safe for FerriteCore, ImmediatelyFast and Resourcify.
- **In-game settings** — press **H** (rebindable in Controls → ShOverlay) to open a minimalist two-column screen: "Widgets", "Reference", "Experimental", "Appearance", "Graphics", "Main menu", "Integrations" and "About" sections on the left, scrollable setting rows with group dividers on the right, and "Edit HUD" and "Done" at the bottom.
- **Mod Menu** — optional full configuration screen integration.
- **Sodium** — optional integration with seven settings pages via the official Sodium Config API (Sodium 0.8.15+), including a "ShOverlay: HUD" page with profiles and the new widgets, a "ShOverlay: Main menu" page with `TitleScreen` settings and `interfaceTweaks` toggles and a "ShOverlay: Integrations" page with zoom HUD hiding and Iris Shaders.
- **Optimization and integration stack** — verified compatibility with Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt 2.1.12+, ImmediatelyFast, Mod Menu, Placeholder API, Ok Zoomer 16.0.0+, Zoomify 2.15.2+, AppleSkin 3.0.8+, Iris Shaders 1.10.8+, Xaero's Minimap 26.6.2+, Resourcify, Just Enough Items 27.55.0.122+, MezzConfig and Fabric Language Kotlin; the status of all seventeen integrations is checked at startup and written to the log, while the full list of supported mods lives in the "Compatibility & Integrations" section.
- **Hide HUD while zooming (Ok Zoomer)** — the `hideHudOnOkZoomer` option (default `true`) hides the entire ShOverlay HUD (FPS, counters, CPS, coordinates) and the Xaero's Minimap HUD while Ok Zoomer's zoom is active. The zoom state is read through safe cached reflection with a fallback class lookup for Ok Zoomer 10.x and 16.x; without Ok Zoomer the option does nothing.
- **Hide HUD while zooming (Zoomify)** — the `hideHudOnZoomify` option (default `true`) hides the entire ShOverlay HUD and the Xaero's Minimap HUD while Zoomify's primary (`zooming`) or secondary (`secondaryZooming`) zoom is active. The state is read through safe cached reflection on `dev.isxander.zoomify.Zoomify` with a fallback class lookup; without Zoomify the option does nothing.
- **AppleSkin compatibility** — the durability tooltip line is inserted before AppleSkin's special FoodOverlay line (`FoodOverlayTextComponent`), detected by class name with no hard references; without AppleSkin the line is appended as usual.
- **Just Enough Items (JEI) compatibility** — the ShOverlay HUD is not rendered while any screen is open (including JEI recipe screens and overlays), so it never overlaps JEI; there are no hard references to JEI classes. MezzConfig and Fabric Language Kotlin are detected via `FabricLoader` only.

## Requirements

| Component | Version |
|-----------|---------|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.17.3+ |
| Fabric API | 0.135.1+1.21.11 |
| Java | 21+ |
| Sodium (optional) | 0.8.15+ |
| Lithium (optional) | 0.21.4+ |
| FerriteCore (optional) | 8.2.0+ |
| EntityCulling (optional) | 1.12.3+ |
| ZakoOpt (optional) | 2.1.12+ |
| ImmediatelyFast (optional) | 1.14.5+ |
| Mod Menu (optional) | 17.1.0+ |
| Placeholder API (optional) | 2.8.2+ |
| Ok Zoomer (optional) | 16.0.0+ (10.x supported via fallback lookup) |
| Zoomify (optional) | 2.15.2+ |
| AppleSkin (optional) | 3.0.8+ |
| Iris Shaders (optional) | 1.10.8+ |
| Xaero's Minimap (optional) | 26.6.2+ |
| Resourcify (optional) | any (`*`) |
| Just Enough Items (optional) | 27.55.0.122+ |
| MezzConfig (optional) | any (`*`) |
| Fabric Language Kotlin (optional) | any (`*`) |

The mod is **client-side** and does not need to be installed on the server.

## Compatibility & Integrations

All integrations are optional: ShOverlay works normally without them. In `fabric.mod.json` they are listed only under `suggests`, never as required dependencies.

| Mod | Version | Integration |
|-----|---------|-------------|
| **Sodium** | `0.8.15+` | Seven built-in settings pages directly in the graphics settings (official Config API), including the "ShOverlay: HUD" page with profiles, CPS, coordinates and grid snap, the "ShOverlay: Main menu" page with main menu settings and `interfaceTweaks` toggles, the "ShOverlay: Integrations" page with zoom HUD hiding and Iris Shaders, plus the RU / EN language switch on the "ShOverlay: Graphics" page. |
| **Lithium** | `0.21.4+` | Full compatibility with game-logic optimizations; ShOverlay uses no internal Lithium classes. |
| **FerriteCore** | `8.2.0+` | Memory-cache compatibility. Switching RU / EN uses Minecraft's standard resource reload without manually touching FerriteCore caches. |
| **EntityCulling** | `1.12.3+` | Full compatibility with entity culling; the ShOverlay HUD never interferes with entity rendering. |
| **ZakoOpt** | `2.1.12+` | Full HUD cache compatibility and automatic hiding of the ShOverlay FPS counter while ZakoOpt's monitoring overlay (`F6`) is enabled. Item counters keep working. |
| **ImmediatelyFast** | `1.14.5+` | Compatibility with HUD text and icon draw batching and with main menu background and button rendering; the language switch refreshes fonts and caches through the standard resource reload. |
| **Mod Menu** | `17.1.0+` | A button to open ShOverlay settings from the mod list; the main menu Mods button is aligned correctly by ShOverlay in every layout (CLASSIC, SHRINK, ICON, REPLACE_REALMS). |
| **Placeholder API** | `2.8.2+` | Full compatibility in client builds. |
| **Ok Zoomer** | `16.0.0+` (10.x also works) | Optional hiding of the entire ShOverlay HUD and the Xaero's Minimap HUD while zooming (`hideHudOnOkZoomer`) via safe cached reflection on `Zoom#isZooming()` (fallback field `zooming`) with a fallback lookup of the `Zoom` class inside the mod files when the package changes in the 16.x branch. |
| **Zoomify** | `2.15.2+` | Optional hiding of the entire ShOverlay HUD and the Xaero's Minimap HUD while Zoomify's primary or secondary zoom is active (`hideHudOnZoomify`) via safe cached reflection on `dev.isxander.zoomify.Zoomify` (`getZooming`/`getSecondaryZooming`, fallback fields `zooming`/`secondaryZooming`) with a fallback `Zoomify` class lookup; without the mod or if its API changes, the option does nothing. |
| **AppleSkin** | `3.0.8+` | Durability tooltip compatibility: the ShOverlay line is placed before AppleSkin's FoodOverlay line (`FoodOverlayTextComponent`), detected by class name with no hard references. |
| **Iris Shaders** | `1.10.8+` | Shader control from the Integrations section: enable/disable shaders, pick a shader pack from the `shaderpacks` folder, auto-apply on launch and an "Apply Iris settings" button. Settings are written to `config/iris.properties` (`enableShaders`, `shaderPack`) and applied live in Iris via safe cached reflection (`Iris.getIrisConfig()`, `Iris.reload()`); without Iris the options do nothing. |
| **Xaero's Minimap** | `26.6.2+` | With `hideHudOnOkZoomer` / `hideHudOnZoomify` enabled the Xaero's Minimap HUD is hidden while Ok Zoomer or Zoomify zoom is active via the official Fabric API `HudElementRegistry.replaceElement` for the `xaerohud:hud` element; without the mod the integration does nothing. |
| **Resourcify** | `*` (any) | Full compatibility with resource-pack management without restarting the game. The quick RU / EN language switch uses Minecraft's standard resource reload (`reloadResourcePacks()`), so it works correctly together with Resourcify. Resourcify presence and version are checked at startup and written to the log. |
| **Just Enough Items (JEI)** | `27.55.0.122+` | The ShOverlay HUD is hidden while screens are open, including JEI recipe screens and overlays, so there is no conflict. Detected through `FabricLoader` by the `jei` id only, with no hard references to JEI classes. |
| **MezzConfig** | `*` (any) | Full compatibility; detected through `FabricLoader` by the `mezzconfig` id only, its status and version are checked at startup and written to the log. |
| **Fabric Language Kotlin** | `*` (any) | Compatibility with Kotlin-based mods; detected through `FabricLoader` by the `fabric-language-kotlin` id only, its status and version are checked at startup and written to the log. |

- The **RU / EN** language switch is available in the Graphics section of the settings screen and on Sodium's "ShOverlay: Graphics" page. It changes only standard Minecraft language settings (`options.txt`) through the vanilla `LanguageSelectScreen` mechanism (`options.languageCode`, `options.save()`, `languageManager.setSelected(...)`, `reloadResourcePacks()`), so it creates no custom caches and is safe with FerriteCore, ImmediatelyFast and Resourcify.
- FPS auto-hide over ZakoOpt is enabled by default (`autoHideFpsOnZakoOpt: true`) and can be toggled in the **Widgets** section of the settings screen and on the Sodium page.
- The **About** section shows the version, author and a button to reset all settings; the list of supported mods has moved to the "Compatibility & Integrations" section of this README, while integration status is written to the log at startup.
- ZakoOpt, ImmediatelyFast, Ok Zoomer, Zoomify and Iris Shaders support uses no hard class references (`FabricLoader.isModLoaded` plus safe cached reflection wrapped in `try-catch`), AppleSkin is detected by its FoodOverlay class name, and Xaero's Minimap is detected by mod id through `FabricLoader` and works through the public Fabric API HUD element id `xaerohud:hud`, so installing none of these mods or updating them never breaks ShOverlay. Resourcify, Just Enough Items, MezzConfig, Fabric Language Kotlin and all other integrations are detected by mod id through `FabricLoader` only. No ZakoOpt, Ok Zoomer, Zoomify or Iris code is copied or linked, respecting their licenses (ZakoOpt, Ok Zoomer and Zoomify LGPL-3.0).

## Installation

1. Download the latest `shoverlay-<version>+1.21.11-fabric.jar` (for example, `shoverlay-0.1.1+1.21.11-fabric.jar`) from [Releases](https://github.com/shadowis47/shoverlay/releases/latest).
   Files named `shoverlay-<version>+1.21.11-fabric-sources.jar` are sources for developers; do not put them into `mods`.
2. Install [Fabric Loader](https://fabricmc.net/use/installer/) and [Fabric API](https://modrinth.com/mod/fabric-api) for Minecraft 1.21.11.
3. Put the mod jar into your instance's `mods` folder.
4. Optionally install [Sodium](https://modrinth.com/mod/sodium) 0.8.15+, [Lithium](https://modrinth.com/mod/lithium) 0.21.4+, [FerriteCore](https://modrinth.com/mod/ferrite-core) 8.2.0+, [EntityCulling](https://modrinth.com/mod/entityculling) 1.12.3+, ZakoOpt 2.1.12+, ImmediatelyFast 1.14.5+, [Mod Menu](https://modrinth.com/mod/modmenu) 17.1.0+, Placeholder API 2.8.2+, Ok Zoomer 16.0.0+ (or 10.x), [Zoomify](https://modrinth.com/mod/zoomify) 2.15.2+, [AppleSkin](https://modrinth.com/mod/appleskin) 3.0.8+, [Iris Shaders](https://modrinth.com/mod/iris) 1.10.8+, [Xaero's Minimap](https://modrinth.com/mod/xaeros-minimap) 26.6.2+, [Resourcify](https://modrinth.com/mod/resourcify), [Just Enough Items](https://modrinth.com/mod/jei) 27.55.0.122+, MezzConfig and/or Fabric Language Kotlin (any versions).
5. Launch the game — the mod will appear in the mod list and in the controls menu.

## Usage

- **H** (default) opens the ShOverlay settings screen. Rebind it in Controls → ShOverlay.
- **F8** (default) temporarily hides or shows the entire ShOverlay HUD. Rebind it in Controls → ShOverlay; the hidden state lasts until you press it again or leave the world and is not saved to the config.
- **Right Alt** (default) turns the reference overlay on or off. Rebind it in Controls → ShOverlay; the state is saved in `referenceOverlay.enabled`.
- The left sidebar has **Widgets**, **Reference**, **Experimental**, **Appearance**, **Graphics**, **Main menu**, **Integrations** and **About** sections; the right side shows scrollable setting rows with group dividers (label on the left, toggle, value choice or slider on the right). The bottom bar has **Edit HUD** and **Done** buttons.
- The **Widgets** section configures the FPS counter and label, CPS, coordinates, item counters, durability tooltip, ZakoOpt FPS auto-hide, magnetic grid, grid step, the active **layout profile** (PvP / Building / Minimal), profile reset and position reset actions.
- The **Reference** section toggles the overlay, picks an image source (the button opens a local path / URL input screen; files can also be dragged into the game window, while dropping a video opens Experimental), shows load status and dimensions, and configures scale, opacity, mirroring and position reset. Only PNG/JPG/GIF images via file or URL are supported (including Pinterest best-effort via `og:image`); WebP is not supported.
- The **Experimental** section contains the video reference: source/status/dimensions, pause, loop, seek and hints about volume and appearance. Local MP4/MOV videos with the H.264 codec and AAC sound are supported (decoded by bundled JCodec and played through Java Sound; volume follows Minecraft's Master slider, and Minecraft music is muted while a video is shown); video URLs are not supported. The "Video ready" status appears right after metadata is read, frames are prebuffered and presented using a monotonic clock for smooth playback, and no look-ahead buffering happens while settings are open.
- The **Appearance** section configures compact labels (`compactLabels`), color, size (50–200%, step 25), text shadow and background for FPS, the widgets (CPS, coordinates) and item counters.
- The **Main menu** section contains the "Main menu customization" option (off by default): enable `TitleScreen` customization, left-align buttons, hide the logo, separately hide the splash text, hide the version and loader line, hide the copyright notice, hide the Realms button (`hideRealms`) with compact reflow of the remaining buttons, and choose the background (`Random block`, `Dirt`, `Cobblestone`, `End Stone`, `Netherrack`, `Vanilla panorama`). Below a divider are five `interfaceTweaks` toggles (off by default): hide the "Telemetry..." and "Credits & Attribution..." buttons on the Minecraft options screen, skip the backup prompt when joining a world, hide the built-in High Contrast / Programmer Art resource packs from Available, hide warnings for incompatible resource packs (red highlight and selection confirmation), and completely remove Narrator.
- The **Integrations** section contains the HUD hiding toggles for Ok Zoomer and Zoomify zoom (they also hide the Xaero's Minimap HUD) and **Iris Shaders** settings: "Iris: auto-apply on launch", "Iris: enable shaders", shader pack selection from the `shaderpacks` folder and the "Apply Iris settings" button. With auto-apply enabled, settings are written to `config/iris.properties` on launch and applied once in Iris on the first screen.
- The **Edit HUD** button opens a dedicated clean screen with only the game world, live widgets, grid and alignment guides; its bottom bar contains "Grid: ON/OFF", "Reset positions" and "Back". Drag widgets with the mouse; hold **Shift** while dragging to disable snapping.
- The **Graphics** section applies the five presets "Minimum", "Low", "Medium", "High" and "Maximum", provides the **Client-side night vision** toggle (`nightVision`) and the **RU / EN** language switch. Clouds are disabled in every preset. Night vision enables the Night Vision effect without changing gamma or game settings and works on your client only.
- The **About** section shows the version, author and a reset-all button; the full list of supported mods is in the "Compatibility & Integrations" section above. When ZakoOpt is installed and its monitoring overlay (`F6`) is active, the ShOverlay FPS counter is temporarily hidden; disable this with the "Auto-hide FPS when ZakoOpt overlay is on" toggle in the Widgets section or on the Sodium page. Other HUD widgets keep working.
- When **Ok Zoomer** is installed, the entire ShOverlay HUD is hidden while zooming ("Hide HUD while zooming (Ok Zoomer)" in the Integrations section, on Sodium's "ShOverlay: Integrations" page and via the `hideHudOnOkZoomer` field). Widgets return as soon as the zoom key is released. Ok Zoomer 16.x and 10.x are supported (fallback `Zoom` class lookup when the package changes). If **Xaero's Minimap** is also installed, its HUD is hidden during zoom together with the ShOverlay HUD.
- When **Zoomify** is installed, the entire ShOverlay HUD is also hidden during primary or secondary zoom ("Hide HUD while zooming (Zoomify)" in the Integrations section, on Sodium's "ShOverlay: Integrations" page and via the `hideHudOnZoomify` field). Widgets return when zooming ends; without Zoomify or if its API changes, the option disables itself safely. The **Xaero's Minimap** HUD is hidden during zoom as well.
- When **AppleSkin** is installed, the ShOverlay durability line in item tooltips is shown before AppleSkin's FoodOverlay line; without AppleSkin behavior is unchanged.
- While any screen is open (including **JEI** recipe screens and overlays), the ShOverlay HUD is not rendered, so it never overlaps JEI or other screens.
- ShOverlay settings are stored in `config/shoverlay.json` next to the `mods` folder; visibility, positions and styles are stored separately for each of the three profiles, the `referenceOverlay` block (off by default: `enabled: false`) controls the reference overlay, the `mainMenu` block (off by default: `enabled: false`) controls main menu customization, the `interfaceTweaks` block (all five fields default to `false`) controls interface element hiding and Narrator removal, the `irisShaders` block (`autoApply: false`, `shadersEnabled: true`, `shaderPack: ""`) controls the Iris Shaders integration and the `nightVision` field (off by default) controls client-side night vision. Images loaded from URLs are cached in `config/shoverlay-references/`. The file stores a `configVersion` field (`1`); if the version does not match or the file is corrupted, it is saved as `shoverlay.json.broken-<time>` and settings are automatically reset to defaults (old configs, including `config/fpsmod.json`, are not migrated). Graphics presets are saved to the standard Minecraft `options.txt`.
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

Build archives follow the Modrinth naming standard: `build\libs\shoverlay-<version>+1.21.11-fabric.jar` and `shoverlay-<version>+1.21.11-fabric-sources.jar`; copies are saved to `versions\<version>\`.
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
