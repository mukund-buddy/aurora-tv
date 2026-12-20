package com.auroratv.launcher.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auroratv.launcher.components.AuroraFocusCard
import com.auroratv.launcher.components.AuroraGlassPanel
import com.auroratv.launcher.model.NavDestination
import com.auroratv.launcher.theme.LocalAuroraTokens

@Composable
fun AuroraLeftNavRail(
    selectedDestination: NavDestination,
    isLiveTvSupported: Boolean,
    isSettingsOpen: Boolean,
    onSelect: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    var railFocused by remember { mutableStateOf(false) }

    val items = remember(isLiveTvSupported) {
        NavDestination.entries.filter { it != NavDestination.LIVE_TV || isLiveTvSupported }
    }

    val railWidth by animateDpAsState(
        targetValue = if (railFocused) 196.dp else 72.dp,
        animationSpec = tween(durationMillis = tokens.focusAnimDurationMs),
        label = "railWidth"
    )

    AuroraGlassPanel(
        modifier = modifier
            .width(railWidth)
            .fillMaxHeight(),
        cornerRadius = (tokens.cornerRadius.value + 6f).coerceAtMost(28f).dp,
        contentPadding = PaddingValues(vertical = 18.dp, horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = if (railFocused) Alignment.Start else Alignment.CenterHorizontally
        ) {
            // Minimal Aurora brand mark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = if (railFocused) 8.dp else 0.dp)
                    .padding(bottom = 22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(tokens.primary, tokens.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                AnimatedVisibility(
                    visible = railFocused,
                    enter = fadeIn(tween(tokens.focusAnimDurationMs)),
                    exit = fadeOut(tween(tokens.focusAnimDurationMs / 2))
                ) {
                    Column(modifier = Modifier.padding(start = 10.dp)) {
                        Text(
                            text = "AURORA TV",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = "Kodak Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items.filter { it != NavDestination.SETTINGS }.forEach { destination ->
                    NavRailItem(
                        destination = destination,
                        isSelected = destination == selectedDestination && !isSettingsOpen,
                        expanded = railFocused,
                        onFocusChange = { focused ->
                            railFocused = focused
                        },
                        onClick = { onSelect(destination) }
                    )
                }
            }

            // Pin Settings cleanly to the bottom of the rail
            NavRailItem(
                destination = NavDestination.SETTINGS,
                isSelected = isSettingsOpen,
                expanded = railFocused,
                onFocusChange = { focused ->
                    railFocused = focused
                },
                onClick = { onSelect(NavDestination.SETTINGS) }
            )
        }
    }
}

@Composable
fun AuroraTopNavBar(
    selectedDestination: NavDestination,
    isLiveTvSupported: Boolean,
    isSettingsOpen: Boolean,
    onSelect: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val items = remember(isLiveTvSupported) {
        NavDestination.entries.filter { it != NavDestination.LIVE_TV || isLiveTvSupported }
    }

    AuroraGlassPanel(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = (tokens.cornerRadius.value + 4f).coerceAtMost(26f).dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tokens.primary, tokens.secondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "AURORA TV",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textPrimary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { destination ->
                    val isSelected = if (destination == NavDestination.SETTINGS) {
                        isSettingsOpen
                    } else {
                        destination == selectedDestination && !isSettingsOpen
                    }
                    AuroraFocusCard(
                        onClick = { onSelect(destination) },
                        isSelected = isSelected,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) { isFocused ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = destination.iconVector(),
                                contentDescription = destination.label,
                                tint = when {
                                    isFocused -> tokens.secondary
                                    isSelected -> tokens.primary
                                    else -> tokens.textSecondary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isFocused || isSelected) tokens.textPrimary else tokens.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavRailItem(
    destination: NavDestination,
    isSelected: Boolean,
    expanded: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onClick,
        isSelected = isSelected,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(
            horizontal = if (expanded) 12.dp else 10.dp,
            vertical = 11.dp
        ),
        onFocusStateChange = onFocusChange,
        modifier = if (expanded) Modifier.fillMaxWidth() else Modifier
    ) { isFocused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
        ) {
            if (isSelected && !expanded) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(tokens.secondary)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = destination.iconVector(),
                contentDescription = destination.label,
                tint = when {
                    isFocused -> tokens.secondary
                    isSelected -> tokens.textPrimary
                    else -> tokens.textSecondary
                },
                modifier = Modifier.size(21.dp)
            )
            if (expanded) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFocused || isSelected) tokens.textPrimary else tokens.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

private fun NavDestination.iconVector(): ImageVector = when (this) {
    NavDestination.HOME -> Icons.Rounded.Home
    NavDestination.APPS -> Icons.Rounded.Apps
    NavDestination.MEDIA -> Icons.Rounded.Movie
    NavDestination.LIVE_TV -> Icons.Rounded.LiveTv
    NavDestination.SETTINGS -> Icons.Rounded.Settings
}
