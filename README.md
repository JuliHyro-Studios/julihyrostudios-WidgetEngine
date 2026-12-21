# Julihyro WidgetEngine

A **standalone, code-driven UI engine** for Minecraft mods built by **Julihyro Studios**.
Design modern, scalable, zero-PNG GUIs using a pure-Java layout tree separated cleanly from Minecraft and modloader APIs.

- **Current Target:** Minecraft `1.21.1` · NeoForge (`21.1.77+`)
- **Coordinates:** `org.julihyro.studios.widgetengine:neoforge-1.21.1:0.1.0`
- **Pure Core:** `org.julihyro.studios.widgetengine:widgetengine-shared:0.1.0` (zero Minecraft / modloader dependencies)

## Quick Links
- [01 · Getting Started](docs/01-getting-started.md)
- [02 · Architecture & Layering](docs/02-architecture.md)
- [03 · Widget Catalog & Layouts](docs/03-widgets-and-layouts.md)
- [04 · Z-Layers, Scissor Clipping & Events](docs/04-layers-scissor-events.md)
- [05 · Theming & Custom Widgets](docs/05-theming-and-custom-widgets.md)
- [06 · Publishing & Multi-Version Porting](docs/06-publishing-and-porting.md)
- [07 · Advanced Roadmap](docs/07-roadmap.md)

## Quick Start
```bash
./gradlew publishToMavenLocal
```
Then in any consuming mod:
```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation("org.julihyro.studios.widgetengine:neoforge-1.21.1:0.1.0")
}
```
