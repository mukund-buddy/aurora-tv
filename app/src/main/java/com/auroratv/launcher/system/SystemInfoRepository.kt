package com.auroratv.launcher.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.tv.TvContract
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.WindowManager
import com.auroratv.launcher.BuildConfig
import com.auroratv.launcher.model.BatteryInfo
import com.auroratv.launcher.model.CpuInfo
import com.auroratv.launcher.model.DisplayInfo
import com.auroratv.launcher.model.NetworkInfo
import com.auroratv.launcher.model.RamInfo
import com.auroratv.launcher.model.StorageInfo
import com.auroratv.launcher.model.SystemSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads genuine Android platform metrics only.
 * Never fabricates system-wide CPU usage or unsupported hardware sensors.
 */
class SystemInfoRepository(private val context: Context) {

    suspend fun snapshot(): SystemSnapshot = withContext(Dispatchers.IO) {
        SystemSnapshot(
            deviceModel = Build.MODEL.orEmpty().ifBlank { "Android TV" },
            manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            apiLevel = Build.VERSION.SDK_INT,
            ram = readRam(),
            storage = readStorage(),
            network = readNetwork(),
            battery = readBattery(),
            cpu = readCpu(),
            display = readDisplay(),
            isLiveTvSupported = checkLiveTvSupport(),
            launcherVersion = BuildConfig.VERSION_NAME
        )
    }

    private fun readRam(): RamInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        return RamInfo(
            totalBytes = info.totalMem,
            availableBytes = info.availMem,
            isLowMemory = info.lowMemory
        )
    }

    private fun readStorage(): StorageInfo = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        StorageInfo(
            totalBytes = stat.totalBytes,
            availableBytes = stat.availableBytes
        )
    }.getOrDefault(StorageInfo(totalBytes = 0L, availableBytes = 0L))

    @Suppress("DEPRECATION")
    private fun readNetwork(): NetworkInfo {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkInfo(false, "Offline", null, null)
        val active = cm.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val connected = caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

        if (!connected) {
            return NetworkInfo(false, "Offline", null, null)
        }

        val isEthernet = caps!!.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val transport = when {
            isEthernet -> "Ethernet"
            isWifi -> "Wi-Fi"
            else -> "Connected"
        }

        var ssid: String? = null
        var signalLevel: Int? = null
        var rssiDbm: Int? = null
        var linkSpeedMbps: Int? = null
        var frequencyMhz: Int? = null
        if (isWifi) {
            runCatching {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val wifiInfo = wm?.connectionInfo
                if (wifiInfo != null) {
                    val rawSsid = wifiInfo.ssid?.trim('"')
                    // Android masks SSID as "<unknown ssid>" when location permission is absent
                    if (!rawSsid.isNullOrBlank() && rawSsid != "<unknown ssid>") {
                        ssid = rawSsid
                    }
                    rssiDbm = wifiInfo.rssi
                    signalLevel = WifiManager.calculateSignalLevel(wifiInfo.rssi, 5).coerceIn(0, 4)
                    if (wifiInfo.linkSpeed > 0) linkSpeedMbps = wifiInfo.linkSpeed
                    if (wifiInfo.frequency > 0) frequencyMhz = wifiInfo.frequency
                }
            }
        }

        var ipv4: String? = null
        var gateway: String? = null
        var dns: List<String> = emptyList()
        runCatching {
            val lp = active?.let { cm.getLinkProperties(it) }
            if (lp != null) {
                ipv4 = lp.linkAddresses
                    .mapNotNull { it.address as? java.net.Inet4Address }
                    .firstOrNull { !it.isLoopbackAddress }
                    ?.hostAddress
                gateway = lp.routes
                    .firstOrNull { it.isDefaultRoute && it.gateway is java.net.Inet4Address }
                    ?.gateway
                    ?.hostAddress
                dns = lp.dnsServers
                    .mapNotNull { it.hostAddress }
                    .take(3)
            }
        }

        return NetworkInfo(
            isConnected = true,
            transportLabel = transport,
            wifiSsid = ssid,
            signalLevel = signalLevel,
            rssiDbm = rssiDbm,
            linkSpeedMbps = linkSpeedMbps,
            frequencyMhz = frequencyMhz,
            ipv4Address = ipv4,
            gatewayAddress = gateway,
            dnsServers = dns
        )
    }

    private fun readBattery(): BatteryInfo = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return@runCatching BatteryInfo(isSupported = false)
        val present = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false)
        if (!present) {
            return@runCatching BatteryInfo(isSupported = false)
        }
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        if (level < 0 || scale <= 0) {
            return@runCatching BatteryInfo(isSupported = false)
        }
        // Mains-powered Android TV boards (e.g. SPPL/Kodak) often expose a dummy battery driver
        // reporting impossible voltage (<1000 mV, e.g. 4 mV) alongside a hardcoded percentage.
        if (voltageMv in 0..999) {
            return@runCatching BatteryInfo(isSupported = false)
        }
        val percent = ((level * 100f) / scale).toInt().coerceIn(0, 100)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        BatteryInfo(isSupported = true, percent = percent, isCharging = charging)
    }.getOrDefault(BatteryInfo(isSupported = false))

    private fun readCpu(): CpuInfo {
        val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "unknown" }
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val hw = Build.HARDWARE.orEmpty().ifBlank { Build.BOARD.orEmpty() }.ifBlank { "SoC" }
        return CpuInfo(abi = primaryAbi, coreCount = cores, hardware = hw)
    }

    @Suppress("DEPRECATION")
    private fun readDisplay(): DisplayInfo {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val dm = context.resources.displayMetrics
        val (width, height) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
            val bounds = wm.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val size = android.graphics.Point()
            wm?.defaultDisplay?.getRealSize(size)
            if (size.x > 0 && size.y > 0) size.x to size.y else dm.widthPixels to dm.heightPixels
        }

        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { wm?.defaultDisplay }.getOrNull()
        } else {
            wm?.defaultDisplay
        }

        val refreshHz = display?.refreshRate ?: 60f
        val supportsHdr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching { display?.hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true }
                .getOrDefault(false)
        } else {
            false
        }

        return DisplayInfo(
            widthPx = width,
            heightPx = height,
            densityDpi = dm.densityDpi,
            refreshRateHz = refreshHz,
            supportsHdr = supportsHdr
        )
    }

    fun checkLiveTvSupport(): Boolean {
        val pm = context.packageManager
        val hasFeature = pm.hasSystemFeature(PackageManager.FEATURE_LIVE_TV)
        if (hasFeature) return true
        val viewIntent = Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI)
        return runCatching {
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(viewIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(viewIntent, 0)
            }
            resolved.isNotEmpty()
        }.getOrDefault(false)
    }

    fun openLiveTv(): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openSystemSettings(): Result<Unit> = launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun openHomeChooserSettings(): Result<Unit> = runCatching {
        val homeIntent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (homeIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(homeIntent)
        } else {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openWifiSettings(): Result<Unit> = launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))

    fun openDisplaySettings(): Result<Unit> = launchSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS))

    fun openAppInfo(packageName: String): Result<Unit> = launchSafe(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
    )

    private fun launchSafe(intent: Intent): Result<Unit> = runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "—"
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) {
                String.format("%.1f GB", gb)
            } else {
                val mb = bytes / (1024.0 * 1024.0)
                String.format("%.0f MB", mb)
            }
        }
    }
}
