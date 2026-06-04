# MineSight

MineSight is a client-side Fabric accessibility mod for Minecraft 26.1.2. It helps low-vision and visually impaired players identify blocks, entities, held items, and nearby target information without adding gameplay content.

## Current Features

- Identify the block or entity under the crosshair.
- Identify the held item, including stack count and durability when relevant.
- Toggle MineSight globally.
- High-contrast cyan target block outline with optional pulse.
- Target Info HUD near the crosshair.
- Auto Identify Mode with cooldown/debounce.
- Chat or actionbar output through one centralized output helper.
- Persistent JSON client config.
- In-game MineSight settings screen from Minecraft's Options menu.

## Default Keybinds

- `B`: Identify Target
- `N`: Identify Held Item
- `M`: Toggle MineSight
- `H`: Toggle Target Highlight
- `J`: Toggle Target Info HUD
- `K`: Toggle Auto Identify
- Unbound: Reload MineSight Config

## Config

MineSight stores client settings in:

```text
config/minesight.json
```

In a development run, this is usually:

```text
run/config/minesight.json
```

If the config file is missing, MineSight creates it with defaults. If fields are missing, MineSight keeps defaults for those fields and saves an updated file. If the file is invalid, MineSight logs a warning and falls back to defaults.

## Settings Screen

Open the settings screen from either the main menu or pause menu:

```text
Options -> MineSight
```

The screen edits the same persistent config file. It is implemented as a small custom screen and does not require Cloth Config or Mod Menu.

## Planned Features

- Optional Mod Menu integration for users who prefer opening settings from the Mods menu.
- More configurable HUD positioning and styling.
- Entity highlighting.
- Environment scanning summaries.
- Optional narrator/text-to-speech integration through the existing output helper.

## Development

Run the client with:

```powershell
.\gradlew.bat runClient
```

Build with:

```powershell
.\gradlew.bat build
```

## License

This project is available under the CC0 license.
