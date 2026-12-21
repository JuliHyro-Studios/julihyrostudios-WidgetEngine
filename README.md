# Julihyro WidgetEngine

[![Modrinth](https://img.shields.io/badge/Modrinth-julihyro--widgetengine-1bd96a?logo=modrinth&logoColor=white)](https://modrinth.com/project/julihyro-widgetengine)
[![GitHub](https://img.shields.io/badge/GitHub-JuliHyro--Studios-181717?logo=github&logoColor=white)](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A.svg)](#installation)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.77+-orange.svg)](#installation)

A **standalone, code-driven UI engine** for Minecraft mods by **Julihyro Studios**.
Build crisp, scalable, zero-PNG interfaces with a pure-Java layout tree completely decoupled from Minecraft and modloader APIs.

## Highlights
- **Pure Java 21 core (`shared-engine`):** Zero Minecraft or modloader imports — ready to port across versions and loaders via `DrawContextPort`.
- **Two-pass Measure / Arrange layout:** Predictable, anti-overlap sizing with `Column`, `Row`, `Stack`, `Panel`, and `Spacer` (`padding`, `gap`, `crossAlignment`, `flexWeight`).
- **Z-Layer stack & scissor clipping:** Strict `BASE`, `POPUP`, `DRAG GHOST`, and `TOOLTIP` passes with intersection-safe `ScissorStack` so popups cleanly stay above 3D `ItemStack` models.
- **Built-in high-FPS widgets:** `ScrollView`, viewport-culled `VirtualList<T>`, lazy-built `TabContainer`, `Label`, `Button`, and `TextInput`.
- **Public Modrinth Maven:** Zero-token Gradle dependency directly from `https://api.modrinth.com/maven`.

## Installation

Add Modrinth Maven to your `build.gradle.kts` (no token required):

```kotlin
repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

dependencies {
    implementation("maven.modrinth:julihyro-widgetengine:0.1.0+mc1.21.1-neoforge")
}
```

Declare the dependency in `META-INF/neoforge.mods.toml`:

```toml
[[dependencies.your_mod_id]]
modId = "julihyro_widgetengine"
type = "required"
versionRange = "[0.1.0,)"
ordering = "AFTER"
side = "CLIENT"
```

## Wiki & Documentation
- [01 · Getting Started](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/01-getting-started.md)
- [02 · Architecture & Layering](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/02-architecture.md)
- [03 · Widget Catalog & Layouts](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/03-widgets-and-layouts.md)
- [04 · Z-Layers, Scissor Clipping & Events](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/04-layers-scissor-events.md)
- [05 · Theming & Custom Widgets](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/05-theming-and-custom-widgets.md)
- [06 · Publishing & Multi-Version Porting](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/06-publishing-and-porting.md)
- [07 · Advanced Roadmap](https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/blob/main/docs/07-roadmap.md)

## Links
- **Modrinth:** https://modrinth.com/project/julihyro-widgetengine
- **Source Code:** https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine
- **Issues:** https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine/issues

## License
Licensed under the **Apache License 2.0**. See [LICENSE](LICENSE) for details.
Copyright © 2026 Julihyro Studios.
