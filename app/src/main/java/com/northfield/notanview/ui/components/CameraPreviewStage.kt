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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    DisposableEffect(liveCameraRequested, hasCameraPermission, previewViewRef, lifecycleOwner) {
        val previewView = previewViewRef
        if (!liveCameraRequested || !hasCameraPermission || previewView == null) {
            boundProvider?.unbindAll()
            return@DisposableEffect onDispose {}
        }
        val ctx = previewView.context
        val providerFuture = ProcessCameraProvider.getInstance(ctx)
        var disposed = false
        providerFuture.addListener(
            {
                if (disposed) return@addListener
                runCatching {
                    val cameraProvider: ProcessCameraProvider = providerFuture.get()
                    boundProvider = cameraProvider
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
        onDispose {
            disposed = true
            boundProvider?.unbindAll()
        }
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
                    PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        previewViewRef = this
                    }
                },
                update = { view -> previewViewRef = view },
            )
        } else {
            previewViewRef = null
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
