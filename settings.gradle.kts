rootProject.name = "MagicCosmetics"

include("api", "plugin", "bungeecord", "velocity", "meg3_support", "meg4_support")

// Every folder in nms/ with sources is an NMS module (their versions live in build.gradle.kts).
rootDir.resolve("nms").listFiles()!!
    .filter { it.resolve("src").isDirectory }
    .sorted()
    .forEach { include("nms:${it.name}") }
