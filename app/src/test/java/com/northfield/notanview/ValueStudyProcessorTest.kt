package com.northfield.notanview

import com.northfield.notanview.domain.AspectCrop
import com.northfield.notanview.domain.CompositionReticleMath
import com.northfield.notanview.domain.ReticleType
import com.northfield.notanview.domain.StudyBackupBundle
import com.northfield.notanview.domain.StudyBackupItem
import com.northfield.notanview.domain.StudyExporter
import com.northfield.notanview.domain.ValueMode
import com.northfield.notanview.domain.ValueStudyProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValueStudyProcessorTest {
    @Test
    fun notan2SplitsLightAndShadowAccurately() {
        // 2 bright white pixels, 2 dark black pixels
        val pixels = intArrayOf(
            0xFFFFFFFF.toInt(),
            0xFFEBEBEB.toInt(),
            0xFF101010.toInt(),
            0xFF000000.toInt(),
        )
        val result = ValueStudyProcessor.processArgbPixels(
            sourcePixels = pixels,
            width = 2,
            height = 2,
            mode = ValueMode.NOTAN_2,
            thresholdPercent = 50,
        )
        assertEquals(50, result.metrics.lightMassPercent)
        assertEquals(50, result.metrics.shadowMassPercent)
        assertEquals(0, result.metrics.midtoneMassPercent)
        assertEquals(0xFFF4F4F4.toInt(), result.pixels[0])
        assertEquals(0xFF121212.toInt(), result.pixels[3])
    }

    @Test
    fun munsell5QuantizesIntoDiscreteGrayscaleValues() {
        val pixels = IntArray(10) { idx ->
            val v = (idx * 28).coerceIn(0, 255)
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        val result = ValueStudyProcessor.processArgbPixels(
            sourcePixels = pixels,
            width = 10,
            height = 1,
            mode = ValueMode.MUNSELL_5,
            thresholdPercent = 50,
        )
        val distinctShades = result.pixels.toSet()
        assertTrue(distinctShades.size in 2..5)
    }

    @Test
    fun thresholdClampingEnforcesBounds() {
        assertEquals(5, ValueStudyProcessor.clampThreshold(-10))
        assertEquals(95, ValueStudyProcessor.clampThreshold(140))
        assertEquals(2, ValueStudyProcessor.clampCustomSteps(1))
        assertEquals(12, ValueStudyProcessor.clampCustomSteps(25))
    }

    @Test
    fun goldenSpiralRotatesAndMirrorsCleanly() {
        val base = CompositionReticleMath.buildGeometry(ReticleType.GOLDEN_SPIRAL, 0, mirrored = false)
        val rotated = CompositionReticleMath.buildGeometry(ReticleType.GOLDEN_SPIRAL, 1, mirrored = true)
        assertEquals(5, base.spiralArcs.size)
        assertEquals(5, rotated.spiralArcs.size)
        assertTrue(base.focalPoints.first() != rotated.focalPoints.first())

        val crop = CompositionReticleMath.computeCropNormalizedRect(AspectCrop.SQUARE_1_1, 1080f, 1920f)
        assertTrue(crop[1] > 0f && crop[3] < 1f)
    }

    @Test
    fun csvSanitizerNeutralizesFormulaPrefixes() {
        assertEquals("\"'=cmd|'/C calc'!A0\"", StudyExporter.sanitizeCsvCell("=cmd|'/C calc'!A0"))
        assertEquals("\"'+123\"", StudyExporter.sanitizeCsvCell("+123"))
        assertEquals("\"'-SUM(A1)\"", StudyExporter.sanitizeCsvCell("-SUM(A1)"))
        assertEquals("\"'@malicious\"", StudyExporter.sanitizeCsvCell("@malicious"))
        assertEquals("\"Coastal Study\"", StudyExporter.sanitizeCsvCell("Coastal Study"))
    }

    @Test
    fun jsonBackupEnforcesMaxSizeAndRecordCount() {
        val oversized = ByteArray(StudyExporter.MAX_BACKUP_BYTES + 10) { 'a'.code.toByte() }
        assertTrue(StudyExporter.decodeBackupJson(oversized).isFailure)

        val validBundle = StudyBackupBundle(
            studies = listOf(
                StudyBackupItem(
                    id = "s1",
                    title = "Harbor",
                    modeName = "NOTAN_2",
                    thresholdPercent = 50,
                    stepCount = 2,
                    reticleName = "GOLDEN_SPIRAL",
                    cropName = "FULL",
                    lightPercent = 45,
                    midtonePercent = 15,
                    shadowPercent = 40,
                    contrastScore = 80,
                    createdAtEpochMs = 1700000000000L,
                ),
            ),
        )
        val encoded = StudyExporter.encodeBackupJson(validBundle).toByteArray()
        val decoded = StudyExporter.decodeBackupJson(encoded).getOrThrow()
        assertEquals(1, decoded.studies.size)
        assertEquals("Harbor", decoded.studies.first().title)
    }
}
