package com.auroratv.launcher.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.tvprovider.media.tv.TvContractCompat
import androidx.tvprovider.media.tv.WatchNextProgram
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.AppEntry
import com.auroratv.launcher.model.ContentSourceType
import com.auroratv.launcher.model.ContinueWatchingItem
import com.auroratv.launcher.model.WatchNextProviderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ContinueWatchingResult(
    val status: WatchNextProviderStatus,
    val items: List<ContinueWatchingItem>
)

/**
 * Legitimate Continue Watching data source:
 * 1. Safely queries Android TV Watch Next provider (when OS grants READ_EPG_DATA).
 * 2. Includes user-pinned app/content cards stored locally in DataStore.
 * 3. Only shows clearly labeled SAMPLE cards if neither source has items AND the user allows them.
 * Never fabricates watch history.
 */
class ContinueWatchingRepository(private val context: Context) {

    suspend fun load(
        settings: LauncherSettings,
        installedApps: List<AppEntry>
    ): ContinueWatchingResult = withContext(Dispatchers.IO) {
        val watchNextAttempt = queryWatchNext()
        val pinnedItems = buildPinnedItems(settings, installedApps)

        val merged = buildList {
            addAll(watchNextAttempt.items)
            addAll(pinnedItems)
        }

        if (merged.isNotEmpty()) {
            return@withContext ContinueWatchingResult(
                status = watchNextAttempt.status,
                items = merged
            )
        }

        val fallback = if (settings.showSampleCardsWhenEmpty) {
            sampleCards()
        } else {
            emptyList()
        }

        ContinueWatchingResult(
            status = watchNextAttempt.status,
            items = fallback
        )
    }

    fun openItem(item: ContinueWatchingItem): Result<Unit> = runCatching {
        when {
            item.intentUri != null -> {
                val intent = Intent(Intent.ACTION_VIEW, item.intentUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    item.packageName?.let { setPackage(it) }
                }
                context.startActivity(intent)
            }
            !item.packageName.isNullOrBlank() -> {
                val pm = context.packageManager
                val intent = pm.getLeanbackLaunchIntentForPackage(item.packageName)
                    ?: pm.getLaunchIntentForPackage(item.packageName)
                    ?: error("App not installed")
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            else -> error("Sample preview card — pin an app from the App Drawer")
        }
    }

    private fun queryWatchNext(): ContinueWatchingResult {
        return try {
            val cursor = context.contentResolver.query(
                TvContractCompat.WatchNextPrograms.CONTENT_URI,
                null,
                null,
                null,
                "${TvContractCompat.WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS} DESC"
            ) ?: return ContinueWatchingResult(WatchNextProviderStatus.UNAVAILABLE, emptyList())

            cursor.use { c ->
                val list = ArrayList<ContinueWatchingItem>()
                while (c.moveToNext() && list.size < 16) {
                    val program = WatchNextProgram.fromCursor(c)
                    val title = program.title?.takeIf { it.isNotBlank() } ?: continue
                    val duration = program.durationMillis
                    val position = program.lastPlaybackPositionMillis
                    val progress = if (duration > 0 && position > 0) {
                        (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                    } else null
                    val durationLabel = if (duration > 0) {
                        val remainingMin = ((duration - position).coerceAtLeast(0) / 60000L)
                        if (remainingMin > 0) "${remainingMin}m left" else null
                    } else null

                    list += ContinueWatchingItem(
                        id = "wn_${program.id}",
                        title = title,
                        subtitle = program.description?.takeIf { it.isNotBlank() }
                            ?: program.packageName.orEmpty(),
                        sourceType = ContentSourceType.WATCH_NEXT,
                        packageName = program.packageName,
                        intentUri = program.intentUri,
                        posterUri = program.posterArtUri,
                        progressFraction = progress,
                        durationLabel = durationLabel
                    )
                }
                val status = if (list.isEmpty()) {
                    WatchNextProviderStatus.EMPTY
                } else {
                    WatchNextProviderStatus.AVAILABLE
                }
                ContinueWatchingResult(status, list)
            }
        } catch (_: SecurityException) {
            ContinueWatchingResult(WatchNextProviderStatus.PERMISSION_RESTRICTED, emptyList())
        } catch (_: Exception) {
            ContinueWatchingResult(WatchNextProviderStatus.UNAVAILABLE, emptyList())
        }
    }

    private fun buildPinnedItems(
        settings: LauncherSettings,
        installedApps: List<AppEntry>
    ): List<ContinueWatchingItem> {
        val appMap = installedApps.associateBy { it.packageName }
        return settings.pinnedContentPackages.mapNotNull { pkg ->
            val app = appMap[pkg] ?: return@mapNotNull null
            ContinueWatchingItem(
                id = "pin_${app.packageName}",
                title = app.label,
                subtitle = "Pinned quick resume shortcut",
                sourceType = ContentSourceType.PINNED,
                packageName = app.packageName,
                posterUri = null,
                progressFraction = null,
                durationLabel = if (app.isLeanback) "TV App" else "App"
            )
        }
    }

    private fun sampleCards(): List<ContinueWatchingItem> {
        val pkg = context.packageName
        return listOf(
            ContinueWatchingItem(
                id = "sample_1",
                title = "Aurora Horizon",
                subtitle = "Demo · Press Menu on any app to pin",
                sourceType = ContentSourceType.SAMPLE,
                posterUri = Uri.parse("android.resource://$pkg/drawable/wp_aurora_peaks"),
                progressFraction = 0.62f,
                durationLabel = "Sample"
            ),
            ContinueWatchingItem(
                id = "sample_2",
                title = "Floating Sanctuary",
                subtitle = "Demo · Auto-syncs with Watch Next",
                sourceType = ContentSourceType.SAMPLE,
                posterUri = Uri.parse("android.resource://$pkg/drawable/wp_floating_islands"),
                progressFraction = 0.34f,
                durationLabel = "Sample"
            ),
            ContinueWatchingItem(
                id = "sample_3",
                title = "Voxel Twilight",
                subtitle = "Demo · Hide samples in Layout",
                sourceType = ContentSourceType.SAMPLE,
                posterUri = Uri.parse("android.resource://$pkg/drawable/wp_voxel_aurora"),
                progressFraction = 0.85f,
                durationLabel = "Sample"
            )
        )
    }
}
