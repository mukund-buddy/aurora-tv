package com.auroratv.launcher.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.auroratv.launcher.applications.AppRepository
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.data.SettingsRepository
import com.auroratv.launcher.model.AccentPreset
import com.auroratv.launcher.model.AchievementToast
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.AppsFilter
import com.auroratv.launcher.model.BatteryInfo
import com.auroratv.launcher.model.CardSize
import com.auroratv.launcher.model.ClockFormat
import com.auroratv.launcher.model.ContinueWatchingItem
import com.auroratv.launcher.model.CpuInfo
import com.auroratv.launcher.model.DisplayInfo
import com.auroratv.launcher.model.HomeSection
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.model.NavPosition
import com.auroratv.launcher.model.NetworkInfo
import com.auroratv.launcher.model.RamInfo
import com.auroratv.launcher.model.SettingsSection
import com.auroratv.launcher.model.StorageInfo
import com.auroratv.launcher.model.SystemSnapshot
import com.auroratv.launcher.model.ThemeMode
import com.auroratv.launcher.model.WallpaperSpec
import com.auroratv.launcher.model.WatchNextProviderStatus
import com.auroratv.launcher.system.ContinueWatchingRepository
import com.auroratv.launcher.system.SystemInfoRepository
import com.auroratv.launcher.wallpaper.WallpaperCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val currentDestination: NavDestination = NavDestination.HOME,
    val isSettingsOpen: Boolean = false,
    val activeSettingsSection: SettingsSection = SettingsSection.APPEARANCE,
    val activeAppsFilter: AppsFilter = AppsFilter.ALL,
    val allApps: List<AppEntry> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val watchNextStatus: WatchNextProviderStatus = WatchNextProviderStatus.EMPTY,
    val systemSnapshot: SystemSnapshot = defaultSystemSnapshot(),
    val clockText: String = "",
    val dateText: String = "",
    val wallpaperParallaxX: Float = 0f,
    val previewWallpaper: WallpaperSpec? = null,
    val contextMenuApp: AppEntry? = null,
    val statusMessage: String? = null,
    val achievementToast: AchievementToast? = null,
    val isLoadingApps: Boolean = true
) {
    val visibleApps: List<AppEntry>
        get() = allApps.filter { app ->
            !app.isHidden && (settings.showSideloadedApps || app.isLeanback)
        }

    val favouriteApps: List<AppEntry>
        get() = visibleApps.filter { it.isFavourite }
}

private fun defaultSystemSnapshot(): SystemSnapshot = SystemSnapshot(
    deviceModel = "Android TV",
    manufacturer = "Kodak",
    androidVersion = "—",
    apiLevel = 0,
    ram = RamInfo(totalBytes = 0L, availableBytes = 0L, isLowMemory = false),
    storage = StorageInfo(totalBytes = 0L, availableBytes = 0L),
    network = NetworkInfo(isConnected = false, transportLabel = "Checking", wifiSsid = null, signalLevel = null),
    battery = BatteryInfo(isSupported = false),
    cpu = CpuInfo(abi = "—", coreCount = 0, hardware = "—"),
    display = DisplayInfo(widthPx = 1920, heightPx = 1080, densityDpi = 320, refreshRateHz = 60f, supportsHdr = false),
    isLiveTvSupported = false,
    launcherVersion = "1.0.0"
)

class AuroraViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    val appRepository = AppRepository(application)
    private val systemRepository = SystemInfoRepository(application)
    private val continueWatchingRepository = ContinueWatchingRepository(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var appliedDefaultDest = false
    private var toastCounter = 0L

    init {
        observeSettings()
        observePackages()
        startClockTicker()
        startLowOverheadSystemMonitor()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .distinctUntilChanged()
                .collect { settings ->
                    _uiState.update { state ->
                        val nextDest = if (!appliedDefaultDest) {
                            appliedDefaultDest = true
                            if (settings.defaultDestination == NavDestination.SETTINGS) {
                                NavDestination.HOME
                            } else {
                                settings.defaultDestination
                            }
                        } else {
                            state.currentDestination
                        }
                        state.copy(
                            settings = settings,
                            currentDestination = nextDest
                        )
                    }
                    updateClockNow()
                    refreshAppsAndContent(settings)
                }
        }
    }

    private fun observePackages() {
        viewModelScope.launch {
            appRepository.observePackageChanges().collect {
                refreshAppsAndContent(_uiState.value.settings)
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                updateClockNow()
                val showSeconds = _uiState.value.settings.showSeconds
                val now = System.currentTimeMillis()
                val delayMs = if (showSeconds) {
                    1000L - (now % 1000L)
                } else {
                    60_000L - (now % 60_000L)
                }
                delay(delayMs.coerceIn(500L, 60_000L))
            }
        }
    }

    /**
     * Gentle refresh interval (every 30s) so the launcher never spins CPU or wakes aggressively.
     */
    private fun startLowOverheadSystemMonitor() {
        viewModelScope.launch {
            while (true) {
                val snap = systemRepository.snapshot()
                _uiState.update { it.copy(systemSnapshot = snap) }
                delay(30_000L)
            }
        }
    }

    fun refreshSystemNow() {
        viewModelScope.launch {
            val snap = systemRepository.snapshot()
            _uiState.update { it.copy(systemSnapshot = snap) }
        }
    }

    private fun updateClockNow() {
        val settings = _uiState.value.settings
        val pattern = when {
            settings.clockFormat == ClockFormat.HOUR_24 && settings.showSeconds -> "HH:mm:ss"
            settings.clockFormat == ClockFormat.HOUR_24 -> "HH:mm"
            settings.showSeconds -> "h:mm:ss a"
            else -> "h:mm a"
        }
        val now = Date()
        val timeFmt = SimpleDateFormat(pattern, Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        _uiState.update {
            it.copy(
                clockText = timeFmt.format(now),
                dateText = dateFmt.format(now)
            )
        }
    }

    private suspend fun refreshAppsAndContent(settings: LauncherSettings) {
        val apps = appRepository.loadApps(settings)
        val cw = continueWatchingRepository.load(settings, apps)
        _uiState.update {
            it.copy(
                allApps = apps,
                continueWatching = cw.items,
                watchNextStatus = cw.status,
                isLoadingApps = false
            )
        }
    }

    // --- Navigation & Focus ---

    fun selectDestination(destination: NavDestination) {
        if (destination == NavDestination.SETTINGS) {
            _uiState.update {
                it.copy(
                    isSettingsOpen = !it.isSettingsOpen,
                    previewWallpaper = null
                )
            }
            refreshSystemNow()
            return
        }
        _uiState.update {
            it.copy(
                currentDestination = destination,
                isSettingsOpen = false,
                previewWallpaper = null,
                wallpaperParallaxX = when (destination) {
                    NavDestination.HOME -> -0.35f
                    NavDestination.APPS -> 0.0f
                    NavDestination.MEDIA -> 0.35f
                    NavDestination.LIVE_TV -> 0.6f
                    NavDestination.SETTINGS -> 0f
                }
            )
        }
    }

    fun openSettings(section: SettingsSection = _uiState.value.activeSettingsSection) {
        _uiState.update {
            it.copy(isSettingsOpen = true, activeSettingsSection = section)
        }
        refreshSystemNow()
    }

    fun closeSettings() {
        _uiState.update {
            it.copy(isSettingsOpen = false, previewWallpaper = null)
        }
    }

    fun selectSettingsSection(section: SettingsSection) {
        _uiState.update { it.copy(activeSettingsSection = section, previewWallpaper = null) }
    }

    fun setAppsFilter(filter: AppsFilter) {
        _uiState.update { it.copy(activeAppsFilter = filter) }
    }

    fun nudgeParallax(x: Float) {
        _uiState.update { it.copy(wallpaperParallaxX = x.coerceIn(-1f, 1f)) }
    }

    fun handleBackPressed(): Boolean {
        val state = _uiState.value
        return when {
            state.contextMenuApp != null -> {
                dismissContextMenu()
                true
            }
            state.isSettingsOpen -> {
                closeSettings()
                true
            }
            state.currentDestination != NavDestination.HOME -> {
                selectDestination(NavDestination.HOME)
                true
            }
            // Home launcher root: consume Back so we never accidentally kill the TV home screen
            else -> true
        }
    }

    // --- App & Media Actions ---

    fun launchApp(app: AppEntry) {
        appRepository.launchApp(app)
            .onSuccess {
                if (_uiState.value.settings.minecraftMode) {
                    showAchievement("World Opened", "Launched ${app.label}")
                }
            }
            .onFailure { err ->
                showMessage("Could not launch ${app.label}: ${err.message ?: "Unavailable"}")
            }
    }

    fun openContinueWatchingItem(item: ContinueWatchingItem) {
        continueWatchingRepository.openItem(item)
            .onFailure { err ->
                showMessage(err.message ?: "Unable to open item")
            }
    }

    fun openLiveTv() {
        systemRepository.openLiveTv()
            .onFailure {
                showMessage("No Live TV tuner app responded on this device")
            }
    }

    fun openSystemSettings() = systemRepository.openSystemSettings().onFailure {
        showMessage("Android Settings unavailable")
    }

    fun openHomeChooserSettings() = systemRepository.openHomeChooserSettings().onFailure {
        showMessage("Default launcher settings unavailable — use ADB or System Settings → Apps")
    }

    fun openWifiSettings() = systemRepository.openWifiSettings().onFailure {
        showMessage("Wi-Fi Settings unavailable")
    }

    fun openDisplaySettings() = systemRepository.openDisplaySettings().onFailure {
        showMessage("Display Settings unavailable")
    }

    fun openAppInfo(packageName: String) = systemRepository.openAppInfo(packageName).onFailure {
        showMessage("App Info unavailable")
    }

    fun showContextMenu(app: AppEntry) {
        _uiState.update { it.copy(contextMenuApp = app) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenuApp = null) }
    }

    fun toggleFavourite(packageName: String) {
        val willAdd = packageName !in _uiState.value.settings.favouritePackages
        updateSettings { s ->
            val next = s.favouritePackages.toMutableSet()
            if (packageName in next) next.remove(packageName) else next.add(packageName)
            s.copy(favouritePackages = next)
        }
        if (willAdd && _uiState.value.settings.minecraftMode) {
            showAchievement("Starred Tool", "Added to Favourites")
        }
    }

    fun toggleHidden(packageName: String) = updateSettings { s ->
        val next = s.hiddenPackages.toMutableSet()
        if (packageName in next) next.remove(packageName) else next.add(packageName)
        s.copy(hiddenPackages = next)
    }

    fun togglePinToContinueWatching(packageName: String) {
        val willRemove = packageName in _uiState.value.settings.pinnedContentPackages
        updateSettings { s ->
            val next = s.pinnedContentPackages.toMutableList()
            if (packageName in next) next.remove(packageName) else next.add(0, packageName)
            s.copy(pinnedContentPackages = next)
        }
        showMessage(if (willRemove) "Removed from pinned cards" else "Pinned to Continue Watching")
    }

    fun moveAppOrder(packageName: String, delta: Int) {
        val currentOrder = _uiState.value.allApps
            .map { it.packageName }
            .toMutableList()
        val idx = currentOrder.indexOf(packageName)
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, currentOrder.lastIndex)
        if (target == idx) return
        val moved = currentOrder.removeAt(idx)
        currentOrder.add(target, moved)
        updateSettings { it.copy(appOrder = currentOrder) }
    }

    // --- Settings Updates ---

    fun setDefaultDestination(dest: NavDestination) = updateSettings { it.copy(defaultDestination = dest) }
    fun setShowSideloaded(value: Boolean) = updateSettings { it.copy(showSideloadedApps = value) }
    fun setClockFormat(format: ClockFormat) = updateSettings { it.copy(clockFormat = format) }
    fun setShowSeconds(value: Boolean) = updateSettings { it.copy(showSeconds = value) }
    fun setShowDate(value: Boolean) = updateSettings { it.copy(showDate = value) }
    fun setWeatherLabel(value: String) = updateSettings { it.copy(weatherLabel = value.take(28)) }
    fun setShowRemoteHints(value: Boolean) = updateSettings { it.copy(showRemoteHints = value) }

    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun setAccentPreset(preset: AccentPreset) = updateSettings { it.copy(accentPreset = preset) }
    fun setSeparateLightWallpaper(value: Boolean) = updateSettings { it.copy(separateLightWallpaper = value) }
    fun setBackgroundDimming(value: Float) = updateSettings { it.copy(backgroundDimming = value.coerceIn(0f, 0.85f)) }
    fun setBlurIntensity(value: Float) = updateSettings { it.copy(blurIntensity = value.coerceIn(0f, 1f)) }
    fun setGlassTransparency(value: Float) = updateSettings { it.copy(glassTransparency = value.coerceIn(0.25f, 0.92f)) }
    fun setCornerRadiusDp(value: Float) = updateSettings { it.copy(cornerRadiusDp = value.coerceIn(6f, 28f)) }
    fun setAnimationIntensity(intensity: AnimationIntensity) = updateSettings { it.copy(animationIntensity = intensity) }
    fun setPerformanceMode(enabled: Boolean) {
        updateSettings { it.copy(performanceMode = enabled) }
        if (enabled) showMessage("Performance Mode enabled — blur & ambient effects reduced")
    }

    fun setMinecraftMode(enabled: Boolean) {
        updateSettings { it.copy(minecraftMode = enabled) }
        if (enabled) {
            showAchievement("Advancement Made!", "Voxel HUD theme unlocked")
        }
    }

    fun previewWallpaper(spec: WallpaperSpec?) {
        _uiState.update { it.copy(previewWallpaper = spec) }
    }

    fun applyWallpaper(spec: WallpaperSpec, forLightSlot: Boolean) {
        updateSettings { s ->
            if (forLightSlot) {
                s.copy(lightWallpaperId = spec.id)
            } else {
                s.copy(darkWallpaperId = spec.id)
            }
        }
        _uiState.update { it.copy(previewWallpaper = null) }
        if (_uiState.value.settings.minecraftMode) {
            showAchievement("Biome Changed", spec.title)
        } else {
            showMessage("Applied wallpaper: ${spec.title}")
        }
    }

    fun saveCustomWallpaperUri(uriString: String, forLightSlot: Boolean) {
        updateSettings { s ->
            if (forLightSlot) {
                s.copy(
                    customLightWallpaperUri = uriString,
                    lightWallpaperId = WallpaperCatalog.ID_CUSTOM_LIGHT
                )
            } else {
                s.copy(
                    customDarkWallpaperUri = uriString,
                    darkWallpaperId = WallpaperCatalog.ID_CUSTOM_DARK
                )
            }
        }
        showMessage("Custom wallpaper saved")
    }

    fun setNavPosition(pos: NavPosition) = updateSettings { it.copy(navPosition = pos) }
    fun setAppGridColumns(cols: Int) = updateSettings { it.copy(appGridColumns = cols.coerceIn(3, 6)) }
    fun setCardSize(size: CardSize) = updateSettings { it.copy(cardSize = size) }
    fun setShowFavouritesSection(value: Boolean) = updateSettings { it.copy(showFavouritesSection = value) }
    fun setShowContinueWatching(value: Boolean) = updateSettings { it.copy(showContinueWatchingSection = value) }
    fun setShowSampleCards(value: Boolean) = updateSettings { it.copy(showSampleCardsWhenEmpty = value) }
    fun setShowSystemWidgets(value: Boolean) = updateSettings { it.copy(showSystemWidgetsPanel = value) }

    fun setWidgetRam(v: Boolean) = updateSettings { it.copy(widgetRam = v) }
    fun setWidgetStorage(v: Boolean) = updateSettings { it.copy(widgetStorage = v) }
    fun setWidgetNetwork(v: Boolean) = updateSettings { it.copy(widgetNetwork = v) }
    fun setWidgetCpu(v: Boolean) = updateSettings { it.copy(widgetCpu = v) }
    fun setWidgetBattery(v: Boolean) = updateSettings { it.copy(widgetBattery = v) }
    fun setWidgetDisplay(v: Boolean) = updateSettings { it.copy(widgetDisplay = v) }

    fun moveHomeSection(section: HomeSection, delta: Int) = updateSettings { s ->
        val list = s.sectionOrder.toMutableList()
        val idx = list.indexOf(section)
        if (idx == -1) return@updateSettings s
        val target = (idx + delta).coerceIn(0, list.lastIndex)
        if (target == idx) return@updateSettings s
        list.removeAt(idx)
        list.add(target, section)
        s.copy(sectionOrder = list)
    }

    fun resetAllPreferences() {
        viewModelScope.launch {
            settingsRepository.resetAll()
            _uiState.update { it.copy(previewWallpaper = null) }
            showMessage("Launcher preferences reset to Aurora defaults")
        }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
        viewModelScope.launch {
            delay(3200L)
            _uiState.update { state ->
                if (state.statusMessage == msg) state.copy(statusMessage = null) else state
            }
        }
    }

    private fun showAchievement(title: String, subtitle: String) {
        val toast = AchievementToast(id = ++toastCounter, title = title, subtitle = subtitle)
        _uiState.update { it.copy(achievementToast = toast) }
        viewModelScope.launch {
            delay(3400L)
            _uiState.update { state ->
                if (state.achievementToast?.id == toast.id) state.copy(achievementToast = null) else state
            }
        }
    }

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }
}
