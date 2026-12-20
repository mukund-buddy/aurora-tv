package com.auroratv.launcher.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.auroratv.launcher.theme.LocalAuroraTokens

/**
 * Reusable translucent Aurora Glass surface with subtle directional gradient,
 * top specular rim highlight, and controlled neon focus accent.
 */
@Composable
fun AuroraGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    isFocused: Boolean = false,
    isSelected: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    overrideFillAlpha: Float? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalAuroraTokens.current
    val radius = cornerRadius ?: tokens.cornerRadius
    val shape = RoundedCornerShape(radius)

    val fillTop = if (overrideFillAlpha != null) {
        tokens.glassFillTop.copy(alpha = overrideFillAlpha)
    } else {
        tokens.glassFillTop
    }
    val fillBottom = if (overrideFillAlpha != null) {
        tokens.glassFillBottom.copy(alpha = (overrideFillAlpha - 0.12f).coerceAtLeast(0.18f))
    } else {
        tokens.glassFillBottom
    }

    val targetBorderColor = when {
        isFocused -> tokens.secondary.copy(alpha = 0.92f)
        isSelected -> tokens.primary.copy(alpha = 0.72f)
        else -> tokens.glassBorder
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = tokens.focusAnimDurationMs),
        label = "glassBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = when {
            isFocused -> 2.dp
            isSelected -> 1.5.dp
            else -> 1.dp
        },
        animationSpec = tween(durationMillis = tokens.focusAnimDurationMs),
        label = "glassBorderWidth"
    )

    val shadowElevation = when {
        isFocused && !tokens.performanceMode -> 18.dp
        isSelected && !tokens.performanceMode -> 10.dp
        else -> 4.dp
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = if (isFocused) tokens.primary else Color.Black,
                spotColor = if (isFocused) tokens.secondary else Color.Black
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(fillTop, fillBottom),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .drawBehind {
                // Crisp top specular glass highlight
                drawLine(
                    color = if (isFocused) tokens.secondary.copy(alpha = 0.6f) else tokens.glassHighlight,
                    start = Offset(radius.toPx() * 0.7f, 1f),
                    end = Offset(size.width - radius.toPx() * 0.7f, 1f),
                    strokeWidth = 1.5f
                )
            }
            .border(BorderStroke(borderWidth, borderColor), shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * TV-remote-first focusable glass card.
 * Handles D-pad center, Enter, Numpad Enter, and optional Menu/Long-press key cleanly
 * without relying on touchscreen or mouse input.
 */
@Composable
fun AuroraFocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuAction: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    isSelected: Boolean = false,
    cornerRadius: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    onFocusStateChange: ((Boolean) -> Unit)? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    val tokens = LocalAuroraTokens.current
    var isFocused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) tokens.focusScale else 1.0f,
        animationSpec = tween(
            durationMillis = tokens.focusAnimDurationMs,
            easing = FastOutSlowInEasing
        ),
        label = "focusScale"
    )

    val reqModifier = if (focusRequester != null) {
        Modifier.focusRequester(focusRequester)
    } else {
        Modifier
    }

    AuroraGlassPanel(
        modifier = modifier
            .then(reqModifier)
            .zIndex(if (isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { state ->
                val nowFocused = state.isFocused
                if (nowFocused != isFocused) {
                    isFocused = nowFocused
                    onFocusStateChange?.invoke(nowFocused)
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                            onClick()
                            true
                        }
                        Key.Menu -> {
                            if (onMenuAction != null) {
                                onMenuAction()
                                true
                            } else {
                                false
                            }
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = cornerRadius,
        isFocused = isFocused,
        isSelected = isSelected,
        contentPadding = contentPadding
    ) {
        content(isFocused)
    }
}

/**
 * Compact pill button for top status bar, filters, and settings actions.
 */
@Composable
fun AuroraChipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    val tokens = LocalAuroraTokens.current
    AuroraFocusCard(
        onClick = onClick,
        modifier = modifier,
        isSelected = isActive,
        cornerRadius = (tokens.cornerRadius.value * 1.4f).coerceAtLeast(18f).dp,
        contentPadding = contentPadding,
        content = content
    )
}
