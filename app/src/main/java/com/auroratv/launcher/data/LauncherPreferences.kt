package com.auroratv.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.auroratv.launcher.model.AccentPreset
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.CardSize
import com.auroratv.launcher.model.ClockFormat
import com.auroratv.launcher.model.HomeSection
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.model.NavPosition
import com.auroratv.launcher.model.ThemeMode
import com.auroratv.launcher.wallpaper.WallpaperCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.auroraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aurora_tv_settings"
)

data class LauncherSettings(
    // General
    val defaultDestination: NavDestination = NavDestination.HOME,
    val showSideloadedApps: Boolean = false,
    val clockFormat: ClockFormat = ClockFormat.HOUR_24,
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val weatherLabel: String = "",
    val showRemoteHints: Boolean = true,

    // Appearance
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.AURORA_VIOLET,
    val darkWallpaperId: String = WallpaperCatalog.ID_AURORA_PEAKS,
    val lightWallpaperId: String = WallpaperCatalog.ID_DAWN_HORIZON,
    val separateLightWallpaper: Boolean = true,
    val customDarkWallpaperUri: String? = null,
    val customLightWallpaperUri: String? = null,
    val backgroundDimming: Float = 0.34f,
    val blurIntensity: Float = 0.35f,
    val glassTransparency: Float = 0.62f,
    val cornerRadiusDp: Float = 18f,
    val animationIntensity: AnimationIntensity = AnimationIntensity.FULL,
    val performanceMode: Boolean = false,
    val minecraftMode: Boolean = false,

    // Layout
    val navPosition: NavPosition = NavPosition.LEFT,
    val appGridColumns: Int = 4,
    val cardSize: CardSize = CardSize.MEDIUM,
    val sectionOrder: List<HomeSection> = HomeSection.defaultOrder,
    val showFavouritesSection: Boolean = true,
    val showContinueWatchingSection: Boolean = true,
    val showSampleCardsWhenEmpty: Boolean = true,
    val showSystemWidgetsPanel: Boolean = true,

    // Individual system widgets
    val widgetRam: Boolean = true,
    val widgetStorage: Boolean = true,
    val widgetNetwork: Boolean = true,
    val widgetCpu: Boolean = true,
    val widgetBattery: Boolean = true,
    val widgetDisplay: Boolean = true,

    // App customization
    val favouritePackages: Set<String> = emptySet(),
    val hiddenPackages: Set<String> = emptySet(),
    val appOrder: List<String> = emptyList(),
    val pinnedContentPackages: List<String> = emptyList()
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_DEST = stringPreferencesKey("default_dest")
        val SHOW_SIDELOADED = booleanPreferencesKey("show_sideloaded")
        val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val WEATHER_LABEL = stringPreferencesKey("weather_label")
        val SHOW_REMOTE_HINTS = booleanPreferencesKey("show_remote_hints")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val DARK_WALLPAPER_ID = stringPreferencesKey("dark_wallpaper_id")
        val LIGHT_WALLPAPER_ID = stringPreferencesKey("light_wallpaper_id")
        val SEPARATE_LIGHT_WALLPAPER = booleanPreferencesKey("separate_light_wallpaper")
        val CUSTOM_DARK_URI = stringPreferencesKey("custom_dark_uri")
        val CUSTOM_LIGHT_URI = stringPreferencesKey("custom_light_uri")
        val BG_DIMMING = floatPreferencesKey("bg_dimming")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val PERFORMANCE_MODE = booleanPreferencesKey("performance_mode")
        val MINECRAFT_MODE = booleanPreferencesKey("minecraft_mode")

        val NAV_POSITION = stringPreferencesKey("nav_position")
        val APP_GRID_COLUMNS = intPreferencesKey("app_grid_columns")
        val CARD_SIZE = stringPreferencesKey("card_size")
        val SECTION_ORDER = stringPreferencesKey("section_order")
        val SHOW_FAVOURITES = booleanPreferencesKey("show_favourites")
        val SHOW_CONTINUE_WATCHING = booleanPreferencesKey("show_continue_watching")
        val SHOW_SAMPLE_CARDS = booleanPreferencesKey("show_sample_cards")
        val SHOW_SYSTEM_WIDGETS = booleanPreferencesKey("show_system_widgets")

        val WIDGET_RAM = booleanPreferencesKey("widget_ram")
        val WIDGET_STORAGE = booleanPreferencesKey("widget_storage")
        val WIDGET_NETWORK = booleanPreferencesKey("widget_network")
        val WIDGET_CPU = booleanPreferencesKey("widget_cpu")
        val WIDGET_BATTERY = booleanPreferencesKey("widget_battery")
        val WIDGET_DISPLAY = booleanPreferencesKey("widget_display")

        val FAVOURITE_PACKAGES = stringSetPreferencesKey("favourite_packages")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val APP_ORDER = stringPreferencesKey("app_order")
        val PINNED_CONTENT_PACKAGES = stringPreferencesKey("pinned_content_packages")
    }

    val settingsFlow: Flow<LauncherSettings> = context.auroraDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toLauncherSettings() }

    private fun Preferences.toLauncherSettings(): LauncherSettings {
        val rawOrder = this[Keys.SECTION_ORDER]
            ?.split(",")
            ?.mapNotNull { HomeSection.fromKey(it.trim()) }
            ?.distinct()
            .orEmpty()
        val completeOrder = if (rawOrder.isEmpty()) {
            HomeSection.defaultOrder
        } else {
            rawOrder + HomeSection.defaultOrder.filterNot { it in rawOrder }
        }

        return LauncherSettings(
            defaultDestination = enumValueOrDefault(this[Keys.DEFAULT_DEST], NavDestination.HOME),
            showSideloadedApps = this[Keys.SHOW_SIDELOADED] ?: false,
            clockFormat = enumValueOrDefault(this[Keys.CLOCK_FORMAT], ClockFormat.HOUR_24),
            showSeconds = this[Keys.SHOW_SECONDS] ?: false,
            showDate = this[Keys.SHOW_DATE] ?: true,
            weatherLabel = this[Keys.WEATHER_LABEL].orEmpty(),
            showRemoteHints = this[Keys.SHOW_REMOTE_HINTS] ?: true,

            themeMode = enumValueOrDefault(this[Keys.THEME_MODE], ThemeMode.DARK),
            accentPreset = enumValueOrDefault(this[Keys.ACCENT_PRESET], AccentPreset.AURORA_VIOLET),
            darkWallpaperId = this[Keys.DARK_WALLPAPER_ID] ?: WallpaperCatalog.ID_AURORA_PEAKS,
            lightWallpaperId = this[Keys.LIGHT_WALLPAPER_ID] ?: WallpaperCatalog.ID_DAWN_HORIZON,
            separateLightWallpaper = this[Keys.SEPARATE_LIGHT_WALLPAPER] ?: true,
            customDarkWallpaperUri = this[Keys.CUSTOM_DARK_URI],
            customLightWallpaperUri = this[Keys.CUSTOM_LIGHT_URI],
            backgroundDimming = (this[Keys.BG_DIMMING] ?: 0.34f).coerceIn(0f, 0.85f),
            blurIntensity = (this[Keys.BLUR_INTENSITY] ?: 0.35f).coerceIn(0f, 1f),
            glassTransparency = (this[Keys.GLASS_TRANSPARENCY] ?: 0.62f).coerceIn(0.25f, 0.92f),
            cornerRadiusDp = (this[Keys.CORNER_RADIUS] ?: 18f).coerceIn(6f, 28f),
            animationIntensity = enumValueOrDefault(this[Keys.ANIMATION_INTENSITY], AnimationIntensity.FULL),
            performanceMode = this[Keys.PERFORMANCE_MODE] ?: false,
            minecraftMode = this[Keys.MINECRAFT_MODE] ?: false,

            navPosition = enumValueOrDefault(this[Keys.NAV_POSITION], NavPosition.LEFT),
            appGridColumns = (this[Keys.APP_GRID_COLUMNS] ?: 4).coerceIn(3, 6),
            cardSize = enumValueOrDefault(this[Keys.CARD_SIZE], CardSize.MEDIUM),
            sectionOrder = completeOrder,
            showFavouritesSection = this[Keys.SHOW_FAVOURITES] ?: true,
            showContinueWatchingSection = this[Keys.SHOW_CONTINUE_WATCHING] ?: true,
            showSampleCardsWhenEmpty = this[Keys.SHOW_SAMPLE_CARDS] ?: true,
            showSystemWidgetsPanel = this[Keys.SHOW_SYSTEM_WIDGETS] ?: true,

            widgetRam = this[Keys.WIDGET_RAM] ?: true,
            widgetStorage = this[Keys.WIDGET_STORAGE] ?: true,
            widgetNetwork = this[Keys.WIDGET_NETWORK] ?: true,
            widgetCpu = this[Keys.WIDGET_CPU] ?: true,
            widgetBattery = this[Keys.WIDGET_BATTERY] ?: true,
            widgetDisplay = this[Keys.WIDGET_DISPLAY] ?: true,

            favouritePackages = this[Keys.FAVOURITE_PACKAGES] ?: emptySet(),
            hiddenPackages = this[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            appOrder = this[Keys.APP_ORDER]?.split("|")?.filter { it.isNotBlank() } ?: emptyList(),
            pinnedContentPackages = this[Keys.PINNED_CONTENT_PACKAGES]
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?: emptyList()
        )
    }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.auroraDataStore.edit { prefs ->
            val updated = transform(prefs.toLauncherSettings())
            prefs[Keys.DEFAULT_DEST] = updated.defaultDestination.name
            prefs[Keys.SHOW_SIDELOADED] = updated.showSideloadedApps
            prefs[Keys.CLOCK_FORMAT] = updated.clockFormat.name
            prefs[Keys.SHOW_SECONDS] = updated.showSeconds
            prefs[Keys.SHOW_DATE] = updated.showDate
            prefs[Keys.WEATHER_LABEL] = updated.weatherLabel
            prefs[Keys.SHOW_REMOTE_HINTS] = updated.showRemoteHints

            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.ACCENT_PRESET] = updated.accentPreset.name
            prefs[Keys.DARK_WALLPAPER_ID] = updated.darkWallpaperId
            prefs[Keys.LIGHT_WALLPAPER_ID] = updated.lightWallpaperId
            prefs[Keys.SEPARATE_LIGHT_WALLPAPER] = updated.separateLightWallpaper
            if (updated.customDarkWallpaperUri != null) {
                prefs[Keys.CUSTOM_DARK_URI] = updated.customDarkWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_DARK_URI)
            }
            if (updated.customLightWallpaperUri != null) {
                prefs[Keys.CUSTOM_LIGHT_URI] = updated.customLightWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_LIGHT_URI)
            }
            prefs[Keys.BG_DIMMING] = updated.backgroundDimming
            prefs[Keys.BLUR_INTENSITY] = updated.blurIntensity
            prefs[Keys.GLASS_TRANSPARENCY] = updated.glassTransparency
            prefs[Keys.CORNER_RADIUS] = updated.cornerRadiusDp
            prefs[Keys.ANIMATION_INTENSITY] = updated.animationIntensity.name
            prefs[Keys.PERFORMANCE_MODE] = updated.performanceMode
            prefs[Keys.MINECRAFT_MODE] = updated.minecraftMode

            prefs[Keys.NAV_POSITION] = updated.navPosition.name
            prefs[Keys.APP_GRID_COLUMNS] = updated.appGridColumns
            prefs[Keys.CARD_SIZE] = updated.cardSize.name
            prefs[Keys.SECTION_ORDER] = updated.sectionOrder.joinToString(",") { it.key }
            prefs[Keys.SHOW_FAVOURITES] = updated.showFavouritesSection
            prefs[Keys.SHOW_CONTINUE_WATCHING] = updated.showContinueWatchingSection
            prefs[Keys.SHOW_SAMPLE_CARDS] = updated.showSampleCardsWhenEmpty
            prefs[Keys.SHOW_SYSTEM_WIDGETS] = updated.showSystemWidgetsPanel

            prefs[Keys.WIDGET_RAM] = updated.widgetRam
            prefs[Keys.WIDGET_STORAGE] = updated.widgetStorage
            prefs[Keys.WIDGET_NETWORK] = updated.widgetNetwork
            prefs[Keys.WIDGET_CPU] = updated.widgetCpu
            prefs[Keys.WIDGET_BATTERY] = updated.widgetBattery
            prefs[Keys.WIDGET_DISPLAY] = updated.widgetDisplay

            prefs[Keys.FAVOURITE_PACKAGES] = updated.favouritePackages
            prefs[Keys.HIDDEN_PACKAGES] = updated.hiddenPackages
            prefs[Keys.APP_ORDER] = updated.appOrder.joinToString("|")
            prefs[Keys.PINNED_CONTENT_PACKAGES] = updated.pinnedContentPackages.joinToString("|")
        }
    }

    suspend fun resetAll() {
        context.auroraDataStore.edit { it.clear() }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }
}
