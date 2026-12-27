plugins {
    id("com.gradleup.shadow")
}

version = "3.1.1"

repositories {
    maven("https://repo.oraxen.com/releases")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.codemc.org/repository/maven-releases/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.mcage.cn/repository/maven-public/")
    maven("https://oss.sonatype.org/content/repositories/snapshots/")
    maven("https://maven.citizensnpcs.co/repo")
    maven("https://repo.opencollab.dev/maven-snapshots/")
    maven("https://repo.pyr.lol/snapshots")
    maven("https://maven.enginehub.org/repo/")
    maven("https://repo.william278.net/releases")
    maven("https://repo.onarandombox.com/content/groups/public/")
    maven("https://repo.nexomc.com/releases")
}

dependencies {
    // Bundled in the final jar
    implementation(project(":api"))
    implementation(project(":meg3_support"))
    implementation(project(":meg4_support"))
    implementation(project(":bungeecord"))
    implementation(project(":velocity"))
    @Suppress("UNCHECKED_CAST")
    (rootProject.extra["nmsModules"] as Set<String>).forEach { implementation(project(":$it")) }
    implementation("com.zaxxer:HikariCP:5.0.1")
    implementation("org.slf4j:slf4j-api:2.0.0-alpha1")

    // Provided by the server. This module must not use NMS: that goes in the v1_xx_Rx modules.
    compileOnly("org.spigotmc:spigot-api:1.19.3-R0.1-SNAPSHOT")
    compileOnly("com.mojang:authlib:2.3.31") { isTransitive = false }
    compileOnly("commons-lang:commons-lang:2.6")

    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.8")

    // Provided by other plugins: only their own classes are needed.
    listOf(
        "com.nexomc:nexo:1.1.0",
        "com.github.LoneDev6:api-itemsadder:3.6.3-beta-14",
        "io.th0rgal:oraxen:1.165.0",
        "me.clip:placeholderapi:2.11.0",
        "net.luckperms:api:5.4",
        "net.citizensnpcs:citizens-main:2.0.30-SNAPSHOT",
        "lol.pyr:znpcsplus-api:2.0.0-SNAPSHOT",
        "net.skinsrestorer:skinsrestorer-api:15.0.1",
        "com.github.FrancoBM12:API-MagicCrates:1.5.5",
        "com.github.FrancoBM12:API-MagicGestures:1.0.0",
        "net.william278.husksync:husksync-bukkit:3.6.6",
        "net.craftersland.data.bridge:mpdb:4.11.0",
        "com.onarandombox.multiversecore:Multiverse-Core:4.3.1",
        "com.onarandombox.multiverseinventories:Multiverse-Inventories:4.2.4-SNAPSHOT",
    ).forEach { compileOnly(it) { isTransitive = false } }
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = "11"
    targetCompatibility = "11"
}

tasks.processResources {
    val props = mapOf("version" to project.version.toString())
    inputs.properties(props)
    filesMatching("plugin.yml") {
        filter { it.replace("\${project.version}", props.getValue("version")) }
    }
}

tasks.jar {
    archiveClassifier = "plain"
}

tasks.shadowJar {
    archiveBaseName = "MagicCosmetics"
    archiveClassifier = ""
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}
