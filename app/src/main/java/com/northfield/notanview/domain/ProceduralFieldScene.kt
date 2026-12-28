package com.northfield.notanview.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader

object ProceduralFieldScene {
    fun renderSceneBitmap(
        preset: FieldScenePreset,
        width: Int = 540,
        height: Int = 720,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        when (preset) {
            FieldScenePreset.COASTAL_HEADLAND -> drawCoastalHeadland(canvas, width.toFloat(), height.toFloat())
            FieldScenePreset.ALPINE_BARN -> drawAlpineBarn(canvas, width.toFloat(), height.toFloat())
            FieldScenePreset.OLIVE_TERRACE -> drawOliveTerrace(canvas, width.toFloat(), height.toFloat())
        }
        return bmp
    }

    private fun drawCoastalHeadland(canvas: Canvas, w: Float, h: Float) {
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h * 0.56f,
                0xFFE9E2D2.toInt(),
                0xFFB8C7D1.toInt(),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h * 0.56f, skyPaint)

        // Bright cumulus cloud mass
        val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFBF8F1.toInt() }
        canvas.drawCircle(w * 0.28f, h * 0.26f, w * 0.16f, cloudPaint)
        canvas.drawCircle(w * 0.42f, h * 0.23f, w * 0.20f, cloudPaint)
        canvas.drawCircle(w * 0.58f, h * 0.27f, w * 0.15f, cloudPaint)

        // Sea midtone
        val seaPaint = Paint().apply {
            shader = LinearGradient(0f, h * 0.52f, 0f, h, 0xFF476978.toInt(), 0xFF28424D.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, h * 0.52f, w, h, seaPaint)

        // Sunlit shimmer path on water
        val glintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFECE6D8.toInt() }
        canvas.drawOval(w * 0.56f, h * 0.54f, w * 0.80f, h * 0.58f, glintPaint)
        canvas.drawOval(w * 0.52f, h * 0.60f, w * 0.74f, h * 0.63f, glintPaint)

        // Strong dark headland cliff silhouette (focal shadow mass)
        val cliffPath = Path().apply {
            moveTo(0f, h * 0.44f)
            lineTo(w * 0.26f, h * 0.40f)
            lineTo(w * 0.44f, h * 0.50f)
            lineTo(w * 0.54f, h * 0.56f)
            lineTo(w * 0.36f, h)
            lineTo(0f, h)
            close()
        }
        val cliffPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1D241E.toInt() }
        canvas.drawPath(cliffPath, cliffPaint)

        // Sunlit white lighthouse / cottage on ridge
        val cottageLit = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3EFE4.toInt() }
        canvas.drawRect(w * 0.31f, h * 0.37f, w * 0.36f, h * 0.44f, cottageLit)
        val roofDark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B3C26.toInt() }
        canvas.drawRect(w * 0.305f, h * 0.355f, w * 0.365f, h * 0.375f, roofDark)
    }

    private fun drawAlpineBarn(canvas: Canvas, w: Float, h: Float) {
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h * 0.50f,
                0xFFD9E3EB.toInt(),
                0xFFF1EBDD.toInt(),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h * 0.50f, skyPaint)

        // Distant mountain ridge
        val ridgePath = Path().apply {
            moveTo(0f, h * 0.48f)
            lineTo(w * 0.25f, h * 0.28f)
            lineTo(w * 0.52f, h * 0.41f)
            lineTo(w * 0.78f, h * 0.24f)
            lineTo(w, h * 0.42f)
            lineTo(w, h * 0.60f)
            lineTo(0f, h * 0.60f)
            close()
        }
        canvas.drawPath(ridgePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6E7B85.toInt() })

        // Meadow foreground
        val meadowPaint = Paint().apply {
            shader = LinearGradient(0f, h * 0.50f, 0f, h, 0xFF9BA87B.toInt(), 0xFF53633D.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, h * 0.50f, w, h, meadowPaint)

        // Barn shadow gable vs sunlit wall
        val barnLit = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAE2D1.toInt() }
        val barnShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B241D.toInt() }
        canvas.drawRect(w * 0.34f, h * 0.48f, w * 0.56f, h * 0.66f, barnLit)
        canvas.drawRect(w * 0.56f, h * 0.48f, w * 0.72f, h * 0.66f, barnShadow)

        // Dark pine cluster on left
        val pinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A291F.toInt() }
        for (idx in 0..3) {
            val cx = w * (0.10f + idx * 0.06f)
            val topY = h * (0.34f + (idx % 2) * 0.06f)
            val tree = Path().apply {
                moveTo(cx, topY)
                lineTo(cx - w * 0.07f, h * 0.66f)
                lineTo(cx + w * 0.07f, h * 0.66f)
                close()
            }
            canvas.drawPath(tree, pinePaint)
        }
    }

    private fun drawOliveTerrace(canvas: Canvas, w: Float, h: Float) {
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h * 0.36f,
                0xFFF2EAD6.toInt(),
                0xFFDCC9A5.toInt(),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h * 0.36f, skyPaint)

        // Terraced warm limestone hill
        val hillPaint = Paint().apply {
            shader = LinearGradient(0f, h * 0.36f, w, h, 0xFFD6C29C.toInt(), 0xFF7D6B4F.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, h * 0.36f, w, h, hillPaint)

        // Stone wall shadows
        val wallShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3A3329.toInt() }
        canvas.drawRect(0f, h * 0.54f, w, h * 0.58f, wallShadow)
        canvas.drawRect(0f, h * 0.74f, w, h * 0.79f, wallShadow)

        // Olive canopies (mid-dark rhythmic masses) + cast shadows
        val canopyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4A593F.toInt() }
        val trunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF211C16.toInt() }
        val spots = listOf(0.22f to 0.45f, 0.52f to 0.48f, 0.78f to 0.43f, 0.38f to 0.67f, 0.68f to 0.69f)
        for ((nx, ny) in spots) {
            canvas.drawRect(w * nx - 6f, h * ny, w * nx + 6f, h * (ny + 0.08f), trunkPaint)
            canvas.drawOval(w * (nx - 0.11f), h * (ny - 0.06f), w * (nx + 0.11f), h * (ny + 0.05f), canopyPaint)
        }
    }
}
