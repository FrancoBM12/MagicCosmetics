repositories {
    // The published POM of R3.1.8 declares version R3.1.6 and Gradle rejects it: use only the jar.
    exclusiveContent {
        forRepository {
            maven("https://mvn.lumine.io/repository/maven-public/") {
                metadataSources { artifact() }
            }
        }
        filter { includeModule("com.ticxo.modelengine", "api") }
    }
}

dependencies {
    implementation(project(":api"))
    compileOnly("org.spigotmc:spigot-api:1.16.4-R0.1-SNAPSHOT")
    compileOnly("com.ticxo.modelengine:api:R3.1.8") { isTransitive = false }
}
