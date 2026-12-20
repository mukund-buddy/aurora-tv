package com.auroratv.launcher.applications

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.auroratv.launcher.data.LauncherSettings
import com.auroratv.launcher.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

/**
 * Discovers installed Android TV (LEANBACK_LAUNCHER) and optional sideloaded apps
 * while respecting Android 11+ package visibility rules declared in AndroidManifest.xml.
 */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    // Bounded bitmap cache to keep RAM tight on budget Kodak Android TV hardware.
    private val bannerCache = LruCache<String, ImageBitmap>(48)
    private val iconCache = LruCache<String, ImageBitmap>(64)

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                bannerCache.evictAll()
                iconCache.evictAll()
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    suspend fun loadApps(settings: LauncherSettings): List<AppEntry> = withContext(Dispatchers.IO) {
        val selfPkg = context.packageName
        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val mobileIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val leanbackInfos = queryActivitiesCompat(leanbackIntent)
        val mobileInfos = queryActivitiesCompat(mobileIntent)

        val entriesByPackage = LinkedHashMap<String, AppEntry>()

        // Prefer Leanback TV activities when an app exposes both Leanback and mobile entries.
        for (info in leanbackInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPkg || entriesByPackage.containsKey(pkg)) continue
            entriesByPackage[pkg] = info.toAppEntry(isLeanback = true, settings = settings)
        }

        for (info in mobileInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPkg || entriesByPackage.containsKey(pkg)) continue
            entriesByPackage[pkg] = info.toAppEntry(isLeanback = false, settings = settings)
        }

        val orderMap = settings.appOrder.withIndex().associate { (index, pkg) -> pkg to index }

        entriesByPackage.values
            .map { entry ->
                entry.copy(
                    isFavourite = entry.packageName in settings.favouritePackages,
                    isHidden = entry.packageName in settings.hiddenPackages,
                    customOrderIndex = orderMap[entry.packageName] ?: Int.MAX_VALUE
                )
            }
            .sortedWith(
                compareBy<AppEntry>(
                    { !it.isFavourite },
                    { it.customOrderIndex },
                    { !it.isLeanback },
                    { it.label.lowercase() }
                )
            )
    }

    suspend fun loadCardArtwork(app: AppEntry): AppArtwork = withContext(Dispatchers.IO) {
        val bannerKey = "banner:${app.uniqueKey}"
        val iconKey = "icon:${app.uniqueKey}"

        val cachedBanner = bannerCache.get(bannerKey)
        val cachedIcon = iconCache.get(iconKey)
        if (cachedBanner != null || cachedIcon != null) {
            return@withContext AppArtwork(banner = cachedBanner, icon = cachedIcon)
        }

        val component = ComponentName(app.packageName, app.activityName)
        val bannerDrawable = runCatching {
            packageManager.getActivityBanner(component)
                ?: packageManager.getApplicationBanner(app.packageName)
        }.getOrNull()

        val iconDrawable = runCatching {
            packageManager.getActivityIcon(component)
        }.getOrElse {
            runCatching { packageManager.getApplicationIcon(app.packageName) }.getOrNull()
        }

        val bannerBmp = bannerDrawable?.toBoundedImageBitmap(maxWidth = 384, maxHeight = 216)
        val iconBmp = iconDrawable?.toBoundedImageBitmap(maxWidth = 144, maxHeight = 144)

        if (bannerBmp != null) bannerCache.put(bannerKey, bannerBmp)
        if (iconBmp != null) iconCache.put(iconKey, iconBmp)

        AppArtwork(banner = bannerBmp, icon = iconBmp)
    }

    fun launchApp(app: AppEntry): Result<Unit> = runCatching {
        val intent = packageManager.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: packageManager.getLaunchIntentForPackage(app.packageName)
            ?: Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(app.packageName, app.activityName)
                addCategory(if (app.isLeanback) Intent.CATEGORY_LEANBACK_LAUNCHER else Intent.CATEGORY_LAUNCHER)
            }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
    }

    fun launchPackage(packageName: String): Result<Unit> = runCatching {
        val intent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage(packageName)
            ?: error("No launchable activity found for $packageName")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
    }

    private fun queryActivitiesCompat(intent: Intent): List<ResolveInfo> = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }
    }.getOrDefault(emptyList())

    private fun ResolveInfo.toAppEntry(
        isLeanback: Boolean,
        settings: LauncherSettings
    ): AppEntry {
        val info = activityInfo
        val label = runCatching { loadLabel(packageManager).toString() }
            .getOrDefault(info.packageName)
            .ifBlank { info.packageName }
        val flags = info.applicationInfo?.flags ?: 0
        val isSystem = (flags and ApplicationInfo.FLAG_SYSTEM) != 0
        return AppEntry(
            packageName = info.packageName,
            activityName = info.name,
            label = label,
            isLeanback = isLeanback,
            isSystemApp = isSystem,
            isFavourite = info.packageName in settings.favouritePackages,
            isHidden = info.packageName in settings.hiddenPackages
        )
    }

    private fun Drawable.toBoundedImageBitmap(maxWidth: Int, maxHeight: Int): ImageBitmap? = runCatching {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            val bw = bitmap.width
            val bh = bitmap.height
            if (bw <= maxWidth && bh <= maxHeight) {
                return@runCatching bitmap.asImageBitmap()
            }
            val scale = minOf(maxWidth.toFloat() / bw, maxHeight.toFloat() / bh)
            val sw = (bw * scale).toInt().coerceAtLeast(1)
            val sh = (bh * scale).toInt().coerceAtLeast(1)
            return@runCatching Bitmap.createScaledBitmap(bitmap, sw, sh, true).asImageBitmap()
        }

        val iw = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(maxWidth) else maxWidth
        val ih = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(maxHeight) else maxHeight
        val bmp = Bitmap.createBitmap(iw, ih, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp.asImageBitmap()
    }.getOrNull()
}

data class AppArtwork(
    val banner: ImageBitmap?,
    val icon: ImageBitmap?
)
