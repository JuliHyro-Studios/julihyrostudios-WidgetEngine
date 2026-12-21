# 06 · Publishing & Multi-Version Porting

Official pages:
- **Modrinth:** https://modrinth.com/project/julihyro-widgetengine
- **GitHub:** https://github.com/JuliHyro-Studios/julihyrostudios-WidgetEngine
- **License:** Apache 2.0

## Automated Publishing to Modrinth Maven
Every build uploaded to Modrinth is automatically served on **Modrinth Maven** (`https://api.modrinth.com/maven`). Consumers never need a token or account.

### 1. One-Time Setup
1. Confirm `modrinth_project_id=julihyro-widgetengine` in `gradle.properties` matches your Modrinth slug or 8-char project ID.
2. Create a Modrinth Personal Access Token (Settings → Personal access tokens) with:
   - `CREATE_VERSION` — uploads new releases
   - `PROJECT_WRITE` — syncs `README.md` to the Modrinth description
3. Add it to GitHub Repository Secrets (**Settings → Secrets and variables → Actions**) as `MODRINTH_TOKEN`.

### 2. Release a New Version
1. Bump `widget_engine_version` in `gradle.properties` (e.g. `0.2.0`).
2. Commit and push a matching Git tag:
   ```bash
   git tag v0.2.0
   git push origin v0.2.0
   ```
3. GitHub Actions (`.github/workflows/publish-modrinth.yml`) automatically runs:
   - Builds `:neoforge-1.21.1` (runtime `.jar` + `-sources.jar`)
   - Uploads to Modrinth with version format `<version>+mc<mcVersion>-neoforge`
   - Syncs `README.md` to the Modrinth project page

### 3. Manual Publish (Optional)
```bash
export MODRINTH_TOKEN=mrp_your_token_here
./gradlew :neoforge-1.21.1:modrinth :neoforge-1.21.1:modrinthSyncBody -PincludeNeoForge=true
```

### 4. Consuming from Any Mod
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

## Porting to a New Loader or Minecraft Version
1. Create a new adapter folder such as `fabric/1.21.1/` or `neoforge/1.21.4/`.
2. Depend on `api(project(":shared-engine"))` — **zero changes** required in `shared-engine`.
3. Implement `DrawContextPort` and a thin `Screen` subclass delegating render & input to `WidgetHost`.
4. Add a conditional `include(...)` block in `settings.gradle.kts` so the root Gradle file remains 100% plugin-free.
5. Add a matching Modrinth publish job in `.github/workflows/publish-modrinth.yml` with the new loader tag.
