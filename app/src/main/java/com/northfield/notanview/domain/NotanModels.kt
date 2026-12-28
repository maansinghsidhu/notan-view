package com.northfield.notanview.domain

import kotlinx.serialization.Serializable

enum class ValueMode(val stepCount: Int, val isProOnly: Boolean = false) {
    NOTAN_2(2, false),
    MUNSELL_3(3, false),
    MUNSELL_5(5, false),
    MUNSELL_9(9, false),
    RED_ISOLATOR(0, false),
    GREEN_ISOLATOR(0, false),
    CUSTOM_STEPS(7, true),
}

enum class ReticleType {
    NONE,
    RULE_OF_THIRDS,
    GOLDEN_SPIRAL,
    BAROQUE_DIAGONAL,
    SINISTER_DIAGONAL,
}

enum class AspectCrop(val widthRatio: Float, val heightRatio: Float) {
    FULL(0f, 0f),
    A_SERIES_1_1414(1.414f, 1f),
    PORTRAIT_4_5(4f, 5f),
    CINEMA_16_9(16f, 9f),
    SQUARE_1_1(1f, 1f),
}

enum class FieldScenePreset {
    COASTAL_HEADLAND,
    ALPINE_BARN,
    OLIVE_TERRACE,
}

data class ValueDistributionMetrics(
    val lightMassPercent: Int,
    val midtoneMassPercent: Int,
    val shadowMassPercent: Int,
    val focalContrastScore: Int,
    val meanLuminancePercent: Int,
)

data class NormalizedPoint(val x: Float, val y: Float)

data class NormalizedLine(
    val start: NormalizedPoint,
    val end: NormalizedPoint,
    val isPrimary: Boolean = true,
)

data class SpiralArc(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val startAngleDegrees: Float,
    val sweepAngleDegrees: Float,
)

data class CompositionGeometry(
    val lines: List<NormalizedLine>,
    val focalPoints: List<NormalizedPoint>,
    val spiralArcs: List<SpiralArc>,
)

@Serializable
data class NotanCritique(
    val focalAssessment: String,
    val lightShadowBalance: String,
    val pigmentRecipe: String,
    val suggestedAdjustment: String,
    val isLiveGemini: Boolean,
)

@Serializable
data class StudyBackupBundle(
    val version: Int = 1,
    val studies: List<StudyBackupItem> = emptyList(),
    val pigments: List<PigmentBackupItem> = emptyList(),
)

@Serializable
data class StudyBackupItem(
    val id: String,
    val title: String,
    val modeName: String,
    val thresholdPercent: Int,
    val stepCount: Int,
    val reticleName: String,
    val cropName: String,
    val lightPercent: Int,
    val midtonePercent: Int,
    val shadowPercent: Int,
    val contrastScore: Int,
    val critiqueJson: String? = null,
    val createdAtEpochMs: Long,
)

@Serializable
data class PigmentBackupItem(
    val id: String,
    val spotTitle: String,
    val medium: String,
    val mixFormula: String,
    val paperNotes: String,
    val valueRangeTag: String,
    val createdAtEpochMs: Long,
)
