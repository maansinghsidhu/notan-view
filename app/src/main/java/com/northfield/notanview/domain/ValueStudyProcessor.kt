package com.northfield.notanview.domain

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.roundToInt

data class ProcessedStudyResult(
    val pixels: IntArray,
    val width: Int,
    val height: Int,
    val metrics: ValueDistributionMetrics,
)

object ValueStudyProcessor {
    private const val LUMA_MAX = 255f
    private const val MIN_THRESHOLD = 5
    private const val MAX_THRESHOLD = 95
    private const val MIN_CUSTOM_STEPS = 2
    private const val MAX_CUSTOM_STEPS = 12

    fun clampThreshold(percent: Int): Int = percent.coerceIn(MIN_THRESHOLD, MAX_THRESHOLD)

    fun clampCustomSteps(steps: Int): Int = steps.coerceIn(MIN_CUSTOM_STEPS, MAX_CUSTOM_STEPS)

    fun computeRec709Luminance(argb: Int): Int {
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return (0.2126f * r + 0.7152f * g + 0.0722f * b).roundToInt().coerceIn(0, 255)
    }

    fun processArgbPixels(
        sourcePixels: IntArray,
        width: Int,
        height: Int,
        mode: ValueMode,
        thresholdPercent: Int,
        customSteps: Int = 7,
        sunlightBoost: Boolean = false,
    ): ProcessedStudyResult {
        if (sourcePixels.isEmpty() || width <= 0 || height <= 0) {
            return ProcessedStudyResult(
                pixels = IntArray(0),
                width = width,
                height = height,
                metrics = ValueDistributionMetrics(0, 0, 100, 0, 0),
            )
        }

        val clampedThreshold = clampThreshold(thresholdPercent)
        val thresholdByte = (clampedThreshold * 255f / 100f).roundToInt().coerceIn(1, 254)
        val steps = when (mode) {
            ValueMode.NOTAN_2 -> 2
            ValueMode.MUNSELL_3 -> 3
            ValueMode.MUNSELL_5 -> 5
            ValueMode.MUNSELL_9 -> 9
            ValueMode.CUSTOM_STEPS -> clampCustomSteps(customSteps)
            ValueMode.RED_ISOLATOR, ValueMode.GREEN_ISOLATOR -> 0
        }

        val out = IntArray(sourcePixels.size)
        var lightCount = 0L
        var midCount = 0L
        var shadowCount = 0L
        var lumaSum = 0L
        var minLuma = 255
        var maxLuma = 0

        for (i in sourcePixels.indices) {
            val luma = computeRec709Luminance(sourcePixels[i])
            val boosted = if (sunlightBoost) applyContrastBoost(luma) else luma
            lumaSum += boosted
            if (boosted < minLuma) minLuma = boosted
            if (boosted > maxLuma) maxLuma = boosted

            when {
                boosted >= thresholdByte -> lightCount++
                boosted >= thresholdByte / 2 -> midCount++
                else -> shadowCount++
            }

            out[i] = mapPixelForMode(mode, boosted, thresholdByte, steps)
        }

        val total = sourcePixels.size.toDouble().coerceAtLeast(1.0)
        val lightPct = ((lightCount * 100.0) / total).roundToInt().coerceIn(0, 100)
        val shadowPct = ((shadowCount * 100.0) / total).roundToInt().coerceIn(0, 100)
        val midPct = (100 - lightPct - shadowPct).coerceIn(0, 100)
        val meanLumaPct = ((lumaSum / total) / LUMA_MAX * 100.0).roundToInt().coerceIn(0, 100)
        val dynamicRange = (maxLuma - minLuma).coerceIn(0, 255)
        val balancePenalty = abs(lightPct - 45) / 2
        val contrastScore = ((dynamicRange / 255.0 * 100.0) - balancePenalty).roundToInt().coerceIn(0, 100)

        return ProcessedStudyResult(
            pixels = out,
            width = width,
            height = height,
            metrics = ValueDistributionMetrics(
                lightMassPercent = lightPct,
                midtoneMassPercent = midPct,
                shadowMassPercent = shadowPct,
                focalContrastScore = contrastScore,
                meanLuminancePercent = meanLumaPct,
            ),
        )
    }

    fun processBitmap(
        source: Bitmap,
        mode: ValueMode,
        thresholdPercent: Int,
        customSteps: Int = 7,
        sunlightBoost: Boolean = false,
    ): Pair<Bitmap, ValueDistributionMetrics> {
        val w = source.width
        val h = source.height
        val srcPixels = IntArray(w * h)
        source.getPixels(srcPixels, 0, w, 0, 0, w, h)
        val res = processArgbPixels(
            sourcePixels = srcPixels,
            width = w,
            height = h,
            mode = mode,
            thresholdPercent = thresholdPercent,
            customSteps = customSteps,
            sunlightBoost = sunlightBoost,
        )
        val outBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        outBmp.setPixels(res.pixels, 0, w, 0, 0, w, h)
        return outBmp to res.metrics
    }

    fun yuvLumaToArgb(
        yPlane: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int,
        sampleStep: Int = 2,
    ): Pair<IntArray, Pair<Int, Int>> {
        val step = sampleStep.coerceAtLeast(1)
        val outW = (width / step).coerceAtLeast(1)
        val outH = (height / step).coerceAtLeast(1)
        val pixels = IntArray(outW * outH)
        var outIdx = 0
        for (row in 0 until outH) {
            val srcY = (row * step).coerceAtMost(height - 1)
            val rowOffset = srcY * rowStride
            for (col in 0 until outW) {
                val srcX = (col * step).coerceAtMost(width - 1)
                val idx = rowOffset + srcX * pixelStride
                val y = if (idx in yPlane.indices) yPlane[idx].toInt() and 0xFF else 0
                pixels[outIdx++] = (0xFF shl 24) or (y shl 16) or (y shl 8) or y
            }
        }
        return pixels to (outW to outH)
    }

    private fun applyContrastBoost(luma: Int): Int {
        val centered = (luma - 128) * 1.22f + 128f
        return centered.roundToInt().coerceIn(0, 255)
    }

    private fun mapPixelForMode(
        mode: ValueMode,
        luma: Int,
        thresholdByte: Int,
        steps: Int,
    ): Int = when (mode) {
        ValueMode.NOTAN_2 -> {
            val v = if (luma >= thresholdByte) 244 else 18
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        ValueMode.MUNSELL_3,
        ValueMode.MUNSELL_5,
        ValueMode.MUNSELL_9,
        ValueMode.CUSTOM_STEPS,
        -> {
            val quantized = quantizeWithPivot(luma, steps, thresholdByte)
            (0xFF shl 24) or (quantized shl 16) or (quantized shl 8) or quantized
        }
        ValueMode.RED_ISOLATOR -> {
            val r = (luma * 0.94f + 15f).roundToInt().coerceIn(0, 255)
            val g = (luma * 0.16f).roundToInt().coerceIn(0, 255)
            val b = (luma * 0.14f).roundToInt().coerceIn(0, 255)
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        ValueMode.GREEN_ISOLATOR -> {
            val r = (luma * 0.16f).roundToInt().coerceIn(0, 255)
            val g = (luma * 0.92f + 16f).roundToInt().coerceIn(0, 255)
            val b = (luma * 0.24f).roundToInt().coerceIn(0, 255)
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }

    private fun quantizeWithPivot(luma: Int, steps: Int, thresholdByte: Int): Int {
        if (steps <= 1) return luma
        // Shift luminance slightly around user threshold so dial interactively adjusts value separation
        val shift = (128 - thresholdByte) / 3
        val shifted = (luma + shift).coerceIn(0, 255)
        val bucket = ((shifted / 255f) * (steps - 1)).roundToInt().coerceIn(0, steps - 1)
        return ((bucket.toFloat() / (steps - 1).toFloat()) * 236f + 14f).roundToInt().coerceIn(14, 250)
    }
}
