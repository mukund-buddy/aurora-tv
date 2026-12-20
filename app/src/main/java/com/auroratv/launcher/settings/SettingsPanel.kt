package com.auroratv.launcher.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.components.AuroraChipButton
import com.auroratv.launcher.components.AuroraFocusCard
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.launcher.AuroraViewModel
import com.auroratv.launcher.launcher.LauncherUiState
import com.auroratv.launcher.model.AccentPreset
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.CardSize
import com.auroratv.launcher.model.ClockFormat
import com.auroratv.launcher.model.HomeSection
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.model.NavPosition
import com.auroratv.launcher.model.SettingsSection
import com.auroratv.launcher.model.ThemeMode
import com.auroratv.launcher.model.WallpaperSpec
import com.auroratv.launcher.system.SystemInfoRepository
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens
import com.auroratv.launcher.wallpaper.WallpaperCatalog
import kotlin.math.roundToInt

/**
 * Right-side sliding Aurora Glass Settings Panel.
 * Uses D-pad-friendly steppers, chips, and live background preview (zero mouse/touch dependency).
 */
@Composable
fun SettingsPanelOverlay(
    state: LauncherUiState,
    viewModel: AuroraViewModel,
    onPickCustomWallpaper: (forLightSlot: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val animMs = if (tokens.performanceMode) 0 else 260
    val closeFocusRequester = remember { FocusRequester() }

    LaunchedEffect(state.isSettingsOpen) {
        if (state.isSettingsOpen) {
            delay(80L)
            runCatching { closeFocusRequester.requestFocus() }
        }
    }

    AnimatedVisibility(
        visible = state.isSettingsOpen,
        enter = fadeIn(tween(animMs)),
        exit = fadeOut(tween(animMs)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
        ) {
            AnimatedVisibility(
                visible = state.isSettingsOpen,
                enter = slideInHorizontally(tween(animMs)) { it } + fadeIn(tween(animMs)),
                exit = slideOutHorizontally(tween(animMs)) { it } + fadeOut(tween(animMs)),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(500.dp)
                    .padding(18.dp)
            ) {
                AuroraGlassPanel(
                    modifier = Modifier
                        .fillMaxSize()
                        .focusGroup(),
                    cornerRadius = 24.dp,
                    overrideFillAlpha = if (tokens.isDark) 0.94f else 0.97f,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(tokens.primary, tokens.secondary))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "A",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Settings",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = tokens.textPrimary
                                    )
                                    Text(
                                        text = "Live preview · Auto-saved locally",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary
                                    )
                                }
                            }
                            AuroraChipButton(
                                onClick = { viewModel.closeSettings() },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.focusRequester(closeFocusRequester)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close Settings",
                                        tint = tokens.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("Close", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Section tabs (horizontal scrollable for clean 720p spacing)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                        ) {
                            items(SettingsSection.entries, key = { it.name }) { section ->
                                val active = state.activeSettingsSection == section
                                AuroraChipButton(
                                    onClick = { viewModel.selectSettingsSection(section) },
                                    isActive = active,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) tokens.textPrimary else tokens.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(11.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                        ) {
                            when (state.activeSettingsSection) {
                                SettingsSection.GENERAL -> generalSection(state, viewModel)
                                SettingsSection.APPEARANCE -> appearanceSection(state, viewModel, onPickCustomWallpaper)
                                SettingsSection.LAYOUT -> layoutSection(state, viewModel)
                                SettingsSection.WIFI -> wifiSection(state, viewModel)
                                SettingsSection.DISPLAY -> displaySection(state, viewModel)
                                SettingsSection.SYSTEM -> systemSection(state, viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.generalSection(
    state: LauncherUiState,
    viewModel: AuroraViewModel
) {
    val s = state.settings
    item {
        OptionGroupTitle("Startup & Navigation")
        OptionCycleRow(
            title = "Default home screen",
            value = s.defaultDestination.label,
            onClick = {
                val options = listOf(NavDestination.HOME, NavDestination.APPS, NavDestination.MEDIA)
                val next = options[(options.indexOf(s.defaultDestination) + 1) % options.size]
                viewModel.setDefaultDestination(next)
            }
        )
    }
    item {
        OptionToggleRow(
            title = "Show sideloaded mobile apps",
            subtitle = "Include standard LAUNCHER apps alongside Leanback TV apps",
            checked = s.showSideloadedApps,
            onToggle = { viewModel.setShowSideloaded(!s.showSideloadedApps) }
        )
    }
    item {
        OptionToggleRow(
            title = "Show remote control hints",
            subtitle = "Display subtle D-Pad legend below home screen",
            checked = s.showRemoteHints,
            onToggle = { viewModel.setShowRemoteHints(!s.showRemoteHints) }
        )
    }
    item {
        OptionGroupTitle("Clock & Weather Label")
        OptionCycleRow(
            title = "Clock format",
            value = s.clockFormat.label,
            onClick = {
                val next = if (s.clockFormat == ClockFormat.HOUR_24) ClockFormat.HOUR_12 else ClockFormat.HOUR_24
                viewModel.setClockFormat(next)
            }
        )
    }
    item {
        OptionToggleRow(
            title = "Show seconds on clock",
            subtitle = "Updates every 1s (off saves idle CPU)",
            checked = s.showSeconds,
            onToggle = { viewModel.setShowSeconds(!s.showSeconds) }
        )
    }
    item {
        OptionToggleRow(
            title = "Show date and weekday",
            checked = s.showDate,
            onToggle = { viewModel.setShowDate(!s.showDate) }
        )
    }
    item {
        WeatherLabelEditor(
            currentLabel = s.weatherLabel,
            onSave = { viewModel.setWeatherLabel(it) }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appearanceSection(
    state: LauncherUiState,
    viewModel: AuroraViewModel,
    onPickCustomWallpaper: (Boolean) -> Unit
) {
    val s = state.settings
    item {
        OptionGroupTitle("Theme & Accent")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val active = s.themeMode == mode
                AuroraChipButton(
                    onClick = { viewModel.setThemeMode(mode) },
                    isActive = active,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) LocalAuroraTokens.current.textPrimary else LocalAuroraTokens.current.textSecondary
                        )
                    }
                }
            }
        }
    }
    item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Accent colour",
                style = MaterialTheme.typography.bodySmall,
                color = LocalAuroraTokens.current.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentPreset.entries.forEach { preset ->
                    val active = s.accentPreset == preset
                    AuroraFocusCard(
                        onClick = { viewModel.setAccentPreset(preset) },
                        isSelected = active,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.primaryHex))
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                            Text(
                                text = preset.label.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalAuroraTokens.current.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
    item {
        WallpaperPickerBlock(
            state = state,
            viewModel = viewModel,
            onPickCustomWallpaper = onPickCustomWallpaper
        )
    }
    item {
        OptionGroupTitle("Aurora Glass & Effects")
        OptionStepperRow(
            title = "Background dimming",
            valueLabel = "${(s.backgroundDimming * 100).roundToInt()}%",
            onDecrement = { viewModel.setBackgroundDimming(s.backgroundDimming - 0.06f) },
            onIncrement = { viewModel.setBackgroundDimming(s.backgroundDimming + 0.06f) }
        )
    }
    item {
        val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        OptionStepperRow(
            title = "Backdrop blur intensity",
            subtitle = if (blurSupported) "Hardware RenderEffect (Android 12+)" else "API < 31 uses clean scrim fallback",
            valueLabel = "${(s.blurIntensity * 100).roundToInt()}%",
            onDecrement = { viewModel.setBlurIntensity(s.blurIntensity - 0.1f) },
            onIncrement = { viewModel.setBlurIntensity(s.blurIntensity + 0.1f) }
        )
    }
    item {
        OptionStepperRow(
            title = "Glass panel opacity",
            valueLabel = "${(s.glassTransparency * 100).roundToInt()}%",
            onDecrement = { viewModel.setGlassTransparency(s.glassTransparency - 0.05f) },
            onIncrement = { viewModel.setGlassTransparency(s.glassTransparency + 0.05f) }
        )
    }
    item {
        OptionStepperRow(
            title = "Corner radius",
            valueLabel = "${s.cornerRadiusDp.roundToInt()} dp",
            onDecrement = { viewModel.setCornerRadiusDp(s.cornerRadiusDp - 2f) },
            onIncrement = { viewModel.setCornerRadiusDp(s.cornerRadiusDp + 2f) }
        )
    }
    item {
        OptionCycleRow(
            title = "Animation intensity",
            value = s.animationIntensity.label,
            onClick = {
                val vals = AnimationIntensity.entries
                viewModel.setAnimationIntensity(vals[(vals.indexOf(s.animationIntensity) + 1) % vals.size])
            }
        )
    }
    item {
        OptionToggleRow(
            title = "Performance Mode",
            subtitle = "Disables blur, parallax & ambient glow for low-RAM TVs",
            checked = s.performanceMode,
            onToggle = { viewModel.setPerformanceMode(!s.performanceMode) }
        )
    }
    item {
        OptionToggleRow(
            title = "Minecraft Theme Mode (Optional)",
            subtitle = "Inventory RAM blocks, XP bar, hearts & advancement toasts",
            checked = s.minecraftMode,
            onToggle = { viewModel.setMinecraftMode(!s.minecraftMode) }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.layoutSection(
    state: LauncherUiState,
    viewModel: AuroraViewModel
) {
    val s = state.settings
    item {
        OptionGroupTitle("Navigation & Grid")
        OptionCycleRow(
            title = "Navigation position",
            value = s.navPosition.label,
            onClick = {
                val next = if (s.navPosition == NavPosition.LEFT) NavPosition.TOP else NavPosition.LEFT
                viewModel.setNavPosition(next)
            }
        )
    }
    item {
        OptionStepperRow(
            title = "App drawer columns",
            valueLabel = "${s.appGridColumns}",
            onDecrement = { viewModel.setAppGridColumns(s.appGridColumns - 1) },
            onIncrement = { viewModel.setAppGridColumns(s.appGridColumns + 1) }
        )
    }
    item {
        OptionCycleRow(
            title = "Card size",
            value = s.cardSize.label,
            onClick = {
                val vals = CardSize.entries
                viewModel.setCardSize(vals[(vals.indexOf(s.cardSize) + 1) % vals.size])
            }
        )
    }
    item {
        OptionGroupTitle("Home Sections Visibility")
        OptionToggleRow("Favourites row", checked = s.showFavouritesSection) {
            viewModel.setShowFavouritesSection(!s.showFavouritesSection)
        }
    }
    item {
        OptionToggleRow("Continue Watching row", checked = s.showContinueWatchingSection) {
            viewModel.setShowContinueWatching(!s.showContinueWatchingSection)
        }
    }
    item {
        OptionToggleRow(
            title = "Show clearly labeled sample cards",
            subtitle = "Only visible when Watch Next & Pinned lists are empty",
            checked = s.showSampleCardsWhenEmpty
        ) {
            viewModel.setShowSampleCards(!s.showSampleCardsWhenEmpty)
        }
    }
    item {
        OptionToggleRow("System Overview panel", checked = s.showSystemWidgetsPanel) {
            viewModel.setShowSystemWidgets(!s.showSystemWidgetsPanel)
        }
    }
    item {
        OptionGroupTitle("Section Order")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            s.sectionOrder.forEachIndexed { idx, section ->
                SectionOrderRow(
                    section = section,
                    canMoveUp = idx > 0,
                    canMoveDown = idx < s.sectionOrder.lastIndex,
                    onUp = { viewModel.moveHomeSection(section, -1) },
                    onDown = { viewModel.moveHomeSection(section, +1) }
                )
            }
        }
    }
    item {
        OptionGroupTitle("System Widgets")
        OptionToggleRow("Memory (RAM)", checked = s.widgetRam) { viewModel.setWidgetRam(!s.widgetRam) }
    }
    item {
        OptionToggleRow("Internal Storage", checked = s.widgetStorage) { viewModel.setWidgetStorage(!s.widgetStorage) }
    }
    item {
        OptionToggleRow("Network / Wi-Fi", checked = s.widgetNetwork) { viewModel.setWidgetNetwork(!s.widgetNetwork) }
    }
    item {
        OptionToggleRow("Processor (arch & cores)", checked = s.widgetCpu) { viewModel.setWidgetCpu(!s.widgetCpu) }
    }
    item {
        OptionToggleRow("Display (resolution & Hz)", checked = s.widgetDisplay) { viewModel.setWidgetDisplay(!s.widgetDisplay) }
    }
    item {
        OptionToggleRow(
            title = "Battery (when hardware supported)",
            checked = s.widgetBattery
        ) { viewModel.setWidgetBattery(!s.widgetBattery) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.wifiSection(
    state: LauncherUiState,
    viewModel: AuroraViewModel
) {
    val net = state.systemSnapshot.network
    item {
        val tokens = LocalAuroraTokens.current
        AuroraGlassPanel(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                (if (net.isConnected) AuroraPalette.Success else AuroraPalette.Warning)
                                    .copy(alpha = 0.18f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (net.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = "Network",
                            tint = if (net.isConnected) AuroraPalette.Success else AuroraPalette.Warning,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (net.isConnected) (net.wifiSsid ?: net.transportLabel) else "Disconnected",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = if (net.isConnected) {
                                buildString {
                                    append("Connected via ${net.transportLabel}")
                                    if (net.signalLevel != null) append(" · Signal ${net.signalLevel + 1}/5")
                                }
                            } else {
                                "No active internet connection"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (net.isConnected) AuroraPalette.Success else AuroraPalette.Warning
                        )
                    }
                }
                if (net.signalLevel != null) {
                    SignalBarsIndicator(level = net.signalLevel + 1)
                }
            }
        }
    }
    item { OptionGroupTitle("Connection Telemetry") }
    item { SystemInfoReadoutRow("IPv4 Address", net.ipv4Address ?: "Unavailable") }
    item { SystemInfoReadoutRow("Gateway / Router", net.gatewayAddress ?: "Unavailable") }
    item {
        SystemInfoReadoutRow(
            "DNS Servers",
            if (net.dnsServers.isNotEmpty()) net.dnsServers.joinToString("  ·  ") else "Unavailable"
        )
    }
    if (net.linkSpeedMbps != null) {
        item { SystemInfoReadoutRow("Link Speed", "${net.linkSpeedMbps} Mbps") }
    }
    if (net.frequencyBandLabel != null) {
        item { SystemInfoReadoutRow("Frequency Band", net.frequencyBandLabel!!) }
    }
    if (net.rssiDbm != null) {
        item { SystemInfoReadoutRow("Signal Strength", "${net.rssiDbm} dBm") }
    }
    item {
        OptionGroupTitle("Actions")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AuroraFocusCard(
                onClick = { viewModel.refreshSystemNow() },
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = LocalAuroraTokens.current.secondary, modifier = Modifier.size(17.dp))
                    Text("Refresh", style = MaterialTheme.typography.titleMedium, color = LocalAuroraTokens.current.textPrimary)
                }
            }
        }
    }
    item {
        OptionActionButton("Switch Network / Enter Password (Android TV)") {
            viewModel.openWifiSettings()
        }
    }
    item {
        Text(
            text = "Android restricts non-system apps from storing Wi-Fi passwords directly, so Aurora TV shows live telemetry here and links cleanly to the system network picker when switching SSIDs.",
            style = MaterialTheme.typography.bodySmall,
            color = LocalAuroraTokens.current.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.displaySection(
    state: LauncherUiState,
    viewModel: AuroraViewModel
) {
    val s = state.settings
    val d = state.systemSnapshot.display
    item {
        val tokens = LocalAuroraTokens.current
        AuroraGlassPanel(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(tokens.primary.copy(alpha = 0.22f))
                            .border(1.5.dp, tokens.secondary, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Monitor,
                            contentDescription = "Display",
                            tint = tokens.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${d.resolutionTier} · ${d.refreshRateHz.toInt()} Hz",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = "${d.widthPx}×${d.heightPx} · ${d.densityDpi} dpi" +
                                if (d.supportsHdr) " · HDR" else " · SDR",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary
                        )
                    }
                }
            }
        }
    }
    item {
        OptionGroupTitle("Aurora Interface Display")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val active = s.themeMode == mode
                AuroraChipButton(
                    onClick = { viewModel.setThemeMode(mode) },
                    isActive = active,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) LocalAuroraTokens.current.textPrimary else LocalAuroraTokens.current.textSecondary
                        )
                    }
                }
            }
        }
    }
    item {
        OptionStepperRow(
            title = "Background dimming",
            valueLabel = "${(s.backgroundDimming * 100).roundToInt()}%",
            onDecrement = { viewModel.setBackgroundDimming(s.backgroundDimming - 0.06f) },
            onIncrement = { viewModel.setBackgroundDimming(s.backgroundDimming + 0.06f) }
        )
    }
    item {
        OptionStepperRow(
            title = "Glass panel opacity",
            valueLabel = "${(s.glassTransparency * 100).roundToInt()}%",
            onDecrement = { viewModel.setGlassTransparency(s.glassTransparency - 0.05f) },
            onIncrement = { viewModel.setGlassTransparency(s.glassTransparency + 0.05f) }
        )
    }
    item {
        val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        OptionStepperRow(
            title = "Backdrop blur",
            subtitle = if (blurSupported) "Hardware RenderEffect" else "Android <12 uses smooth scrim fallback",
            valueLabel = "${(s.blurIntensity * 100).roundToInt()}%",
            onDecrement = { viewModel.setBlurIntensity(s.blurIntensity - 0.1f) },
            onIncrement = { viewModel.setBlurIntensity(s.blurIntensity + 0.1f) }
        )
    }
    item {
        OptionCycleRow(
            title = "Card size",
            value = s.cardSize.label,
            onClick = {
                val vals = CardSize.entries
                viewModel.setCardSize(vals[(vals.indexOf(s.cardSize) + 1) % vals.size])
            }
        )
    }
    item {
        OptionStepperRow(
            title = "App drawer columns",
            valueLabel = "${s.appGridColumns}",
            onDecrement = { viewModel.setAppGridColumns(s.appGridColumns - 1) },
            onIncrement = { viewModel.setAppGridColumns(s.appGridColumns + 1) }
        )
    }
    item {
        OptionToggleRow(
            title = "Performance Mode",
            subtitle = "Smoother on 1 GB RAM TVs (disables parallax & glow)",
            checked = s.performanceMode,
            onToggle = { viewModel.setPerformanceMode(!s.performanceMode) }
        )
    }
    item {
        OptionGroupTitle("Hardware Panel")
        OptionActionButton("TV Picture / Backlight / HDMI (Android TV)") {
            viewModel.openDisplaySettings()
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.systemSection(
    state: LauncherUiState,
    viewModel: AuroraViewModel
) {
    val snap = state.systemSnapshot
    item {
        OptionGroupTitle("Hardware & Display")
        SystemInfoReadoutRow("Device", "${snap.manufacturer} ${snap.deviceModel}")
    }
    item { SystemInfoReadoutRow("Android Version", "${snap.androidVersion} (API ${snap.apiLevel})") }
    item {
        SystemInfoReadoutRow(
            "Display",
            "${snap.display.widthPx}×${snap.display.heightPx} (${snap.display.resolutionTier}) · ${snap.display.densityDpi} dpi · ${snap.display.refreshRateHz.toInt()} Hz" +
                if (snap.display.supportsHdr) " · HDR" else ""
        )
    }
    item {
        SystemInfoReadoutRow(
            "Memory (RAM)",
            "${SystemInfoRepository.formatBytes(snap.ram.availableBytes)} free / ${SystemInfoRepository.formatBytes(snap.ram.totalBytes)} total"
        )
    }
    item {
        SystemInfoReadoutRow(
            "Storage",
            "${SystemInfoRepository.formatBytes(snap.storage.availableBytes)} free / ${SystemInfoRepository.formatBytes(snap.storage.totalBytes)} total"
        )
    }
    item {
        SystemInfoReadoutRow(
            "CPU",
            "${snap.cpu.coreCount} cores · ${snap.cpu.abi} · ${snap.cpu.hardware}"
        )
    }
    item {
        SystemInfoReadoutRow(
            "Installed Apps",
            "${state.allApps.size} discovered · ${state.favouriteApps.size} starred · ${state.allApps.count { it.isHidden }} hidden"
        )
    }
    item { SystemInfoReadoutRow("Launcher Version", "Aurora TV v${snap.launcherVersion} (Kodak Edition)") }
    item {
        OptionGroupTitle("Android System Shortcuts")
        OptionActionButton("Set Default Home Launcher") { viewModel.openHomeChooserSettings() }
    }
    item { OptionActionButton("Open Android System Settings") { viewModel.openSystemSettings() } }
    item { OptionActionButton("Open Aurora Wi-Fi Panel") { viewModel.selectSettingsSection(SettingsSection.WIFI) } }
    item { OptionActionButton("Open Aurora Display Panel") { viewModel.selectSettingsSection(SettingsSection.DISPLAY) } }
    item {
        Spacer(modifier = Modifier.height(6.dp))
        OptionActionButton(
            label = "Reset Aurora Preferences",
            accent = AuroraPalette.Danger,
            onClick = { viewModel.resetAllPreferences() }
        )
    }
}

@Composable
private fun WallpaperPickerBlock(
    state: LauncherUiState,
    viewModel: AuroraViewModel,
    onPickCustomWallpaper: (Boolean) -> Unit
) {
    val tokens = LocalAuroraTokens.current
    var editingLightSlot by remember { mutableStateOf(false) }
    val activeSlotId = if (editingLightSlot) state.settings.lightWallpaperId else state.settings.darkWallpaperId
    val options = WallpaperCatalog.availableFor(state.settings, forLight = editingLightSlot)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OptionGroupTitle("Wallpaper Engine")
        OptionToggleRow(
            title = "Separate light & dark wallpapers",
            checked = state.settings.separateLightWallpaper,
            onToggle = { viewModel.setSeparateLightWallpaper(!state.settings.separateLightWallpaper) }
        )
        if (state.settings.separateLightWallpaper) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraChipButton(
                    onClick = { editingLightSlot = false; viewModel.previewWallpaper(null) },
                    isActive = !editingLightSlot,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "Dark Wallpaper",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!editingLightSlot) tokens.textPrimary else tokens.textSecondary
                        )
                    }
                }
                AuroraChipButton(
                    onClick = { editingLightSlot = true; viewModel.previewWallpaper(null) },
                    isActive = editingLightSlot,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "Light Wallpaper",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (editingLightSlot) tokens.textPrimary else tokens.textSecondary
                        )
                    }
                }
            }
        }

        options.forEach { spec ->
            val isActive = spec.id == activeSlotId
            val isPreviewing = state.previewWallpaper?.id == spec.id
            AuroraFocusCard(
                onClick = {
                    if (isPreviewing) {
                        viewModel.applyWallpaper(spec, forLightSlot = editingLightSlot)
                    } else {
                        viewModel.previewWallpaper(spec)
                    }
                },
                onFocusStateChange = { focused ->
                    if (focused) viewModel.previewWallpaper(spec)
                },
                isSelected = isActive,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(spec.title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                        Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                    Text(
                        text = when {
                            isActive -> "ACTIVE"
                            isPreviewing -> "APPLY"
                            else -> "PREVIEW"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) AuroraPalette.Success else tokens.secondary
                    )
                }
            }
        }

        OptionActionButton(
            label = "Import Custom Local Image (${if (editingLightSlot) "Light" else "Dark"})",
            leadingIcon = true,
            onClick = { onPickCustomWallpaper(editingLightSlot) }
        )
    }
}

@Composable
private fun WeatherLabelEditor(
    currentLabel: String,
    onSave: (String) -> Unit
) {
    val tokens = LocalAuroraTokens.current
    var draft by remember(currentLabel) { mutableStateOf(currentLabel) }
    AuroraGlassPanel(
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Manual Weather Display (no paid API)",
                style = MaterialTheme.typography.titleMedium,
                color = tokens.textPrimary
            )
            Text(
                text = "Leave blank to hide, or enter e.g. \"24°C Clear\"",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
            )
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(28) },
                singleLine = true,
                placeholder = { Text("24°C · Clear") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary,
                    focusedBorderColor = tokens.secondary,
                    unfocusedBorderColor = tokens.glassBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraChipButton(onClick = { onSave(draft.trim()) }) {
                    Text("Save Label", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                }
                AuroraChipButton(onClick = { draft = ""; onSave("") }) {
                    Text("Clear", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun SignalBarsIndicator(level: Int) {
    val tokens = LocalAuroraTokens.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        for (bar in 1..5) {
            val active = bar <= level.coerceIn(0, 5)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((6 + bar * 4).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (active) AuroraPalette.Success else tokens.textSecondary.copy(alpha = 0.25f)
                    )
            )
        }
    }
}

@Composable
private fun OptionGroupTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = LocalAuroraTokens.current.secondary,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun OptionToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onToggle,
        isSelected = checked,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (checked) tokens.primary else tokens.textSecondary.copy(alpha = 0.25f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (checked) "ON" else "OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun OptionCycleRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onClick,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
            Text(value, style = MaterialTheme.typography.labelLarge, color = tokens.secondary)
        }
    }
}

@Composable
private fun OptionStepperRow(
    title: String,
    valueLabel: String,
    subtitle: String? = null,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraGlassPanel(
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuroraChipButton(onClick = onDecrement, contentPadding = PaddingValues(8.dp)) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = tokens.textPrimary, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.secondary
                )
                AuroraChipButton(onClick = onIncrement, contentPadding = PaddingValues(8.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = tokens.textPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionOrderRow(
    section: HomeSection,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onUp: () -> Unit,
    onDown: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraGlassPanel(
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(section.label, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (canMoveUp) {
                    AuroraChipButton(onClick = onUp, contentPadding = PaddingValues(6.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up", tint = tokens.textPrimary, modifier = Modifier.size(16.dp))
                    }
                }
                if (canMoveDown) {
                    AuroraChipButton(onClick = onDown, contentPadding = PaddingValues(6.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down", tint = tokens.textPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemInfoReadoutRow(label: String, value: String) {
    val tokens = LocalAuroraTokens.current
    AuroraGlassPanel(
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
        }
    }
}

@Composable
private fun OptionActionButton(
    label: String,
    accent: Color? = null,
    leadingIcon: Boolean = false,
    onClick: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onClick,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon) {
                Icon(
                    Icons.Rounded.Image,
                    contentDescription = null,
                    tint = accent ?: tokens.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = accent ?: tokens.textPrimary
            )
        }
    }
}
