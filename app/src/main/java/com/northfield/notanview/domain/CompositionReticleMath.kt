package com.northfield.notanview.domain

import kotlin.math.min

object CompositionReticleMath {
    private const val PHI_RATIO = 0.618034f

    fun buildGeometry(
        reticleType: ReticleType,
        rotationSteps90: Int,
        mirrored: Boolean,
    ): CompositionGeometry {
        val raw = when (reticleType) {
            ReticleType.NONE -> CompositionGeometry(emptyList(), emptyList(), emptyList())
            ReticleType.RULE_OF_THIRDS -> ruleOfThirds()
            ReticleType.GOLDEN_SPIRAL -> goldenSpiral()
            ReticleType.BAROQUE_DIAGONAL -> diagonalArmature(baroque = true)
            ReticleType.SINISTER_DIAGONAL -> diagonalArmature(baroque = false)
        }
        if (reticleType == ReticleType.NONE) return raw
        val normalizedRotation = ((rotationSteps90 % 4) + 4) % 4
        return transformGeometry(raw, normalizedRotation, mirrored)
    }

    fun computeCropNormalizedRect(
        crop: AspectCrop,
        canvasWidth: Float,
        canvasHeight: Float,
    ): FloatArray {
        if (crop == AspectCrop.FULL || canvasWidth <= 0f || canvasHeight <= 0f) {
            return floatArrayOf(0f, 0f, 1f, 1f)
        }
        val targetAspect = crop.widthRatio / crop.heightRatio
        val viewAspect = canvasWidth / canvasHeight
        return if (viewAspect > targetAspect) {
            val normW = (targetAspect / viewAspect).coerceIn(0.1f, 1f)
            val marginX = (1f - normW) / 2f
            floatArrayOf(marginX, 0f, 1f - marginX, 1f)
        } else {
            val normH = (viewAspect / targetAspect).coerceIn(0.1f, 1f)
            val marginY = (1f - normH) / 2f
            floatArrayOf(0f, marginY, 1f, 1f - marginY)
        }
    }

    private fun ruleOfThirds(): CompositionGeometry {
        val lines = listOf(
            NormalizedLine(NormalizedPoint(1f / 3f, 0f), NormalizedPoint(1f / 3f, 1f)),
            NormalizedLine(NormalizedPoint(2f / 3f, 0f), NormalizedPoint(2f / 3f, 1f)),
            NormalizedLine(NormalizedPoint(0f, 1f / 3f), NormalizedPoint(1f, 1f / 3f)),
            NormalizedLine(NormalizedPoint(0f, 2f / 3f), NormalizedPoint(1f, 2f / 3f)),
        )
        val focals = listOf(
            NormalizedPoint(1f / 3f, 1f / 3f),
            NormalizedPoint(2f / 3f, 1f / 3f),
            NormalizedPoint(1f / 3f, 2f / 3f),
            NormalizedPoint(2f / 3f, 2f / 3f),
        )
        return CompositionGeometry(lines, focals, emptyList())
    }

    private fun diagonalArmature(baroque: Boolean): CompositionGeometry {
        val mainStart = if (baroque) NormalizedPoint(0f, 1f) else NormalizedPoint(0f, 0f)
        val mainEnd = if (baroque) NormalizedPoint(1f, 0f) else NormalizedPoint(1f, 1f)
        val recAStart = if (baroque) NormalizedPoint(0f, 0f) else NormalizedPoint(0f, 1f)
        val recAEnd = if (baroque) NormalizedPoint(0.5f, 0.5f) else NormalizedPoint(0.5f, 0.5f)
        val recBStart = if (baroque) NormalizedPoint(1f, 1f) else NormalizedPoint(1f, 0f)
        val recBEnd = NormalizedPoint(0.5f, 0.5f)
        val lines = listOf(
            NormalizedLine(mainStart, mainEnd, isPrimary = true),
            NormalizedLine(recAStart, recAEnd, isPrimary = false),
            NormalizedLine(recBStart, recBEnd, isPrimary = false),
            NormalizedLine(NormalizedPoint(0.382f, 0f), NormalizedPoint(0.382f, 1f), isPrimary = false),
            NormalizedLine(NormalizedPoint(0.618f, 0f), NormalizedPoint(0.618f, 1f), isPrimary = false),
        )
        val focals = listOf(
            NormalizedPoint(0.382f, if (baroque) 0.618f else 0.382f),
            NormalizedPoint(0.618f, if (baroque) 0.382f else 0.618f),
        )
        return CompositionGeometry(lines, focals, emptyList())
    }

    private fun goldenSpiral(): CompositionGeometry {
        val phiX = PHI_RATIO
        val phiY = PHI_RATIO
        val lines = listOf(
            NormalizedLine(NormalizedPoint(phiX, 0f), NormalizedPoint(phiX, 1f), isPrimary = false),
            NormalizedLine(NormalizedPoint(phiX, phiY), NormalizedPoint(1f, phiY), isPrimary = false),
        )
        val arcs = buildFibonacciSpiralArcs()
        val focal = listOf(NormalizedPoint(0.724f, 0.447f))
        return CompositionGeometry(lines, focal, arcs)
    }

    private fun buildFibonacciSpiralArcs(): List<SpiralArc> {
        // 5 nested golden quarter-arcs converging into the top-right focal eye
        val arcs = mutableListOf<SpiralArc>()
        var left = 0f
        var top = 0f
        var right = 1f
        var bottom = 1f
        val startAngles = listOf(180f, 270f, 0f, 90f, 180f)
        for (i in startAngles.indices) {
            val w = right - left
            val h = bottom - top
            val size = min(w, h)
            val arc = when (i % 4) {
                0 -> SpiralArc(left, top, left + size * 2f, top + size * 2f, startAngles[i], 90f)
                1 -> SpiralArc(right - size * 2f, top, right, top + size * 2f, startAngles[i], 90f)
                2 -> SpiralArc(right - size * 2f, bottom - size * 2f, right, bottom, startAngles[i], 90f)
                else -> SpiralArc(left, bottom - size * 2f, left + size * 2f, bottom, startAngles[i], 90f)
            }
            arcs += arc
            when (i % 4) {
                0 -> left += size * 0.618f
                1 -> top += size * 0.618f
                2 -> right -= size * 0.618f
                else -> bottom -= size * 0.618f
            }
        }
        return arcs
    }

    private fun transformGeometry(
        geometry: CompositionGeometry,
        rotationSteps90: Int,
        mirrored: Boolean,
    ): CompositionGeometry {
        fun mapPoint(p: NormalizedPoint): NormalizedPoint {
            var x = if (mirrored) 1f - p.x else p.x
            var y = p.y
            repeat(rotationSteps90) {
                val nx = 1f - y
                val ny = x
                x = nx
                y = ny
            }
            return NormalizedPoint(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
        }

        val mappedLines = geometry.lines.map { line ->
            line.copy(start = mapPoint(line.start), end = mapPoint(line.end))
        }
        val mappedFocals = geometry.focalPoints.map(::mapPoint)
        val mappedArcs = geometry.spiralArcs.map { arc ->
            val corners = listOf(
                mapPoint(NormalizedPoint(arc.left, arc.top)),
                mapPoint(NormalizedPoint(arc.right, arc.bottom)),
            )
            val l = min(corners[0].x, corners[1].x)
            val t = min(corners[0].y, corners[1].y)
            val r = kotlin.math.max(corners[0].x, corners[1].x)
            val b = kotlin.math.max(corners[0].y, corners[1].y)
            val baseAngle = if (mirrored) {
                180f - arc.startAngleDegrees - arc.sweepAngleDegrees
            } else {
                arc.startAngleDegrees
            }
            val rotAngle = (baseAngle + rotationSteps90 * 90f) % 360f
            SpiralArc(l, t, r, b, rotAngle, arc.sweepAngleDegrees)
        }
        return CompositionGeometry(mappedLines, mappedFocals, mappedArcs)
    }
}
