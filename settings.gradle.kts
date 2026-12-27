rootProject.name = "MagicCosmetics"

include("api", "plugin", "bungeecord", "velocity", "meg3_support", "meg4_support")

// Every v1_xx_Rx / v26_x folder with sources is an NMS module (versions live in build.gradle.kts).
rootDir.listFiles()!!
    .filter { it.name.matches(Regex("v\\d+_.+")) && it.resolve("src").isDirectory }
    .sorted()
    .forEach { include(it.name) }
