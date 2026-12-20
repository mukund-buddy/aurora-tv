package com.auroratv.launcher.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.applications.AppContextDialog
import com.auroratv.launcher.applications.AppsScreen
import com.auroratv.launcher.components.MinecraftAchievementBanner
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.model.NavPosition
import com.auroratv.launcher.navigation.AuroraLeftNavRail
import com.auroratv.launcher.navigation.AuroraTopNavBar
import com.auroratv.launcher.settings.SettingsPanelOverlay
import com.auroratv.launcher.theme.AuroraTheme
import com.auroratv.launcher.theme.LocalAuroraTokens
import com.auroratv.launcher.wallpaper.AuroraWallpaperBackground
import com.auroratv.launcher.wallpaper.WallpaperCatalog

@Composable
fun AuroraApp(
    viewModel: AuroraViewModel,
    onPickCustomWallpaper: (forLightSlot: Boolean) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    AuroraTheme(settings = state.settings) {
        val tokens = LocalAuroraTokens.current
        val activeWallpaper = state.previewWallpaper
            ?: WallpaperCatalog.resolveActive(state.settings, isDark = tokens.isDark)
        val modalOpen = state.isSettingsOpen || state.contextMenuApp != null
        var isRailFocused by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen atmospheric wallpaper engine
            AuroraWallpaperBackground(
                wallpaper = activeWallpaper,
                parallaxX = state.wallpaperParallaxX
            )

            // Main layout frame (supports Left Rail or Top Bar)
            // Block focus from ever leaking behind Settings or AppContextDialog overlays.
            val backgroundFocusGuard = Modifier.focusProperties {
                onEnter = {
                    if (modalOpen) cancelFocusChange()
                }
            }

            val isTopNav = state.settings.navPosition == NavPosition.TOP
            if (isTopNav) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(backgroundFocusGuard)
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    AuroraTopNavBar(
                        selectedDestination = state.currentDestination,
                        isLiveTvSupported = state.systemSnapshot.isLiveTvSupported,
                        isSettingsOpen = state.isSettingsOpen,
                        onSelect = { viewModel.selectDestination(it) }
                    )
                    MainScreenHost(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1f)
                            .focusGroup()
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(backgroundFocusGuard)
                        .padding(horizontal = 26.dp, vertical = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // Only allow entering the Left Nav Rail via an intentional LEFT D-pad press.
                    // Prevents vertical DOWN/UP inside Home/Apps from jumping diagonally to Live TV.
                    AuroraLeftNavRail(
                        selectedDestination = state.currentDestination,
                        isLiveTvSupported = state.systemSnapshot.isLiveTvSupported,
                        isSettingsOpen = state.isSettingsOpen,
                        onSelect = { viewModel.selectDestination(it) },
                        modifier = Modifier
                            .onFocusChanged { isRailFocused = it.hasFocus }
                            .focusGroup()
                            .focusProperties {
                                onEnter = {
                                    if (modalOpen) {
                                        cancelFocusChange()
                                    } else if (!isRailFocused &&
                                        (requestedFocusDirection == FocusDirection.Up ||
                                            requestedFocusDirection == FocusDirection.Down)
                                    ) {
                                        cancelFocusChange()
                                    }
                                }
                            }
                    )
                    MainScreenHost(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1f)
                            .focusGroup()
                    )
                }
            }

            // Right-side sliding settings panel with live preview behind it
            SettingsPanelOverlay(
                state = state,
                viewModel = viewModel,
                onPickCustomWallpaper = onPickCustomWallpaper
            )

            // D-Pad Context Menu for any app card (Menu button)
            val ctxApp = state.contextMenuApp
            if (ctxApp != null) {
                AppContextDialog(
                    app = ctxApp,
                    isPinned = ctxApp.packageName in state.settings.pinnedContentPackages,
                    onLaunch = { viewModel.launchApp(ctxApp) },
                    onToggleFavourite = { viewModel.toggleFavourite(ctxApp.packageName) },
                    onMoveEarlier = { viewModel.moveAppOrder(ctxApp.packageName, -1) },
                    onMoveLater = { viewModel.moveAppOrder(ctxApp.packageName, +1) },
                    onTogglePin = { viewModel.togglePinToContinueWatching(ctxApp.packageName) },
                    onToggleHidden = { viewModel.toggleHidden(ctxApp.packageName) },
                    onOpenAppInfo = { viewModel.openAppInfo(ctxApp.packageName) },
                    onDismiss = { viewModel.dismissContextMenu() }
                )
            }

            // Optional Minecraft Achievement Banner
            MinecraftAchievementBanner(
                toast = state.achievementToast,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
            )

            // Transient status message pill
            AnimatedVisibility(
                visible = state.statusMessage != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp)
            ) {
                state.statusMessage?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFF0B1220).copy(alpha = 0.90f))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainScreenHost(
    state: LauncherUiState,
    viewModel: AuroraViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val duration = when (tokens.effectiveAnimations) {
        AnimationIntensity.FULL -> 240
        AnimationIntensity.SUBTLE -> 140
        AnimationIntensity.OFF -> 0
    }

    AnimatedContent(
        targetState = state.currentDestination,
        transitionSpec = {
            fadeIn(tween(duration)) togetherWith fadeOut(tween((duration * 0.7f).toInt()))
        },
        modifier = modifier.fillMaxSize(),
        label = "screenSwitch"
    ) { destination ->
        when (destination) {
            NavDestination.HOME -> HomeScreen(
                state = state,
                appRepository = viewModel.appRepository,
                onLaunchApp = { viewModel.launchApp(it) },
                onAppMenu = { viewModel.showContextMenu(it) },
                onOpenContinueWatching = { viewModel.openContinueWatchingItem(it) },
                onUnpinContinueWatching = { viewModel.togglePinToContinueWatching(it) },
                onOpenApps = { viewModel.selectDestination(NavDestination.APPS) },
                onOpenWifi = { viewModel.openSettings(com.auroratv.launcher.model.SettingsSection.WIFI) },
                onOpenSettings = { viewModel.openSettings() },
                onParallaxNudge = { viewModel.nudgeParallax(it) }
            )

            NavDestination.APPS -> AppsScreen(
                state = state,
                appRepository = viewModel.appRepository,
                onSelectFilter = { viewModel.setAppsFilter(it) },
                onLaunchApp = { viewModel.launchApp(it) },
                onAppMenu = { viewModel.showContextMenu(it) }
            )

            NavDestination.MEDIA -> MediaScreen(
                state = state,
                appRepository = viewModel.appRepository,
                onOpenItem = { viewModel.openContinueWatchingItem(it) },
                onUnpin = { viewModel.togglePinToContinueWatching(it) },
                onLaunchApp = { viewModel.launchApp(it) },
                onAppMenu = { viewModel.showContextMenu(it) }
            )

            NavDestination.LIVE_TV -> LiveTvScreen(
                onOpenLiveTv = { viewModel.openLiveTv() }
            )

            NavDestination.SETTINGS -> HomeScreen(
                state = state,
                appRepository = viewModel.appRepository,
                onLaunchApp = { viewModel.launchApp(it) },
                onAppMenu = { viewModel.showContextMenu(it) },
                onOpenContinueWatching = { viewModel.openContinueWatchingItem(it) },
                onUnpinContinueWatching = { viewModel.togglePinToContinueWatching(it) },
                onOpenApps = { viewModel.selectDestination(NavDestination.APPS) },
                onOpenWifi = { viewModel.openSettings(com.auroratv.launcher.model.SettingsSection.WIFI) },
                onOpenSettings = { viewModel.openSettings() },
                onParallaxNudge = { viewModel.nudgeParallax(it) }
            )
        }
    }
}
