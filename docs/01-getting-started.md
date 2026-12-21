# 01 · Getting Started

## Requirements
- **JDK 21** (Eclipse Temurin / OpenJDK 21 LTS)
- **Gradle 8.10.2** (pinned in `gradle/wrapper/gradle-wrapper.properties`)
- **Minecraft 1.21.1 + NeoForge 21.1.77+**

## 1. Add Modrinth Maven to Your Mod
**Julihyro WidgetEngine** is published publicly on [Modrinth](https://modrinth.com/project/julihyro-widgetengine). No authentication token is needed to depend on it.

In your root `build.gradle.kts`:
```kotlin
repositories {
    mavenCentral()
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
```

In your NeoForge module's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("maven.modrinth:julihyro-widgetengine:0.1.0+mc1.21.1-neoforge")
}
```

## 2. Declare the Mod Dependency
Add this to your `META-INF/neoforge.mods.toml`:
```toml
[[dependencies.your_mod_id]]
modId = "julihyro_widgetengine"
type = "required"
versionRange = "[0.1.0,)"
ordering = "AFTER"
side = "CLIENT"
```

## 3. Build Your First Screen
Extend `WidgetEngineScreen` and build your layout tree in `buildUi(WidgetHost host)`:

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

Open it on the client with:
```java
Minecraft.getInstance().setScreen(new HelloScreen());
```

## Local Development Override
If you are actively hacking on WidgetEngine itself before publishing a release tag, you can temporarily run:
```bash
./gradlew :neoforge-1.21.1:publishToMavenLocal -PincludeNeoForge=true
```
and switch your consumer repository to `mavenLocal()` **only for local testing**. Production builds should always point to Modrinth Maven.
