package moreprofiling

enum class PlatformVersions(
    val javaRelease: Int,
    val fabricLoader: String,
    val javaFml: String,
    val kotlinForForge: String,
) {
    FORGE_47(17, "0.19.2", "47", "thedarkcolour:kotlinforforge:4.11.0"),
    NEOFORGE_21(21, "0.19.2", "4", "thedarkcolour:kotlinforforge-neoforge:5.4.0"),
    NEOFORGE_26(25, "0.20.1", "11", "thedarkcolour:kotlinforforge-neoforge:6.6.0"),
}

data class GameVersion(
    val minecraft: String,
    val fmlVersion: String,
    val platform: PlatformVersions,
) {
    // Only the 26.x releases accept patches across the entire minor series.
    val series = if (platform == PlatformVersions.NEOFORGE_26) minecraft.split('.').take(2).joinToString(".") else null
    val nextSeries = series?.let { "${it.substringBefore('.')}.${it.substringAfter('.').toInt() + 1}" }
}

val supportedGames = listOf(
    GameVersion("1.20.1", "47.4.29", PlatformVersions.FORGE_47),
    GameVersion("1.21", "21.0.76-beta", PlatformVersions.NEOFORGE_21),
    GameVersion("1.21.1", "21.1.228", PlatformVersions.NEOFORGE_21),
    GameVersion("26.1.2", "26.1.2.130", PlatformVersions.NEOFORGE_26),
    GameVersion("26.2", "26.2.0.95", PlatformVersions.NEOFORGE_26),
    GameVersion("26.3", "26.3.0.119", PlatformVersions.NEOFORGE_26),
    GameVersion("26.4", "26.4.0.33-beta", PlatformVersions.NEOFORGE_26),
)
