repositories {
    maven("https://mvn.lumine.io/repository/maven-public/")
}

dependencies {
    implementation(project(":api"))
    compileOnly("org.spigotmc:spigot-api:1.16.4-R0.1-SNAPSHOT")
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.0.7") { isTransitive = false }
}
