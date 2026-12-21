# 06 · Publishing & Multi-Version Porting

## Publishing to Modrinth Maven (Public, Zero-Token for Consumers)
Every version uploaded to Modrinth is automatically served on **Modrinth Maven** (`https://api.modrinth.com/maven`). Consumers do **not** need any token or credentials.

### 1. One-time Modrinth Setup
1. Create a new project on Modrinth with type **Mod / Library** (e.g. slug `julihyro-widgetengine`).
2. Update `modrinth_project_id` in `gradle.properties` to your exact slug or 8-character Modrinth Project ID.
3. Generate a Modrinth Personal Access Token (Account Settings → Personal Access Tokens) with scopes:
   - `CREATE_VERSION` (required for `modrinth` task)
   - `PROJECT_WRITE` (required for `modrinthSyncBody` task)
4. Store that token in GitHub repo Secrets as `MODRINTH_TOKEN`.

### 2. Publish a New Release
**Option A — Automatic via GitHub Actions (recommended):**
```bash
git tag v0.1.0
git push origin v0.1.0
```
The workflow in `.github/workflows/publish-modrinth.yml` builds `:neoforge-1.21.1`, uploads both the runtime `.jar` and `-sources.jar` to Modrinth, and syncs `README.md` to the Modrinth project description.

**Option B — Manual from your terminal:**
```bash
export MODRINTH_TOKEN=mrp_your_token_here
./gradlew :neoforge-1.21.1:modrinth -PincludeNeoForge=true
```
(Optionally append `:neoforge-1.21.1:modrinthSyncBody` to sync `README.md`.)

### 3. Consuming from Another Mod (No Tokens Needed)
In the consumer mod's `build.gradle.kts`:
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
Notice the version matches `versionNumber` (`0.1.0+mc1.21.1-neoforge`). You can also pin by Modrinth's 8-char version ID if preferred.

### Local Testing Fallback
If you need to test unreleased local changes before tagging a Modrinth release, run:
```bash
./gradlew :neoforge-1.21.1:publishToMavenLocal -PincludeNeoForge=true
```
Never ship a consumer mod pointing solely to `mavenLocal()`.

## Porting to a New Loader or Minecraft Version
1. Create a new folder such as `fabric/1.21.1/` or `neoforge/1.21.4/`.
2. Depend on `api(project(":shared-engine"))` — **zero changes** required in `shared-engine`.
3. Implement `DrawContextPort` (10 small methods) and a thin `Screen` bridge delegating input & render to `WidgetHost`.
4. Add a conditional `include(...)` block inside `settings.gradle.kts` so the root Gradle file stays 100% plugin-free.
