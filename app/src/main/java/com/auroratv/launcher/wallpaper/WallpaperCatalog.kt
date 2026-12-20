package com.auroratv.launcher.wallpaper

import android.content.Context
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.WallpaperSourceType
import com.auroratv.launcher.model.WallpaperSpec

object WallpaperCatalog {
    const val ID_AURORA_PEAKS = "aurora_peaks"
    const val ID_FLOATING_ISLANDS = "floating_islands"
    const val ID_VOXEL_AURORA = "voxel_aurora"
    const val ID_DAWN_HORIZON = "dawn_horizon"
    const val ID_PURE_AURORA_GRADIENT = "pure_aurora_gradient"
    const val ID_CUSTOM_DARK = "custom_dark"
    const val ID_CUSTOM_LIGHT = "custom_light"

    val builtIn: List<WallpaperSpec> = listOf(
        WallpaperSpec(
            id = ID_AURORA_PEAKS,
            title = "Aurora Peaks",
            subtitle = "Midnight mountains & violet ribbons",
            sourceType = WallpaperSourceType.BUILTIN_DRAWABLE,
            drawableResName = "wp_aurora_peaks",
            isLightFriendly = false
        ),
        WallpaperSpec(
            id = ID_FLOATING_ISLANDS,
            title = "Floating Sanctuary",
            subtitle = "Glowing monoliths over indigo mist",
            sourceType = WallpaperSourceType.BUILTIN_DRAWABLE,
            drawableResName = "wp_floating_islands",
            isLightFriendly = false
        ),
        WallpaperSpec(
            id = ID_VOXEL_AURORA,
            title = "Voxel Twilight",
            subtitle = "Blocky terraces under northern lights",
            sourceType = WallpaperSourceType.BUILTIN_DRAWABLE,
            drawableResName = "wp_voxel_aurora",
            isLightFriendly = false
        ),
        WallpaperSpec(
            id = ID_DAWN_HORIZON,
            title = "Dawn Horizon",
            subtitle = "Soft pearl-lavender ridge (Light)",
            sourceType = WallpaperSourceType.BUILTIN_DRAWABLE,
            drawableResName = "wp_dawn_horizon",
            isLightFriendly = true
        ),
        WallpaperSpec(
            id = ID_PURE_AURORA_GRADIENT,
            title = "Pure Nebula",
            subtitle = "Zero-bitmap ultra-low RAM backdrop",
            sourceType = WallpaperSourceType.PROCEDURAL_GRADIENT,
            isLightFriendly = true
        )
    )

    fun availableFor(settings: LauncherSettings, forLight: Boolean): List<WallpaperSpec> {
        val list = builtIn.toMutableList()
        if (!forLight && !settings.customDarkWallpaperUri.isNullOrBlank()) {
            list += WallpaperSpec(
                id = ID_CUSTOM_DARK,
                title = "Custom Image (Dark)",
                subtitle = "Selected from local storage",
                sourceType = WallpaperSourceType.USER_URI,
                customUri = settings.customDarkWallpaperUri,
                isLightFriendly = false
            )
        }
        if (forLight && !settings.customLightWallpaperUri.isNullOrBlank()) {
            list += WallpaperSpec(
                id = ID_CUSTOM_LIGHT,
                title = "Custom Image (Light)",
                subtitle = "Selected from local storage",
                sourceType = WallpaperSourceType.USER_URI,
                customUri = settings.customLightWallpaperUri,
                isLightFriendly = true
            )
        }
        return list
    }

    fun resolveActive(settings: LauncherSettings, isDark: Boolean): WallpaperSpec {
        val useLightSlot = !isDark && settings.separateLightWallpaper
        val targetId = if (useLightSlot) settings.lightWallpaperId else settings.darkWallpaperId
        val customUri = if (useLightSlot) settings.customLightWallpaperUri else settings.customDarkWallpaperUri

        if ((targetId == ID_CUSTOM_DARK || targetId == ID_CUSTOM_LIGHT) && !customUri.isNullOrBlank()) {
            return WallpaperSpec(
                id = targetId,
                title = if (useLightSlot) "Custom Image (Light)" else "Custom Image (Dark)",
                subtitle = "Selected from local storage",
                sourceType = WallpaperSourceType.USER_URI,
                customUri = customUri,
                isLightFriendly = useLightSlot
            )
        }

        return builtIn.firstOrNull { it.id == targetId }
            ?: if (useLightSlot) builtIn.first { it.id == ID_DAWN_HORIZON } else builtIn.first()
    }

    fun resolveDrawableResId(context: Context, drawableName: String?): Int {
        if (drawableName.isNullOrBlank()) return 0
        return context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    }
}
