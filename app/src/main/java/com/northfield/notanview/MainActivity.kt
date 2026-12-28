package com.northfield.notanview

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.northfield.notanview.domain.ValueMode
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.screens.WorkbenchScreen
import com.northfield.notanview.ui.theme.NotanViewTheme

class MainActivity : ComponentActivity() {
    private var attachedViewModel: NotanViewModel? = null

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialMode = resolveLaunchMode(intent)

        setContent {
            val vm: NotanViewModel = viewModel()
            attachedViewModel = vm
            var appliedLaunchIntent by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(initialMode, appliedLaunchIntent) {
                if (!appliedLaunchIntent && initialMode != null && savedStateHandleCheck(savedInstanceState)) {
                    vm.selectValueMode(initialMode)
                    appliedLaunchIntent = true
                }
            }

            val uiState by vm.uiState.collectAsStateWithLifecycle()

            NotanViewTheme(dynamicColor = uiState.preferences.dynamicColor) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true },
                ) {
                    WorkbenchScreen(
                        viewModel = vm,
                        activity = this@MainActivity,
                        onImportPhotoUri = { uri -> decodeSampledBitmap(uri)?.let(vm::setImportedBitmap) },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        resolveLaunchMode(intent)?.let { mode ->
            attachedViewModel?.selectValueMode(mode)
        }
    }

    private fun savedStateHandleCheck(savedInstanceState: Bundle?): Boolean = savedInstanceState == null

    override fun onResume() {
        super.onResume()
        (application as NotanViewApp).container.billingManager.onResumeReconcile()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (shouldCaptureOnKey(keyCode)) {
            attachedViewModel?.captureCurrentStudy()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun shouldCaptureOnKey(keyCode: Int): Boolean {
        val vm = attachedViewModel ?: return false
        if (!vm.uiState.value.preferences.volumeShutterEnabled) return false
        return keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
    }

    private fun resolveLaunchMode(intent: Intent?): ValueMode? = when (intent?.action) {
        ACTION_MODE_NOTAN_2 -> ValueMode.NOTAN_2
        ACTION_MODE_MUNSELL_5 -> ValueMode.MUNSELL_5
        else -> null
    }

    private fun decodeSampledBitmap(uri: Uri): Bitmap? = runCatching {
        contentResolver.openInputStream(uri)?.use { stream ->
            val bytes = stream.readBytes()
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1080 || bounds.outHeight / sample > 1440) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }
    }.getOrNull()

    companion object {
        const val ACTION_MODE_NOTAN_2 = "com.northfield.notanview.ACTION_MODE_NOTAN_2"
        const val ACTION_MODE_MUNSELL_5 = "com.northfield.notanview.ACTION_MODE_MUNSELL_5"

        fun createLaunchIntent(activityClass: Class<out Activity>, action: String): Intent =
            Intent(action).apply {
                setClassName("com.northfield.notanview", activityClass.name)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
    }
}
