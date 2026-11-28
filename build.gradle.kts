plugins {
    id("java")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
    id("de.eldoria.plugin-yml.bukkit") version "0.9.0"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

group = "ac.eva"
version = "1.2.0"

repositories {
    mavenCentral()
}

dependencies {
    paperweight.paperDevBundle("26.3.build.265-stable")

    listOf(
        "org.incendo:cloud-core",
        "org.incendo:cloud-annotations",
    ).forEach {
        bukkitLibrary("$it:2.0.0")
    }
    bukkitLibrary("org.incendo:cloud-paper:2.0.0-beta.16")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

bukkit {
    description = "plugin manager supporting paper plugins"
    authors = listOf("xyzeva")
    main = "ac.eva.cork.CorkPlugin"
    foliaSupported = true
    apiVersion = "26.3"
}
