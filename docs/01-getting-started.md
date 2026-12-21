# 01 · Getting Started

## Requirements
- **JDK 21** (Eclipse Temurin / OpenJDK 21 LTS)
- **Gradle 8.10.2** (pinned in `gradle/wrapper/gradle-wrapper.properties`)
- **Minecraft 1.21.1 + NeoForge 21.1.77+** (for the `neoforge/1.21.1` adapter)

## 1. Publish Locally
```bash
./gradlew publishToMavenLocal
```
This publishes both `widgetengine-shared` and `neoforge-1.21.1` to `~/.m2/repository/org/julihyro/studios/widgetengine/`.

## 2. Add to Your Mod
In your mod's root `build.gradle.kts`:
```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}
```
In your NeoForge module's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("org.julihyro.studios.widgetengine:neoforge-1.21.1:0.1.0")
}
```
Declare the dependency in your `META-INF/neoforge.mods.toml`:
```toml
[[dependencies.your_mod_id]]
modId="julihyro_widgetengine"
type="required"
versionRange="[0.1.0,)"
ordering="AFTER"
side="CLIENT"
```

## 3. Build Your First Screen
```java
package com.example.mymod.client;

import net.minecraft.network.chat.Component;
import org.julihyro.studios.widgetengine.api.BasicWidgets;
import org.julihyro.studios.widgetengine.api.Geometry;
import org.julihyro.studios.widgetengine.api.LayoutWidgets;
import org.julihyro.studios.widgetengine.api.WidgetHost;
import org.julihyro.studios.widgetengine.internal.neoforge.WidgetEngineScreen;

public final class HelloScreen extends WidgetEngineScreen {
    public HelloScreen() {
        super(Component.literal("Hello WidgetEngine"));
    }

    @Override
    protected void buildUi(WidgetHost host) {
        LayoutWidgets.Column root = new LayoutWidgets.Column();
        root.setPadding(Geometry.Padding.all(16)).setGap(8);

        LayoutWidgets.Panel card = new LayoutWidgets.Panel();
        card.setPadding(Geometry.Padding.all(12));

        LayoutWidgets.Column cardBody = new LayoutWidgets.Column();
        cardBody.setGap(6);
        cardBody.addChild(new BasicWidgets.Label("Welcome to Julihyro WidgetEngine!").setShadow(true));
        cardBody.addChild(new BasicWidgets.Button("Close", this::onClose).setPrimary(true));

        card.addChild(cardBody);
        root.addChild(card);
        host.setRoot(root);
    }
}
```
Open it in game with `Minecraft.getInstance().setScreen(new HelloScreen());`.
