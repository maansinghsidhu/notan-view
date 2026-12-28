package com.northfield.notanview.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.northfield.notanview.domain.AspectCrop
import com.northfield.notanview.domain.CompositionReticleMath
import com.northfield.notanview.domain.ReticleType

@Composable
fun CompositionReticleOverlay(
    reticle: ReticleType,
    rotationSteps90: Int,
    mirrored: Boolean,
    crop: AspectCrop,
    sunlightBoost: Boolean,
    modifier: Modifier = Modifier,
) {
    val geometry = remember(reticle, rotationSteps90, mirrored) {
        CompositionReticleMath.buildGeometry(reticle, rotationSteps90, mirrored)
    }

    val primaryStroke = if (sunlightBoost) {
        Color(0xFFFFB74D)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f)
    }
    val secondaryStroke = Color.White.copy(alpha = if (sunlightBoost) 0.80f else 0.56f)
    val focalColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier.fillMaxSize()) {
        val cropBounds = CompositionReticleMath.computeCropNormalizedRect(crop, size.width, size.height)
        val cLeft = cropBounds[0] * size.width
        val cTop = cropBounds[1] * size.height
        val cRight = cropBounds[2] * size.width
        val cBottom = cropBounds[3] * size.height
        val cWidth = (cRight - cLeft).coerceAtLeast(1f)
        val cHeight = (cBottom - cTop).coerceAtLeast(1f)

        // Draw matte crop mask outside active crop rectangle
        if (crop != AspectCrop.FULL) {
            val maskColor = Color(0xCC0D0F0D)
            if (cTop > 0f) drawRect(maskColor, Offset.Zero, Size(size.width, cTop))
            if (cBottom < size.height) drawRect(maskColor, Offset(0f, cBottom), Size(size.width, size.height - cBottom))
            if (cLeft > 0f) drawRect(maskColor, Offset(0f, cTop), Size(cLeft, cHeight))
            if (cRight < size.width) drawRect(maskColor, Offset(cRight, cTop), Size(size.width - cRight, cHeight))

            drawRect(
                color = primaryStroke,
                topLeft = Offset(cLeft, cTop),
                size = Size(cWidth, cHeight),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

        for (line in geometry.lines) {
            drawLine(
                color = if (line.isPrimary) primaryStroke else secondaryStroke,
                start = Offset(cLeft + line.start.x * cWidth, cTop + line.start.y * cHeight),
                end = Offset(cLeft + line.end.x * cWidth, cTop + line.end.y * cHeight),
                strokeWidth = if (line.isPrimary) 1.8.dp.toPx() else 1.1.dp.toPx(),
                pathEffect = if (line.isPrimary) null else dashEffect,
            )
        }

        for (arc in geometry.spiralArcs) {
            val aLeft = cLeft + arc.left * cWidth
            val aTop = cTop + arc.top * cHeight
            val aWidth = ((arc.right - arc.left) * cWidth).coerceAtLeast(2f)
            val aHeight = ((arc.bottom - arc.top) * cHeight).coerceAtLeast(2f)
            drawArc(
                color = primaryStroke,
                startAngle = arc.startAngleDegrees,
                sweepAngle = arc.sweepAngleDegrees,
                useCenter = false,
                topLeft = Offset(aLeft, aTop),
                size = Size(aWidth, aHeight),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        for (pt in geometry.focalPoints) {
            val center = Offset(cLeft + pt.x * cWidth, cTop + pt.y * cHeight)
            drawCircle(
                color = Color.Black.copy(alpha = 0.5f),
                radius = 7.dp.toPx(),
                center = center,
            )
            drawCircle(
                color = focalColor,
                radius = 4.5.dp.toPx(),
                center = center,
            )
        }
    }
}
