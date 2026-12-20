package com.auroratv.launcher

import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.DisplayInfo
import com.auroratv.launcher.model.HomeSection
import com.auroratv.launcher.model.RamInfo
import com.auroratv.launcher.model.StorageInfo
import com.auroratv.launcher.system.SystemInfoRepository
import com.auroratv.launcher.wallpaper.WallpaperCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherModelsTest {

    @Test
    fun ramAndStorageFractions_handleZeroAndNormalTotals() {
        val zeroRam = RamInfo(totalBytes = 0L, availableBytes = 0L, isLowMemory = false)
        assertEquals(0f, zeroRam.usedFraction, 0.0001f)
        assertEquals(0L, zeroRam.usedBytes)

        val normalRam = RamInfo(totalBytes = 2000L, availableBytes = 500L, isLowMemory = false)
        assertEquals(1500L, normalRam.usedBytes)
        assertEquals(0.75f, normalRam.usedFraction, 0.0001f)

        val storage = StorageInfo(totalBytes = 1000L, availableBytes = 250L)
        assertEquals(0.75f, storage.usedFraction, 0.0001f)
    }

    @Test
    fun displayResolutionTier_detects720p1080p4K() {
        assertEquals("720p", DisplayInfo(1280, 720, 213, 60f, false).resolutionTier)
        assertEquals("1080p", DisplayInfo(1920, 1080, 320, 60f, true).resolutionTier)
        assertEquals("4K", DisplayInfo(3840, 2160, 480, 60f, true).resolutionTier)
    }

    @Test
    fun wallpaperCatalog_separatesDarkAndLightSlots() {
        val settings = LauncherSettings(
            darkWallpaperId = WallpaperCatalog.ID_VOXEL_AURORA,
            lightWallpaperId = WallpaperCatalog.ID_DAWN_HORIZON,
            separateLightWallpaper = true
        )
        assertEquals(WallpaperCatalog.ID_VOXEL_AURORA, WallpaperCatalog.resolveActive(settings, isDark = true).id)
        assertEquals(WallpaperCatalog.ID_DAWN_HORIZON, WallpaperCatalog.resolveActive(settings, isDark = false).id)

        val shared = settings.copy(separateLightWallpaper = false)
        assertEquals(WallpaperCatalog.ID_VOXEL_AURORA, WallpaperCatalog.resolveActive(shared, isDark = false).id)
    }

    @Test
    fun homeSection_roundTripsByKey() {
        HomeSection.defaultOrder.forEach { section ->
            assertEquals(section, HomeSection.fromKey(section.key))
        }
        assertEquals(null, HomeSection.fromKey("nonexistent"))
    }

    @Test
    fun formatBytes_formatsMbAndGbCleanly() {
        assertEquals("—", SystemInfoRepository.formatBytes(0L))
        assertTrue(SystemInfoRepository.formatBytes(512L * 1024L * 1024L).endsWith("MB"))
        assertTrue(SystemInfoRepository.formatBytes(2L * 1024L * 1024L * 1024L).endsWith("GB"))
    }
}
