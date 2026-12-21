rootProject.name = "julihyrostudios-WidgetEngine"

include("shared-engine")

// Adapter modules are isolated so root Gradle never forces a modloader plugin on shared-engine.
// To build neoforge/1.21.1, run Gradle inside neoforge/1.21.1 or pass -PincludeNeoForge=true.
if (providers.gradleProperty("includeNeoForge").orNull == "true") {
    include("neoforge-1.21.1")
    project(":neoforge-1.21.1").projectDir = file("neoforge/1.21.1")
}
