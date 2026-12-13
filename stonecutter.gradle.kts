plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.3"

tasks.register<Copy>("collectJars") {
    group = "build"
    description = "Builds all target Minecraft versions and collects jars into build/releases"

    val remapVersions = listOf("1.21.4", "1.21.8", "1.21.11")
    val unobfVersions = listOf("26.2", "26.3")

    for (ver in remapVersions) {
        val sub = project(":$ver")
        dependsOn(sub.tasks.named("build"))
        from(sub.layout.projectDirectory.dir("build/libs")) {
            include("armordurabilityshow-*.jar")
            exclude("*-sources.jar", "*-dev.jar")
        }
    }
    for (ver in unobfVersions) {
        val sub = project(":$ver")
        dependsOn(sub.tasks.named("build"))
        from(sub.layout.projectDirectory.dir("build/libs")) {
            include("armordurabilityshow-*.jar")
            exclude("*-sources.jar", "*-dev.jar")
        }
    }
    into(layout.buildDirectory.dir("releases"))
}
