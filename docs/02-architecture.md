# 02 · Architecture & Layering

Julihyro WidgetEngine is strictly split into a **pure-Java core** and **thin platform adapters**, so future Minecraft versions or loaders (Fabric, Forge, NeoForge 1.21.x+) never require rewriting UI logic.

```text
julihyrostudios-WidgetEngine/
├── .github/workflows/
│   └── publish-modrinth.yml   # Automated Modrinth Maven release on tag v*
├── docs/                      # Standalone wiki documentation (01..07)
├── build.gradle.kts           # Pure Gradle root (zero modloader plugins)
├── settings.gradle.kts        # Includes shared-engine + conditional neoforge-1.21.1
├── gradle.properties          # Version, NeoForge version, Modrinth project ID
├── shared-engine/             # Pure Java 21 (0 Minecraft / Modloader deps)
│   └── org.julihyro.studios.widgetengine.api.*
└── neoforge/1.21.1/           # NeoForge 1.21.1 adapter (ModDevGradle 2.0.78 + Minotaur 2.10.0)
    └── org.julihyro.studios.widgetengine.internal.neoforge.*
```

## The `DrawContextPort` Boundary
`shared-engine` never imports `GuiGraphics`, `Font`, `Screen`, or `ItemStack`. Every drawing primitive is routed through `DrawContextPort`:
- Primitives: `fillRect`, `drawBorder`, `fillRoundedRect`, `drawRoundedBorder`
- Text: `drawText`, `measureTextWidth`, `fontHeight`
- Assets: `drawTextureRegion`, `drawItemIcon`, `drawTooltip`
- Clipping: `pushScissor` / `popScissor` (backed by `ScissorStack` rectangle intersection)
- Depth: `pushLayerZ` / `popLayerZ` (keeps flat popup chrome cleanly above 3D `ItemStack` models at `Z = 150`)

## Two-Pass Layout (Anti-Overlap Guarantee)
1. **Measure pass:** `widget.measure(Constraints)` returns the desired `Size` clamped to `[min, max]`.
2. **Arrange pass:** `widget.arrange(Rect)` assigns exact non-overlapping `(x, y, width, height)` coordinates to every child using `padding`, `gap`, `crossAlignment`, and `flexWeight`.

## Visibility & Stability Contract
- Public consumer API lives in `org.julihyro.studios.widgetengine.api.*`.
- Loader bridges live under `org.julihyro.studios.widgetengine.internal.*` so modders rely on stable interfaces instead of loader internals.
