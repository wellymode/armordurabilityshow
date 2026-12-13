plugins {
    id("net.fabricmc.fabric-loom") version "1.20.2"
}

version = "${property("mod_version")}+mc${property("minecraft_version")}"
group = property("maven_group").toString()

base {
    archivesName.set("${property("mod_id")}-${property("mod_version")}+mc${property("minecraft_version")}")
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod_version").toString(),
        "mc_dep" to project.property("mc_dep").toString(),
        "loader_version" to project.property("loader_version").toString(),
        "java_version" to project.property("java_version").toString(),
        "mod_id" to project.property("mod_id").toString(),
        "mod_name" to project.property("mod_name").toString()
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

val modId = project.property("mod_id").toString()
val modVersion = project.property("mod_version").toString()
val mcVersion = project.property("minecraft_version").toString()

tasks.jar {
    archiveBaseName.set("$modId-$modVersion+mc$mcVersion")
    archiveVersion.set("")
}
