package com.auroratv.launcher.launcher

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.applications.AppRepository
import com.auroratv.launcher.components.AppTileCard
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.components.ContinueWatchingCard
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.ContinueWatchingItem
import com.auroratv.launcher.theme.LocalAuroraTokens

private val MEDIA_KEYWORDS = listOf(
    "youtube", "netflix", "prime", "disney", "hotstar", "jio", "sony", "zee",
    "vlc", "kodi", "plex", "jellyfin", "nova", "mx", "video", "media", "tv", "spotify", "music"
)

@Composable
fun MediaScreen(
    state: LauncherUiState,
    appRepository: AppRepository,
    onOpenItem: (ContinueWatchingItem) -> Unit,
    onUnpin: (String) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onAppMenu: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val mediaApps = remember(state.visibleApps) {
        state.visibleApps.filter { app ->
            val hay = "${app.label} ${app.packageName}".lowercase()
            MEDIA_KEYWORDS.any { hay.contains(it) }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item(key = "media_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Movies & Media",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.textPrimary
                )
                Text(
                    text = state.watchNextStatus.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                )
            }
        }

        item(key = "media_continue") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Watch Next & Pinned")
                if (state.continueWatching.isEmpty()) {
                    AuroraGlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "No Watch Next entries available. Aurora TV never fabricates viewing history — pin your streaming apps from the App Drawer using the Menu key.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(state.continueWatching, key = { "media_${it.id}" }) { item ->
                            ContinueWatchingCard(
                                item = item,
                                width = (state.settings.cardSize.widthDp * 1.28f).dp,
                                height = (state.settings.cardSize.heightDp * 1.2f).dp,
                                onClick = { onOpenItem(item) },
                                onUnpin = if (!item.packageName.isNullOrBlank() && item.id.startsWith("pin_")) {
                                    { onUnpin(item.packageName) }
                                } else null
                            )
                        }
                    }
                }
            }
        }

        item(key = "media_apps") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Streaming & Player Apps",
                    subtitle = "${mediaApps.size} detected"
                )
                if (mediaApps.isEmpty()) {
                    AuroraGlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Install streaming or media player apps (e.g. YouTube, Jellyfin, VLC, Kodi) to see them grouped here automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(mediaApps, key = { "media_app_${it.uniqueKey}" }) { app ->
                            AppTileCard(
                                app = app,
                                appRepository = appRepository,
                                width = state.settings.cardSize.widthDp.dp,
                                height = state.settings.cardSize.heightDp.dp,
                                onClick = { onLaunchApp(app) },
                                onMenuAction = { onAppMenu(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}
