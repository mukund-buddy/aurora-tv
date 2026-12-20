package com.auroratv.launcher.model

import android.net.Uri

enum class NavDestination(val label: String) {
    HOME("Home"),
    APPS("Apps"),
    MEDIA("Media"),
    LIVE_TV("Live TV"),
    SETTINGS("Settings")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    AUTO("Automatic")
}

enum class AccentPreset(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glowHex: Long
) {
    AURORA_VIOLET("Aurora Violet", 0xFF6D5DFC, 0xFF38BDF8, 0xFFA855F7),
    ELECTRIC_CYAN("Electric Cyan", 0xFF38BDF8, 0xFF6D5DFC, 0xFF22D3EE),
    CYBER_ORCHID("Cyber Orchid", 0xFF8B5CF6, 0xFFF472B6, 0xFFA855F7),
    EMERALD_PULSE("Emerald Pulse", 0xFF34D399, 0xFF38BDF8, 0xFF10B981),
    SOLAR_AMBER("Solar Amber", 0xFFFBBF24, 0xFFFB7185, 0xFFF59E0B)
}

enum class AnimationIntensity(val label: String) {
    FULL("Full"),
    SUBTLE("Subtle"),
    OFF("Off")
}

enum class NavPosition(val label: String) {
    LEFT("Left Rail"),
    TOP("Top Bar")
}

enum class CardSize(val label: String, val widthDp: Int, val heightDp: Int) {
    COMPACT("Compact", 172, 100),
    MEDIUM("Medium", 208, 120),
    LARGE("Large", 244, 140)
}

enum class ClockFormat(val label: String) {
    HOUR_24("24-hour"),
    HOUR_12("12-hour")
}

enum class HomeSection(val key: String, val label: String) {
    FAVOURITES("favourites", "Favourites"),
    CONTINUE_WATCHING("continue_watching", "Continue Watching"),
    APPS("apps", "Applications"),
    SYSTEM_WIDGETS("system_widgets", "System Overview");

    companion object {
        fun fromKey(key: String): HomeSection? = entries.firstOrNull { it.key == key }
        val defaultOrder: List<HomeSection> = listOf(
            FAVOURITES,
            CONTINUE_WATCHING,
            APPS,
            SYSTEM_WIDGETS
        )
    }
}

enum class AppsFilter(val label: String) {
    ALL("All"),
    FAVOURITES("Favourites"),
    TV_NATIVE("TV Apps"),
    SIDELOADED("Sideloaded"),
    HIDDEN("Hidden")
}

enum class SettingsSection(val label: String) {
    GENERAL("General"),
    APPEARANCE("Appearance"),
    LAYOUT("Layout"),
    WIFI("Wi-Fi"),
    DISPLAY("Display"),
    SYSTEM("System")
}

enum class WallpaperSourceType {
    BUILTIN_DRAWABLE,
    PROCEDURAL_GRADIENT,
    USER_URI
}

data class WallpaperSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val sourceType: WallpaperSourceType,
    val drawableResName: String? = null,
    val customUri: String? = null,
    val isLightFriendly: Boolean = false
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isLeanback: Boolean,
    val isSystemApp: Boolean,
    val isFavourite: Boolean = false,
    val isHidden: Boolean = false,
    val customOrderIndex: Int = Int.MAX_VALUE
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}

enum class ContentSourceType(val badgeLabel: String) {
    WATCH_NEXT("WATCH NEXT"),
    PINNED("PINNED"),
    SAMPLE("SAMPLE")
}

enum class WatchNextProviderStatus(val summary: String) {
    AVAILABLE("Connected to Android TV Watch Next"),
    EMPTY("No active Watch Next items reported by apps"),
    PERMISSION_RESTRICTED("Restricted by OEM launcher policy — showing pinned items"),
    UNAVAILABLE("TV Provider unavailable on this device")
}

data class ContinueWatchingItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val sourceType: ContentSourceType,
    val packageName: String? = null,
    val intentUri: Uri? = null,
    val posterUri: Uri? = null,
    val progressFraction: Float? = null,
    val durationLabel: String? = null
)

data class RamInfo(
    val totalBytes: Long,
    val availableBytes: Long,
    val isLowMemory: Boolean
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes.toFloat() else 0f
}

data class StorageInfo(
    val totalBytes: Long,
    val availableBytes: Long
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes.toFloat() else 0f
}

data class NetworkInfo(
    val isConnected: Boolean,
    val transportLabel: String,
    val wifiSsid: String?,
    val signalLevel: Int?,
    val rssiDbm: Int? = null,
    val linkSpeedMbps: Int? = null,
    val frequencyMhz: Int? = null,
    val ipv4Address: String? = null,
    val gatewayAddress: String? = null,
    val dnsServers: List<String> = emptyList()
) {
    val frequencyBandLabel: String?
        get() = when {
            frequencyMhz == null || frequencyMhz <= 0 -> null
            frequencyMhz in 2400..2500 -> "2.4 GHz ($frequencyMhz MHz)"
            frequencyMhz in 4900..5900 -> "5 GHz ($frequencyMhz MHz)"
            frequencyMhz >= 5925 -> "6 GHz ($frequencyMhz MHz)"
            else -> "$frequencyMhz MHz"
        }
}

data class BatteryInfo(
    val isSupported: Boolean,
    val percent: Int? = null,
    val isCharging: Boolean = false
)

data class CpuInfo(
    val abi: String,
    val coreCount: Int,
    val hardware: String
)

data class DisplayInfo(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRateHz: Float,
    val supportsHdr: Boolean
) {
    val resolutionTier: String
        get() = when {
            heightPx >= 2100 -> "4K"
            heightPx >= 1000 -> "1080p"
            heightPx >= 700 -> "720p"
            else -> "${widthPx}×${heightPx}"
        }
}

data class SystemSnapshot(
    val deviceModel: String,
    val manufacturer: String,
    val androidVersion: String,
    val apiLevel: Int,
    val ram: RamInfo,
    val storage: StorageInfo,
    val network: NetworkInfo,
    val battery: BatteryInfo,
    val cpu: CpuInfo,
    val display: DisplayInfo,
    val isLiveTvSupported: Boolean,
    val launcherVersion: String
)

data class AchievementToast(
    val id: Long,
    val title: String,
    val subtitle: String
)
