package com.auroratv.launcher.wallpaper

import android.net.Uri
import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.auroratv.launcher.model.AnimationIntensity
import com.auroratv.launcher.model.WallpaperSourceType
import com.auroratv.launcher.model.WallpaperSpec
import com.auroratv.launcher.theme.AuroraPalette
import com.auroratv.launcher.theme.LocalAuroraTokens

/**
 * Hardware-friendly Aurora wallpaper renderer.
 * - Crossfades smoothly between wallpapers.
 * - Uses downsampled Coil decoding + memory caching to stay lean on Kodak TV RAM.
 * - Applies RenderEffect blur only on Android 12+ (API 31+) when Performance Mode is off.
 * - Applies subtle parallax tied to active focus/navigation offset when animations allow.
 */
@Composable
fun AuroraWallpaperBackground(
    wallpaper: WallpaperSpec,
    parallaxX: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAuroraTokens.current
    val context = LocalContext.current
    val canAnimate = tokens.effectiveAnimations != AnimationIntensity.OFF
    val canParallax = tokens.effectiveAnimations == AnimationIntensity.FULL && !tokens.performanceMode

    val smoothParallax by animateFloatAsState(
        targetValue = if (canParallax) parallaxX.coerceIn(-1f, 1f) else 0f,
        animationSpec = tween(durationMillis = 520),
        label = "wallpaperParallax"
    )

    val blurRadiusDp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !tokens.performanceMode) {
        (tokens.effectiveBlur * 18f).dp
    } else {
        0.dp
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
    ) {
        Crossfade(
            targetState = wallpaper,
            animationSpec = tween(durationMillis = if (canAnimate) 480 else 0),
            label = "wallpaperCrossfade"
        ) { active ->
            when (active.sourceType) {
                WallpaperSourceType.BUILTIN_DRAWABLE -> {
                    val resId = remember(active.drawableResName) {
                        WallpaperCatalog.resolveDrawableResId(context, active.drawableResName)
                    }
                    if (resId != 0) {
                        val req = remember(resId) {
                            ImageRequest.Builder(context)
                                .data(resId)
                                .crossfade(false)
                                .allowHardware(true)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = active.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = if (canParallax) 1.045f else 1.0f
                                    scaleY = if (canParallax) 1.045f else 1.0f
                                    translationX = if (canParallax) -smoothParallax * 22f else 0f
                                }
                                .then(if (blurRadiusDp > 0.dp) Modifier.blur(blurRadiusDp) else Modifier)
                        )
                    } else {
                        ProceduralAuroraBackdrop(isDark = tokens.isDark, animate = canAnimate)
                    }
                }

                WallpaperSourceType.USER_URI -> {
                    val parsedUri = remember(active.customUri) {
                        active.customUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
                    }
                    if (parsedUri != null) {
                        val req = remember(parsedUri) {
                            ImageRequest.Builder(context)
                                .data(parsedUri)
                                .size(1920, 1080)
                                .crossfade(false)
                                .allowHardware(true)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = active.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = if (canParallax) 1.04f else 1.0f
                                    scaleY = if (canParallax) 1.04f else 1.0f
                                    translationX = if (canParallax) -smoothParallax * 18f else 0f
                                }
                                .then(if (blurRadiusDp > 0.dp) Modifier.blur(blurRadiusDp) else Modifier)
                        )
                    } else {
                        ProceduralAuroraBackdrop(isDark = tokens.isDark, animate = canAnimate)
                    }
                }

                WallpaperSourceType.PROCEDURAL_GRADIENT -> {
                    ProceduralAuroraBackdrop(isDark = tokens.isDark, animate = canAnimate)
                }
            }
        }

        // Subtle atmospheric ambient light accent (lightweight radial gradient, zero shader overhead)
        if (!tokens.performanceMode) {
            AmbientAuroraGlow(
                primary = tokens.primary,
                secondary = tokens.secondary,
                animate = tokens.effectiveAnimations == AnimationIntensity.FULL
            )
        }

        // Contrast-protecting gradient scrim for razor-sharp TV-distance readability
        val dimAlpha = tokens.backgroundDimming.coerceIn(0f, 0.85f)
        val scrimColor = if (tokens.isDark) AuroraPalette.DeepSpace else Color(0xFFF1F5F9)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to scrimColor.copy(alpha = (dimAlpha + 0.30f).coerceAtMost(0.92f)),
                        0.46f to scrimColor.copy(alpha = (dimAlpha + 0.06f).coerceAtMost(0.84f)),
                        1f to scrimColor.copy(alpha = dimAlpha * 0.6f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to scrimColor.copy(alpha = (dimAlpha * 0.72f).coerceAtMost(0.75f)),
                        0.32f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1f to scrimColor.copy(alpha = (dimAlpha + 0.24f).coerceAtMost(0.88f))
                    )
                )
        )
    }
}

@Composable
private fun ProceduralAuroraBackdrop(
    isDark: Boolean,
    animate: Boolean
) {
    val tokens = LocalAuroraTokens.current
    val baseColors = if (isDark) {
        listOf(AuroraPalette.DeepSpace, Color(0xFF0E1330), Color(0xFF091426))
    } else {
        listOf(Color(0xFFEAF0FB), Color(0xFFDDE7FA), Color(0xFFE9E4F8))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(baseColors))
    ) {
        AmbientAuroraGlow(
            primary = tokens.primary,
            secondary = tokens.secondary,
            animate = animate,
            strong = true
        )
    }
}

@Composable
private fun AmbientAuroraGlow(
    primary: Color,
    secondary: Color,
    animate: Boolean,
    strong: Boolean = false
) {
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "auroraDrift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "auroraPhase"
        )
        value
    } else {
        0.35f
    }

    val alphaScale = if (strong) 0.34f else 0.14f

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = alphaScale), Color.Transparent),
                center = Offset(size.width * (0.28f + phase * 0.14f), size.height * 0.18f),
                radius = size.width * 0.45f
            ),
            radius = size.width * 0.45f,
            center = Offset(size.width * (0.28f + phase * 0.14f), size.height * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = alphaScale * 0.85f), Color.Transparent),
                center = Offset(size.width * (0.78f - phase * 0.12f), size.height * 0.28f),
                radius = size.width * 0.40f
            ),
            radius = size.width * 0.40f,
            center = Offset(size.width * (0.78f - phase * 0.12f), size.height * 0.28f)
        )
    }
}
