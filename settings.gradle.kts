pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

rootProject.name = "ArmorDurabilityShow"

stonecutter {
    create(rootProject) {
        version("1.21.4").buildscript("build.remap.gradle.kts")
        version("1.21.8").buildscript("build.remap.gradle.kts")
        version("1.21.11").buildscript("build.remap.gradle.kts")
        version("26.2").buildscript("build.unobf.gradle.kts")
        version("26.3").buildscript("build.unobf.gradle.kts")
        vcsVersion = "26.3"
    }
}
