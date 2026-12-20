package com.auroratv.launcher.launcher

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.auroratv.launcher.components.AuroraChipButton
import com.auroratv.launcher.components.MinecraftHeartRow
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.SystemSnapshot
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens

@Composable
fun TopStatusBar(
    clockText: String,
    dateText: String,
    settings: LauncherSettings,
    snapshot: SystemSnapshot,
    onOpenApps: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Large cinematic clock + date + optional manual weather note
        Column {
            Text(
                text = clockText,
                style = MaterialTheme.typography.displayLarge,
                color = tokens.textPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (settings.showDate) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.textSecondary
                    )
                }
                if (settings.weatherLabel.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cloud,
                            contentDescription = "Weather",
                            tint = tokens.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = settings.weatherLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary
                        )
                    }
                }
            }
        }

        // Right: Status pills & quick shortcuts
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Optional battery indicator (only when TV/box hardware reports a battery)
            if (snapshot.battery.isSupported && snapshot.battery.percent != null) {
                AuroraChipButton(
                    onClick = onOpenSettings,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (snapshot.battery.isCharging) {
                                Icons.Rounded.BatteryChargingFull
                            } else {
                                Icons.Rounded.BatteryStd
                            },
                            contentDescription = "Battery",
                            tint = if (snapshot.battery.percent <= 20) AuroraPalette.Danger else AuroraPalette.Success,
                            modifier = Modifier.size(18.dp)
                        )
                        if (settings.minecraftMode) {
                            MinecraftHeartRow(percent = snapshot.battery.percent, totalHearts = 5)
                        } else {
                            Text(
                                text = "${snapshot.battery.percent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.textPrimary
                            )
                        }
                    }
                }
            }

            // Wi-Fi / Network pill
            AuroraChipButton(
                onClick = onOpenWifi,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (snapshot.network.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = "Network status",
                        tint = if (snapshot.network.isConnected) AuroraPalette.Success else AuroraPalette.Warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (snapshot.network.isConnected) {
                            snapshot.network.wifiSsid ?: snapshot.network.transportLabel
                        } else {
                            "Offline"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.textPrimary,
                        maxLines = 1
                    )
                }
            }

            // App Drawer shortcut
            AuroraChipButton(
                onClick = onOpenApps,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = "App Drawer",
                        tint = tokens.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Apps",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.textPrimary
                    )
                }
            }

            // Settings shortcut
            AuroraChipButton(
                onClick = onOpenSettings,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(0.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.textPrimary
                    )
                }
            }
        }
    }
}
