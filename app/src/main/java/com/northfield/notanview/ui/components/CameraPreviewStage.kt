package com.northfield.notanview.ui.components

import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.notanview.domain.ValueStudyProcessor
import java.util.concurrent.Executors

@Composable
fun CameraPreviewStage(
    processedBitmap: Bitmap?,
    liveCameraRequested: Boolean,
    hasCameraPermission: Boolean,
    onCameraAvailableChanged: (Boolean) -> Unit,
    onCameraFramePixels: (IntArray, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0E100E)),
    ) {
        if (liveCameraRequested && hasCameraPermission) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener(
                        {
                            runCatching {
                                val cameraProvider = providerFuture.get()
                                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                                if (!cameraProvider.hasCamera(selector)) {
                                    onCameraAvailableChanged(false)
                                    return@addListener
                                }
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { imageAnalysis ->
                                        imageAnalysis.setAnalyzer(analysisExecutor) { proxy ->
                                            val plane = proxy.planes.firstOrNull()
                                            if (plane != null) {
                                                val buffer = plane.buffer
                                                val bytes = ByteArray(buffer.remaining())
                                                buffer.get(bytes)
                                                val (argb, dims) = ValueStudyProcessor.yuvLumaToArgb(
                                                    yPlane = bytes,
                                                    width = proxy.width,
                                                    height = proxy.height,
                                                    rowStride = plane.rowStride,
                                                    pixelStride = plane.pixelStride,
                                                    sampleStep = 4,
                                                )
                                                onCameraFramePixels(argb, dims.first, dims.second)
                                            }
                                            proxy.close()
                                        }
                                    }
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                                onCameraAvailableChanged(true)
                            }.onFailure {
                                onCameraAvailableChanged(false)
                            }
                        },
                        ContextCompat.getMainExecutor(ctx),
                    )
                    previewView
                },
            )
        }

        if (processedBitmap != null) {
            Image(
                bitmap = processedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
