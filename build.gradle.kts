plugins {
    id("dev.kikugie.loom-back-compat")
    id("maven-publish")
}

val modId = "biggerenderchest"
val mcVersion = sc.current.version

group = "com.biggerenderchest"
version = "0.1.1+mc$mcVersion"

repositories {
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}

val fabricApiVersions = mapOf(
    "26.4.1" to "0.170.0+26.4.1",
    "26.3" to "0.161.0+26.3",
    "26.2" to "0.156.0+26.2",
    "26.1.2" to "0.155.2+26.1.2",
    "26.1.1" to "0.155.2+26.1.2",
    "1.21.11" to "0.141.5+1.21.11",
    "1.21" to "0.102.0+1.21",
    "1.21.1" to "0.116.14+1.21.1",
    "1.20.6" to "0.100.8+1.20.6",
    "1.20.4" to "0.97.2+1.20.4",
    "1.20.1" to "0.92.2+1.20.1",
)

val javaVersion = when {
    sc.current.parsed >= "26.1" -> 25
    sc.current.parsed >= "1.20.5" -> 21
    sc.current.parsed >= "1.18" -> 17
    else -> 21
}

base {
    archivesName.set("$modId-$mcVersion")
}

loom {
    mods {
        create(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:0.20.1")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${fabricApiVersions[mcVersion] ?: "0.170.0+26.4.1"}")
}

val minecraftDependency = when (mcVersion) {
    "26.4.1" -> ">=26.4 <26.5"
    "26.3" -> "26.3"
    "26.2" -> ">=26.2 <26.3"
    "26.1.2" -> ">=26.1 <26.2"
    "1.21.1" -> ">=1.21.1 <=1.21.11"
    "1.20.6" -> ">=1.20.5 <=1.20.6"
    "1.20.4" -> ">=1.20.2 <=1.20.4"
    "1.20.1" -> ">=1.20 <=1.20.1"
    else -> mcVersion
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("minecraft_version", minecraftDependency)
    filesMatching("fabric.mod.json") {
        expand(
            "version" to project.version,
            "minecraft_version" to minecraftDependency
        )
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

tasks.register<Copy>("copyBuiltJarToOutputs") {
    dependsOn(loomx.modJar)
    from(loomx.modJar.flatMap { it.archiveFile })
    into(rootProject.layout.projectDirectory.dir("outputs"))
}
