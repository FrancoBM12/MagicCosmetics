import javax.inject.Inject

plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.6.1" apply false
}

/**
 * NMS modules. To support a new version: create the folder in nms/, add a line here and a case in
 * MagicCosmetics#onEnable.
 *
 *  - mojangMapped = false: the code uses Spigot names (EntityPlayer, PlayerConnection...).
 *  - mojangMapped = true:  the code uses Mojang names (ServerPlayer, ServerGamePacketListenerImpl...)
 *    and the jar is remapped to Spigot names. Only for 1.17 - 1.21.11, and requires
 *    `java -jar BuildTools.jar --rev <version> --remapped`.
 *  - 26.1+: Minecraft is no longer obfuscated, so use mojangMapped = false (nothing to remap)
 *    and java = 25.
 */
data class Nms(val minecraft: String, val mojangMapped: Boolean = false, val java: Int = 21)

val nmsModules = mapOf(
    "v1_16_R3" to Nms("1.16.4"),
    "v1_17_R1" to Nms("1.17.1", mojangMapped = true),
    "v1_18_R1" to Nms("1.18.1", mojangMapped = true),
    "v1_18_R2" to Nms("1.18.2", mojangMapped = true),
    "v1_19_R1" to Nms("1.19", mojangMapped = true),
    "v1_19_R2" to Nms("1.19.3", mojangMapped = true),
    "v1_19_R3" to Nms("1.19.4", mojangMapped = true),
    "v1_20_R1" to Nms("1.20", mojangMapped = true),
    "v1_20_R2" to Nms("1.20.2", mojangMapped = true),
    "v1_20_R3" to Nms("1.20.4", mojangMapped = true),
    "v1_20_R4" to Nms("1.20.6", mojangMapped = true),
    "v1_21_R1" to Nms("1.21", mojangMapped = true),
    "v1_21_R2" to Nms("1.21.3", mojangMapped = true),
    "v1_21_R3" to Nms("1.21.4", mojangMapped = true),
    "v1_21_R4" to Nms("1.21.5", mojangMapped = true),
    "v1_21_R5" to Nms("1.21.8", mojangMapped = true),
    "v1_21_R6" to Nms("1.21.10", mojangMapped = true),
    "v1_21_R7" to Nms("1.21.11", mojangMapped = true),
    "v26_R1" to Nms("26.1", java = 25),
)
extra["nmsModules"] = nmsModules.keys

allprojects {
    group = "com.francobm.magicosmetics"
    version = "1.4-SNAPSHOT"
}

// ":nms" is only a folder.
configure(subprojects.filter { it.path != ":nms" }) {
    apply(plugin = "java-library")

    repositories {
        // Spigot with NMS (BuildTools) and artifacts that are only installed locally.
        mavenLocal()
        mavenCentral()
        maven("https://repo.codemc.io/repository/nms/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://libraries.minecraft.net/")
        maven("https://jitpack.io")
    }

    java.toolchain.languageVersion = JavaLanguageVersion.of(21)

    dependencies {
        // The plugin module contains the real version of these classes.
        if (project.name != "plugin") compileOnly("com.github.FrancoBM12:API-MagicCosmetics:2.2.9")
        compileOnly("org.joml:joml:1.10.5")
    }

    // source/target instead of --release: NMS jars are compiled for newer Java versions.
    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        sourceCompatibility = "8"
        targetCompatibility = "8"
        options.compilerArgs.add("-Xlint:-options")
    }
}

/** Mojang -> obfuscated -> Spigot, with SpecialSource (the same tool used by Spigot). */
@CacheableTask
abstract class RemapToSpigot : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val input: RegularFileProperty
    @get:Classpath abstract val specialSource: ConfigurableFileCollection
    @get:Classpath abstract val mojangJar: ConfigurableFileCollection
    @get:Classpath abstract val obfuscatedJar: ConfigurableFileCollection
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE) abstract val mojangMappings: ConfigurableFileCollection
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE) abstract val spigotMappings: ConfigurableFileCollection
    @get:OutputFile abstract val output: RegularFileProperty
    @get:Inject abstract val execOps: ExecOperations

    @TaskAction
    fun remap() {
        val obfuscated = temporaryDir.resolve("obfuscated.jar")
        run(mojangJar, input.get().asFile, obfuscated, mojangMappings.singleFile, "--reverse")
        run(obfuscatedJar, obfuscated, output.get().asFile, spigotMappings.singleFile)
    }

    private fun run(inheritance: FileCollection, from: File, to: File, mappings: File, vararg extra: String) {
        execOps.javaexec {
            classpath(specialSource, inheritance)
            mainClass = "net.md_5.specialsource.SpecialSource"
            maxHeapSize = "768m" // one process per module runs at the same time
            args("--live", "-q", "-i", from, "-o", to, "-m", mappings, *extra)
        }
    }
}

nmsModules.forEach { (name, nms) ->
    project(":nms:$name") {
        val mc = "${nms.minecraft}-R0.1-SNAPSHOT"

        java.toolchain.languageVersion = JavaLanguageVersion.of(nms.java)
        // Minecraft libraries need a newer Java than the bytecode we generate.
        configurations.named("compileClasspath") {
            attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, nms.java)
        }

        dependencies {
            implementation(project(":api"))
            compileOnly("org.spigotmc:spigot:$mc" + if (nms.mojangMapped) ":remapped-mojang" else "")
        }

        if (nms.mojangMapped) {
            fun files(vararg notations: String, transitive: Boolean = false) = configurations.detachedConfiguration(
                *notations.map { project.dependencies.create(it) }.toTypedArray()
            ).apply { isTransitive = transitive }

            val jar = tasks.named<Jar>("jar") { archiveClassifier = "mojang" }
            val remap = tasks.register<RemapToSpigot>("remapToSpigot") {
                input = jar.flatMap { it.archiveFile }
                specialSource.from(files("net.md-5:SpecialSource:1.11.6", transitive = true))
                mojangJar.from(files("org.spigotmc:spigot:$mc:remapped-mojang"))
                obfuscatedJar.from(files("org.spigotmc:spigot:$mc:remapped-obf"))
                mojangMappings.from(files("org.spigotmc:minecraft-server:$mc:maps-mojang@txt"))
                spigotMappings.from(files("org.spigotmc:minecraft-server:$mc:maps-spigot@csrg"))
                output = layout.buildDirectory.file("libs/$name-$version.jar")
            }
            // The other modules must only ever see the remapped jar.
            listOf("apiElements", "runtimeElements").forEach {
                configurations.named(it) {
                    outgoing.artifacts.clear()
                    outgoing.variants.clear()
                    outgoing.artifact(remap.flatMap { task -> task.output })
                }
            }
            tasks.named("assemble") { dependsOn(remap) }
        }
    }
}
