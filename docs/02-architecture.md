# 02 · Architecture & Layering

WidgetEngine is split into two strictly decoupled layers so future Minecraft versions or modloaders (Fabric, Forge, NeoForge 1.21.x+) never require rewriting UI logic.

```
julihyrostudios-WidgetEngine/
├── build.gradle.kts          # Pure Gradle root (zero modloader plugins)
├── settings.gradle.kts       # Includes shared-engine + optional neoforge-1.21.1
├── shared-engine/            # Pure Java 21 (0 Minecraft / Modloader deps)
│   └── org.julihyro.studios.widgetengine.api.*
└── neoforge/1.21.1/          # NeoForge 1.21.1 adapter (ModDevGradle 2.0.78)
    └── org.julihyro.studios.widgetengine.internal.neoforge.*
```

## The `DrawContextPort` Boundary
`shared-engine` never touches `GuiGraphics`, `Font`, `Screen`, or `ItemStack`. Every drawing primitive goes through `DrawContextPort`:
- `fillRect`, `drawBorder`, `fillRoundedRect`, `drawRoundedBorder`
- `drawText`, `measureTextWidth`, `fontHeight`
- `drawTextureRegion`, `drawItemIcon`, `drawTooltip`
- `pushScissor` / `popScissor` (backed by `ScissorStack` intersection math)
- `pushLayerZ` / `popLayerZ` (separates flat popup panels from 3D `ItemStack` depth at `Z = 150`)

## Two-Pass Layout (Anti-Overlap Guarantee)
1. **Measure pass:** `widget.measure(Constraints)` returns the desired `Size` clamped to `[min, max]`.
2. **Arrange pass:** `widget.arrange(Rect)` assigns exact non-overlapping `(x, y, width, height)` coordinates to every child using `padding`, `gap`, `crossAlignment`, and `flexWeight`.
