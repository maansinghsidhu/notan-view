package com.northfield.notanview.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.notanview.R
import com.northfield.notanview.ui.theme.MonoMetricStyle
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun NotanThresholdArcCanvas(
    thresholdPercent: Int,
    onThresholdChange: (Int) -> Unit,
    sunlightBoost: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var lastDetent by remember { mutableIntStateOf(thresholdPercent / 5) }

    val trackColor = if (sunlightBoost) {
        Color.White.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }
    val activeColor = MaterialTheme.colorScheme.secondary
    val thumbFill = MaterialTheme.colorScheme.primary
    val thumbStroke = MaterialTheme.colorScheme.onPrimary
    val dialCd = stringResource(R.string.hud_threshold_label)

    fun mapOffsetToThreshold(pos: Offset, width: Float, height: Float): Int {
        // Arc center is near right edge; angle sweeps from 120 deg (top-left of arc) to 240 deg (bottom-left of arc)
        val cx = width * 0.92f
        val cy = height * 0.5f
        val dy = pos.y - cy
        val dx = pos.x - cx
        var deg = (atan2(dy, dx) * 180.0 / PI).toFloat()
        if (deg < 0f) deg += 360f
        // Map 115 deg (bottom) .. 245 deg (top) -> 5 .. 95
        val clampedDeg = deg.coerceIn(115f, 245f)
        val fraction = (245f - clampedDeg) / 130f
        return (5 + fraction * 90f).roundToInt().coerceIn(5, 95)
    }

    fun emitThreshold(nextVal: Int) {
        val detent = nextVal / 5
        if (detent != lastDetent) {
            lastDetent = detent
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onThresholdChange(nextVal)
    }

    Box(
        modifier = modifier
            .width(104.dp)
            .height(230.dp)
            .testTag("threshold_arc_dial")
            .semantics { contentDescription = dialCd }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    emitThreshold(mapOffsetToThreshold(offset, size.width.toFloat(), size.height.toFloat()))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    emitThreshold(
                        mapOffsetToThreshold(
                            change.position,
                            size.width.toFloat(),
                            size.height.toFloat(),
                        ),
                    )
                }
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.height * 0.41f
            val center = Offset(size.width * 0.92f, size.height * 0.5f)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // Outer translucent backing arc
            drawArc(
                color = Color.Black.copy(alpha = if (sunlightBoost) 0.58f else 0.36f),
                startAngle = 115f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
            )

            // Base scale track
            drawArc(
                color = trackColor,
                startAngle = 115f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )

            // Tick marks every 10%
            for (pct in 10..90 step 10) {
                val frac = (pct - 5) / 90f
                val angleDeg = 245f - frac * 130f
                val rad = angleDeg * (PI / 180.0)
                val inner = Offset(
                    x = center.x + (radius - 10.dp.toPx()) * cos(rad).toFloat(),
                    y = center.y + (radius - 10.dp.toPx()) * sin(rad).toFloat(),
                )
                val outer = Offset(
                    x = center.x + (radius + 6.dp.toPx()) * cos(rad).toFloat(),
                    y = center.y + (radius + 6.dp.toPx()) * sin(rad).toFloat(),
                )
                drawLine(
                    color = trackColor,
                    start = inner,
                    end = outer,
                    strokeWidth = if (pct == 50) 2.5.dp.toPx() else 1.2.dp.toPx(),
                )
            }

            // Active sweep from bottom (115f -> thumb)
            val fraction = (thresholdPercent - 5) / 90f
            val sweep = fraction * 130f
            drawArc(
                color = activeColor,
                startAngle = 245f - sweep,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
            )

            val thumbAngle = (245f - sweep) * (PI / 180.0)
            val thumbCenter = Offset(
                x = center.x + radius * cos(thumbAngle).toFloat(),
                y = center.y + radius * sin(thumbAngle).toFloat(),
            )
            drawCircle(
                color = thumbFill,
                radius = 12.dp.toPx(),
                center = thumbCenter,
            )
            drawCircle(
                color = thumbStroke,
                radius = 5.dp.toPx(),
                center = thumbCenter,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                )
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.hud_threshold_percent, thresholdPercent),
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("txt_threshold_value"),
            )
        }
    }
}
