package com.auroratv.launcher.applications

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.components.AppTileCard
import com.auroratv.launcher.components.AuroraChipButton
import com.auroratv.launcher.components.AuroraFocusCard
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.launcher.LauncherUiState
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.AppsFilter
import com.auroratv.launcher.theme.LocalAuroraTokens

@Composable
fun AppsScreen(
    state: LauncherUiState,
    appRepository: AppRepository,
    onSelectFilter: (AppsFilter) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onAppMenu: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val filteredApps = remember(state.allApps, state.activeAppsFilter) {
        when (state.activeAppsFilter) {
            AppsFilter.ALL -> state.allApps.filter { !it.isHidden }
            AppsFilter.FAVOURITES -> state.allApps.filter { it.isFavourite && !it.isHidden }
            AppsFilter.TV_NATIVE -> state.allApps.filter { it.isLeanback && !it.isHidden }
            AppsFilter.SIDELOADED -> state.allApps.filter { !it.isLeanback && !it.isHidden }
            AppsFilter.HIDDEN -> state.allApps.filter { it.isHidden }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "App Drawer",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.textPrimary
                )
                Text(
                    text = "${filteredApps.size} apps · Press Menu on any card to favourite, reorder, pin, or hide",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                )
            }
        }

        // Filter pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppsFilter.entries.forEach { filter ->
                val active = state.activeAppsFilter == filter
                AuroraChipButton(
                    onClick = { onSelectFilter(filter) },
                    isActive = active,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) tokens.textPrimary else tokens.textSecondary
                    )
                }
            }
        }

        if (filteredApps.isEmpty()) {
            AuroraGlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Text(
                    text = when (state.activeAppsFilter) {
                        AppsFilter.FAVOURITES -> "No favourite apps yet. Press Menu on any app to star it."
                        AppsFilter.HIDDEN -> "No hidden apps. You can hide unused apps from their Menu options."
                        AppsFilter.SIDELOADED -> "No non-Leanback mobile apps visible on this TV."
                        else -> "No compatible apps found under current package visibility rules."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
            }
        } else {
            val cols = state.settings.appGridColumns.coerceIn(3, 6)
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredApps,
                    key = { "drawer_${it.uniqueKey}" }
                ) { app ->
                    AppTileCard(
                        app = app,
                        appRepository = appRepository,
                        width = state.settings.cardSize.widthDp.dp,
                        height = state.settings.cardSize.heightDp.dp,
                        useAspectRatio = true,
                        onClick = { onLaunchApp(app) },
                        onMenuAction = { onAppMenu(app) }
                    )
                }
            }
        }
    }
}

@Composable
fun AppContextDialog(
    app: AppEntry,
    isPinned: Boolean,
    onLaunch: () -> Unit,
    onToggleFavourite: () -> Unit,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    val openFocusRequester = remember { FocusRequester() }
    LaunchedEffect(app.uniqueKey) {
        delay(60L)
        runCatching { openFocusRequester.requestFocus() }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f)),
        contentAlignment = Alignment.Center
    ) {
        AuroraGlassPanel(
            modifier = Modifier
                .width(420.dp)
                .focusGroup(),
            contentPadding = PaddingValues(24.dp),
            overrideFillAlpha = 0.94f
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.textPrimary
                )
                Text(
                    text = "${app.packageName} · ${if (app.isLeanback) "Android TV App" else "Mobile / Sideloaded"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                ContextActionRow(
                    "Open App",
                    focusRequester = openFocusRequester,
                    onClick = { onLaunch(); onDismiss() }
                )
                ContextActionRow(
                    if (app.isFavourite) "Remove from Favourites" else "Add to Favourites",
                    onClick = { onToggleFavourite(); onDismiss() }
                )
                ContextActionRow(
                    if (isPinned) "Unpin from Continue Watching" else "Pin to Continue Watching",
                    onClick = { onTogglePin(); onDismiss() }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ContextActionRow("Move Left", modifier = Modifier.weight(1f), onClick = onMoveEarlier)
                    ContextActionRow("Move Right", modifier = Modifier.weight(1f), onClick = onMoveLater)
                }
                ContextActionRow(
                    if (app.isHidden) "Show App Again" else "Hide App",
                    onClick = { onToggleHidden(); onDismiss() }
                )
                ContextActionRow("Android App Info", onClick = { onOpenAppInfo(); onDismiss() })
                ContextActionRow("Close", onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    label: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onClick,
        focusRequester = focusRequester,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
        )
    }
}
