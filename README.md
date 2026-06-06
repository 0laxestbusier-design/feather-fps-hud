# BetterF3 FPS HUD (Fabric)

Disguised BetterF3 client mod with configurable fake FPS display, HUD drag/edit, hide/show toggle, and FPS spoofing compatible with [FPS-Display](https://github.com/Grayray75/FPS-Display).

## Download

Pre-built jars are attached to the [latest GitHub release](https://github.com/0laxestbusier-design/feather-fps-hud/releases/latest). Pick the file that matches your Minecraft version:

| File | Minecraft versions |
|------|-------------------|
| `BetterF3-17.0.0-Fabric-1.21-1.21.8.jar` | 1.21 through 1.21.8 |
| `BetterF3-17.0.0-Fabric-1.21.9-1.21.10.jar` | 1.21.9, 1.21.10 |
| `BetterF3-17.0.0-Fabric-1.21.11.jar` | 1.21.11 |

Requires **Fabric Loader** and **Fabric API** for your Minecraft version. Drop the correct jar into your `mods` folder.

## Controls

- **H** — open/close HUD editor (drag to move, click for Hide/Show menu)

## Build from source

```powershell
.\build-all.ps1
```

Built jars are written to `dist/`. The default `./gradlew build` targets Minecraft 1.21.11 only.

## License

MIT
