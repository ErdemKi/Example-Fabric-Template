plugins {
    id("net.fabricmc.fabric-loom-remap")
    `maven-publish`
}

group = property("group") as String
version = property("version") as String

base {
    archivesName.set("${property("name")}")
}

dependencies {
    // Minecraft & Fabric
    minecraft("com.mojang:minecraft:${property("minecraft-v")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("fabric-loader-v")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric-api-v")}")
}

fabricApi {
    configureDataGeneration {
        client = true
    }
}

tasks.processResources {
    val modVersion = project.version.toString()
    val modName = providers.gradleProperty("name").get()

    inputs.property("version", modVersion)
    inputs.property("name", modName)

    filesMatching("fabric.mod.json") {
        expand(
            mapOf(
                "version" to modVersion,
                "name" to modName
            )
        )
    }
}

tasks.jar {
    from("LICENSE")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifact(tasks.remapJar)
            artifact(tasks.remapSourcesJar)

            pom {
                name.set("example")
                description.set("example")
            }
        }
    }
    repositories {
        maven {
            name = "Local"
            url = uri(layout.projectDirectory.dir("maven-publish"))
        }
    }
}