package com.auroratv.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.auroratv.launcher.launcher.AuroraApp
import com.auroratv.launcher.launcher.AuroraViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AuroraViewModel by viewModels()
    private var pendingWallpaperForLightSlot = false

    private val customWallpaperPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.saveCustomWallpaperUri(uri.toString(), forLightSlot = pendingWallpaperForLightSlot)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveTvMode()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                viewModel.handleBackPressed()
            }
        })

        setContent {
            AuroraApp(
                viewModel = viewModel,
                onPickCustomWallpaper = { forLightSlot ->
                    pendingWallpaperForLightSlot = forLightSlot
                    runCatching {
                        customWallpaperPicker.launch(arrayOf("image/*"))
                    }.onFailure {
                        viewModel.showMessage("No file picker on this TV — push images via ADB (see README)")
                    }
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveTvMode()
        viewModel.refreshSystemNow()
    }

    private fun enableImmersiveTvMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
