plugins {
    `java-library`
    `maven-publish`
    id("net.neoforged.moddev") version "2.0.78"
    id("com.modrinth.minotaur") version "2.10.0"
}

val mcVersion = providers.gradleProperty("minecraft_version").orElse("1.21.1").get()
val widgetVersion = providers.gradleProperty("widget_engine_version").orElse("0.1.0").get()
val fullVersion = "${widgetVersion}+mc${mcVersion}-neoforge"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    withSourcesJar()
}

val sharedEngine = project(":shared-engine")
evaluationDependsOn(":shared-engine")

neoForge {
    version = providers.gradleProperty("neo_version").orElse("21.1.77").get()
    mods {
        create("julihyro_widgetengine") {
            sourceSet(sourceSets.main.get())
            sourceSet(sharedEngine.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }
}

dependencies {
    api(project(":shared-engine"))
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("julihyro-widgetengine")
    archiveVersion.set(fullVersion)
    from(sharedEngine.extensions.getByType<SourceSetContainer>().getByName("main").output)
}

tasks.named<Jar>("sourcesJar") {
    archiveBaseName.set("julihyro-widgetengine")
    archiveVersion.set(fullVersion)
    from(sharedEngine.extensions.getByType<SourceSetContainer>().getByName("main").allSource)
}

modrinth {
    token.set(providers.environmentVariable("MODRINTH_TOKEN"))
    projectId.set(providers.gradleProperty("modrinth_project_id").orElse("julihyro-widgetengine").get())
    versionNumber.set(fullVersion)
    versionName.set("Julihyro WidgetEngine $widgetVersion (NeoForge $mcVersion)")
    versionType.set(providers.gradleProperty("release_type").orElse("release").get())
    uploadFile.set(tasks.named("jar"))
    additionalFiles.add(tasks.named("sourcesJar"))
    gameVersions.add(mcVersion)
    loaders.add("neoforge")
    changelog.set(providers.environmentVariable("RELEASE_CHANGELOG").orElse("Release $fullVersion"))
    val readmeFile = rootProject.file("README.md")
    if (readmeFile.exists()) {
        syncBodyFrom.set(readmeFile.readText())
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = "org.julihyro.studios.widgetengine"
            artifactId = "neoforge-1.21.1"
            version = fullVersion
            pom {
                name.set("Julihyro WidgetEngine (NeoForge $mcVersion)")
                description.set("Reusable code-driven Widget Engine for Minecraft mods by Julihyro Studios.")
                organization {
                    name.set("Julihyro Studios")
                }
            }
        }
    }
    repositories {
        mavenLocal()
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}
