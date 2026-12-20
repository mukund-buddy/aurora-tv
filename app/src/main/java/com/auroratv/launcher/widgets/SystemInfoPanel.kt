package com.auroratv.launcher.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.components.MinecraftHeartRow
import com.auroratv.launcher.components.MinecraftInventoryRamBar
import com.auroratv.launcher.components.MinecraftXpWorkspaceBar
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.model.SystemSnapshot
import com.auroratv.launcher.system.SystemInfoRepository
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens

/**
 * Displays ONLY genuine Android metrics exposed by the OS.
 * Adapts cleanly to optional Minecraft-inspired mode when enabled in settings.
 */
@Composable
fun SystemInfoPanel(
    snapshot: SystemSnapshot,
    settings: LauncherSettings,
    currentDestination: NavDestination,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val hasAnyWidget = settings.widgetRam ||
        settings.widgetStorage ||
        settings.widgetNetwork ||
        settings.widgetCpu ||
        (settings.widgetBattery && snapshot.battery.isSupported) ||
        settings.widgetDisplay

    if (!hasAnyWidget) return

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (settings.widgetRam) {
                MetricGlassTile(
                    icon = Icons.Rounded.Memory,
                    title = "Memory",
                    value = "${SystemInfoRepository.formatBytes(snapshot.ram.availableBytes)} free",
                    subtitle = "${SystemInfoRepository.formatBytes(snapshot.ram.usedBytes)} / ${SystemInfoRepository.formatBytes(snapshot.ram.totalBytes)} used",
                    progress = snapshot.ram.usedFraction,
                    useMinecraftStyle = settings.minecraftMode,
                    isRamBar = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.widgetStorage) {
                MetricGlassTile(
                    icon = Icons.Rounded.Storage,
                    title = "Storage",
                    value = "${SystemInfoRepository.formatBytes(snapshot.storage.availableBytes)} free",
                    subtitle = "Internal of ${SystemInfoRepository.formatBytes(snapshot.storage.totalBytes)}",
                    progress = snapshot.storage.usedFraction,
                    useMinecraftStyle = settings.minecraftMode,
                    isRamBar = false,
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.widgetNetwork) {
                val netValue = if (snapshot.network.isConnected) {
                    snapshot.network.wifiSsid ?: snapshot.network.transportLabel
                } else {
                    "Offline"
                }
                val netSub = when {
                    !snapshot.network.isConnected -> "No active connection"
                    snapshot.network.signalLevel != null -> "Signal ${snapshot.network.signalLevel + 1}/5"
                    else -> snapshot.network.transportLabel
                }
                MetricGlassTile(
                    icon = if (snapshot.network.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    title = "Network",
                    value = netValue,
                    subtitle = netSub,
                    accentColor = if (snapshot.network.isConnected) AuroraPalette.Success else AuroraPalette.Warning,
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.widgetCpu) {
                MetricGlassTile(
                    icon = Icons.Rounded.DeveloperBoard,
                    title = "Processor",
                    value = "${snapshot.cpu.coreCount} Cores",
                    subtitle = "${snapshot.cpu.abi} · ${snapshot.cpu.hardware}",
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.widgetDisplay) {
                MetricGlassTile(
                    icon = Icons.Rounded.Monitor,
                    title = "Display",
                    value = "${snapshot.display.resolutionTier} · ${snapshot.display.refreshRateHz.toInt()} Hz",
                    subtitle = "${snapshot.display.widthPx}×${snapshot.display.heightPx}" +
                        if (snapshot.display.supportsHdr) " · HDR" else "",
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.widgetBattery && snapshot.battery.isSupported && snapshot.battery.percent != null) {
                BatteryGlassTile(
                    percent = snapshot.battery.percent,
                    isCharging = snapshot.battery.isCharging,
                    useMinecraftStyle = settings.minecraftMode,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (settings.minecraftMode) {
            Spacer(modifier = Modifier.height(10.dp))
            AuroraGlassPanel(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val destIndex = NavDestination.entries.indexOf(currentDestination) + 1
                MinecraftXpWorkspaceBar(
                    currentStep = destIndex,
                    totalSteps = NavDestination.entries.size,
                    levelLabel = "${snapshot.apiLevel}"
                )
            }
        }
    }
}

@Composable
private fun MetricGlassTile(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    accentColor: Color? = null,
    useMinecraftStyle: Boolean = false,
    isRamBar: Boolean = false
) {
    val tokens = LocalAuroraTokens.current
    val tint = accentColor ?: tokens.secondary
    AuroraGlassPanel(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.textPrimary,
                maxLines = 1
            )
            if (progress != null) {
                if (useMinecraftStyle && isRamBar) {
                    MinecraftInventoryRamBar(usedFraction = progress)
                } else {
                    LinearGlassMeter(progress = progress, color = tint)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BatteryGlassTile(
    percent: Int,
    isCharging: Boolean,
    useMinecraftStyle: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    AuroraGlassPanel(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (percent <= 20) AuroraPalette.Danger else AuroraPalette.Success,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "BATTERY",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                )
            }
            Text(
                text = "$percent%" + if (isCharging) " · Charging" else "",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.textPrimary
            )
            if (useMinecraftStyle) {
                MinecraftHeartRow(percent = percent, totalHearts = 8)
            } else {
                LinearGlassMeter(
                    progress = percent / 100f,
                    color = if (percent <= 20) AuroraPalette.Danger else AuroraPalette.Success
                )
            }
            Text(
                text = "Hardware reported",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
            )
        }
    }
}

@Composable
private fun LinearGlassMeter(
    progress: Float,
    color: Color
) {
    val tokens = LocalAuroraTokens.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(tokens.textSecondary.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(
                    Brush.horizontalGradient(listOf(tokens.primary, color))
                )
        )
    }
}
