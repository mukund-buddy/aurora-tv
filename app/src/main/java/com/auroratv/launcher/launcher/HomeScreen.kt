package com.auroratv.launcher.launcher

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.auroratv.launcher.applications.AppRepository
import com.auroratv.launcher.components.AppTileCard
import com.auroratv.launcher.components.AuroraChipButton
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.components.ContinueWatchingCard
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.ContinueWatchingItem
import com.auroratv.launcher.model.HomeSection
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.theme.LocalAuroraTokens
import com.auroratv.launcher.widgets.SystemInfoPanel

@Composable
fun HomeScreen(
    state: LauncherUiState,
    appRepository: AppRepository,
    onLaunchApp: (AppEntry) -> Unit,
    onAppMenu: (AppEntry) -> Unit,
    onOpenContinueWatching: (ContinueWatchingItem) -> Unit,
    onUnpinContinueWatching: (String) -> Unit,
    onOpenApps: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit,
    onParallaxNudge: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val settings = state.settings
    val isCompactTv = state.systemSnapshot.display.heightPx in 1..800
    val cardW = if (isCompactTv) (settings.cardSize.widthDp * 0.88f).dp else settings.cardSize.widthDp.dp
    val cardH = if (isCompactTv) (settings.cardSize.heightDp * 0.86f).dp else settings.cardSize.heightDp.dp
    val mediaW = if (isCompactTv) (settings.cardSize.widthDp * 1.10f).dp else (settings.cardSize.widthDp * 1.24f).dp
    val mediaH = if (isCompactTv) (settings.cardSize.heightDp * 0.96f).dp else (settings.cardSize.heightDp * 1.15f).dp
    val firstHomeCardFocus = remember { FocusRequester() }
    val showFavourites = settings.showFavouritesSection && state.favouriteApps.isNotEmpty()
    // Avoid duplicating favourite apps right below themselves in the Applications row
    val homeRowApps = remember(state.visibleApps, showFavourites) {
        if (showFavourites) state.visibleApps.filterNot { it.isFavourite } else state.visibleApps
    }

    LaunchedEffect(state.isLoadingApps) {
        if (!state.isLoadingApps && !state.isSettingsOpen) {
            delay(80L)
            runCatching { firstHomeCardFocus.requestFocus() }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompactTv) 16.dp else 22.dp)
    ) {
        item(key = "top_status_bar") {
            TopStatusBar(
                clockText = state.clockText,
                dateText = state.dateText,
                settings = settings,
                snapshot = state.systemSnapshot,
                onOpenApps = onOpenApps,
                onOpenWifi = onOpenWifi,
                onOpenSettings = onOpenSettings
            )
        }

        // Render sections in the user's configured order
        settings.sectionOrder.forEach { section ->
            when (section) {
                HomeSection.FAVOURITES -> {
                    if (showFavourites) {
                        item(key = "section_favourites") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(
                                    title = "Favourites",
                                    subtitle = "${state.favouriteApps.size} starred",
                                    actionLabel = if (settings.showRemoteHints) "Menu for options" else null
                                )
                                LazyRow(
                                    modifier = Modifier.focusGroup(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    itemsIndexed(
                                        items = state.favouriteApps,
                                        key = { _, app -> "fav_${app.uniqueKey}" }
                                    ) { index, app ->
                                        AppTileCard(
                                            app = app,
                                            appRepository = appRepository,
                                            width = cardW,
                                            height = cardH,
                                            focusRequester = if (index == 0) firstHomeCardFocus else null,
                                            onClick = { onLaunchApp(app) },
                                            onMenuAction = { onAppMenu(app) },
                                            onFocusStateChange = { focused ->
                                                if (focused) {
                                                    val ratio = (index.toFloat() / state.favouriteApps.size.coerceAtLeast(1))
                                                    onParallaxNudge((ratio - 0.5f) * 0.9f)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeSection.CONTINUE_WATCHING -> {
                    if (settings.showContinueWatchingSection) {
                        item(key = "section_continue_watching") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(
                                    title = "Continue Watching",
                                    subtitle = state.watchNextStatus.summary
                                )
                                if (state.continueWatching.isEmpty()) {
                                    AuroraGlassPanel(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                                    ) {
                                        Text(
                                            text = "No Watch Next or pinned items yet. Open the App Drawer and press Menu on any app to pin it here.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = tokens.textSecondary
                                        )
                                    }
                                } else {
                                    LazyRow(
                                        modifier = Modifier.focusGroup(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                    ) {
                                        itemsIndexed(
                                            items = state.continueWatching,
                                            key = { _, item -> item.id }
                                        ) { index, item ->
                                            ContinueWatchingCard(
                                                item = item,
                                                width = mediaW,
                                                height = mediaH,
                                                onClick = { onOpenContinueWatching(item) },
                                                onUnpin = if (!item.packageName.isNullOrBlank() && item.id.startsWith("pin_")) {
                                                    { onUnpinContinueWatching(item.packageName) }
                                                } else {
                                                    null
                                                },
                                                onFocusStateChange = { focused ->
                                                    if (focused) {
                                                        val ratio = index.toFloat() / state.continueWatching.size.coerceAtLeast(1)
                                                        onParallaxNudge((ratio - 0.5f) * 0.8f)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HomeSection.APPS -> {
                    item(key = "section_apps") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionHeader(
                                    title = if (showFavourites) "More Apps" else "Applications",
                                    subtitle = if (state.isLoadingApps) {
                                        "Discovering installed TV apps…"
                                    } else {
                                        "${homeRowApps.size} apps"
                                    }
                                )
                                AuroraChipButton(
                                    onClick = onOpenApps,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "View All",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tokens.textPrimary
                                    )
                                }
                            }

                            if (state.visibleApps.isEmpty() && !state.isLoadingApps) {
                                AuroraGlassPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(18.dp)
                                ) {
                                    Text(
                                        text = "No Leanback TV apps were returned. Enable \"Show sideloaded apps\" in Settings → General to inspect mobile apps as well.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.textSecondary
                                    )
                                }
                            } else {
                                LazyRow(
                                    modifier = Modifier.focusGroup(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    itemsIndexed(
                                        items = homeRowApps.take(14),
                                        key = { _, app -> "home_${app.uniqueKey}" }
                                    ) { index, app ->
                                        AppTileCard(
                                            app = app,
                                            appRepository = appRepository,
                                            width = cardW,
                                            height = cardH,
                                            focusRequester = if (!showFavourites && index == 0) firstHomeCardFocus else null,
                                            onClick = { onLaunchApp(app) },
                                            onMenuAction = { onAppMenu(app) },
                                            onFocusStateChange = { focused ->
                                                if (focused) {
                                                    val ratio = index.toFloat() / homeRowApps.take(14).size.coerceAtLeast(1)
                                                    onParallaxNudge((ratio - 0.5f) * 1.0f)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeSection.SYSTEM_WIDGETS -> {
                    if (settings.showSystemWidgetsPanel) {
                        item(key = "section_system_widgets") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(
                                    title = "System Overview",
                                    subtitle = "${state.systemSnapshot.manufacturer} ${state.systemSnapshot.deviceModel} · Android ${state.systemSnapshot.androidVersion}"
                                )
                                SystemInfoPanel(
                                    snapshot = state.systemSnapshot,
                                    settings = settings,
                                    currentDestination = NavDestination.HOME
                                )
                            }
                        }
                    }
                }
            }
        }

        if (settings.showRemoteHints) {
            item(key = "remote_hints") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "D-Pad Navigate  ·  OK Launch  ·  Menu App Options  ·  Back Home / Close Panel",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = tokens.textPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        if (!actionLabel.isNullOrBlank()) {
            Text(
                text = "· $actionLabel",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.secondary.copy(alpha = 0.88f),
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}
