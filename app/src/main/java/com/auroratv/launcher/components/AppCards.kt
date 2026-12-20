package com.auroratv.launcher.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.auroratv.launcher.applications.AppArtwork
import com.auroratv.launcher.applications.AppRepository
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.ContentSourceType
import com.auroratv.launcher.model.ContinueWatchingItem
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens

@Composable
fun AppTileCard(
    app: AppEntry,
    appRepository: AppRepository,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    onMenuAction: (() -> Unit)? = null,
    onFocusStateChange: ((Boolean) -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    useAspectRatio: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val artwork = produceState<AppArtwork?>(initialValue = null, key1 = app.uniqueKey) {
        value = appRepository.loadCardArtwork(app)
    }.value

    Column(
        modifier = if (useAspectRatio) modifier.fillMaxWidth() else modifier.width(width),
        horizontalAlignment = Alignment.Start
    ) {
        AuroraFocusCard(
            onClick = onClick,
            onMenuAction = onMenuAction,
            focusRequester = focusRequester,
            onFocusStateChange = onFocusStateChange,
            contentPadding = PaddingValues(0.dp),
            modifier = if (useAspectRatio) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            } else {
                Modifier
                    .width(width)
                    .height(height)
            }
        ) { isFocused ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (artwork?.banner != null) {
                    Image(
                        bitmap = artwork.banner,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Elegant fallback glass tile displaying the app's genuine icon
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        tokens.primary.copy(alpha = 0.28f),
                                        tokens.secondaryBackground.copy(alpha = 0.88f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (artwork?.icon != null) {
                            Image(
                                bitmap = artwork.icon,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Text(
                                text = app.label.take(2).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.textPrimary
                            )
                        }
                    }
                }

                // Subtle bottom readability gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = if (isFocused) 0.45f else 0.62f))
                            )
                        )
                )

                // Top-right badge for favourite or sideloaded status
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!app.isLeanback) {
                        StatusBadgePill(label = "MOBILE", color = tokens.secondary.copy(alpha = 0.88f))
                    }
                    if (app.isFavourite) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color.Black.copy(alpha = 0.58f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Favourite",
                                tint = AuroraPalette.Warning,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = tokens.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
fun ContinueWatchingCard(
    item: ContinueWatchingItem,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    onUnpin: (() -> Unit)? = null,
    onFocusStateChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val badgeColor = when (item.sourceType) {
        ContentSourceType.WATCH_NEXT -> AuroraPalette.Success
        ContentSourceType.PINNED -> tokens.secondary
        ContentSourceType.SAMPLE -> AuroraPalette.Warning
    }

    AuroraFocusCard(
        onClick = onClick,
        onMenuAction = onUnpin,
        onFocusStateChange = onFocusStateChange,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .width(width)
            .height(height)
    ) { isFocused ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (item.posterUri != null) {
                AsyncImage(
                    model = item.posterUri,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Tasteful abstract card surface tailored to source type (zero stock clutter)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                when (item.sourceType) {
                                    ContentSourceType.SAMPLE -> listOf(
                                        Color(0xFF1A1542),
                                        Color(0xFF0C1D3A),
                                        Color(0xFF122338)
                                    )
                                    ContentSourceType.PINNED -> listOf(
                                        tokens.primary.copy(alpha = 0.42f),
                                        Color(0xFF0E172A)
                                    )
                                    ContentSourceType.WATCH_NEXT -> listOf(
                                        Color(0xFF11263B),
                                        Color(0xFF0A1020)
                                    )
                                }
                            )
                        )
                )
            }

            // Contrast gradient for text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.16f),
                            0.55f to Color.Black.copy(alpha = 0.56f),
                            1f to Color.Black.copy(alpha = 0.88f)
                        )
                    )
            )

            // Top row: honest source label + duration/type
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadgePill(label = item.sourceType.badgeLabel, color = badgeColor)
                Icon(
                    imageVector = if (item.sourceType == ContentSourceType.PINNED) {
                        Icons.Rounded.PushPin
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = null,
                    tint = if (isFocused) Color.White else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Bottom metadata & progress
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(item.subtitle)
                        if (!item.durationLabel.isNullOrBlank()) {
                            append(" · ")
                            append(item.durationLabel)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.progressFraction != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.progressFraction.coerceIn(0.02f, 1f))
                                .height(4.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Brush.horizontalGradient(listOf(tokens.primary, tokens.secondary)))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadgePill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.24f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}
