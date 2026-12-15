plugins {
    id("net.fabricmc.fabric-loom")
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
    implementation("net.fabricmc:fabric-loader:${property("fabric-loader-v")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric-api-v")}")
}

fabricApi {
    configureDataGeneration {
        client = true
    }
}

tasks.processResources {
    val modVersion = project.version.toString()
    val modName = providers.gradleProperty("name").get()
    val modId = providers.gradleProperty("id").get()
    val minecraft = providers.gradleProperty("minecraft-v").get()
    val fabricLoader = providers.gradleProperty("fabric-loader-v").get()

    inputs.property("version", modVersion)
    inputs.property("name", modName)
    inputs.property("id", modId)
    inputs.property("minecraft", minecraft)
    inputs.property("fabricloader", fabricLoader)

    filesMatching("fabric.mod.json") {
        expand(
            mapOf(
                "version" to modVersion,
                "name" to modName,
                "id" to modId,
                "minecraft" to minecraft,
                "fabricLoader" to fabricLoader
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

    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifact(tasks.jar)

            artifactId = property("id").toString()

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