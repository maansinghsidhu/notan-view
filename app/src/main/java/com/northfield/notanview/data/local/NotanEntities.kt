package com.northfield.notanview.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "value_studies")
data class ValueStudyEntity(
    @PrimaryKey val id: String,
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
    val originalPath: String,
    val valueMapPath: String,
    val critiqueJson: String? = null,
    val createdAtEpochMs: Long,
)

@Entity(tableName = "pigment_cards")
data class PigmentCardEntity(
    @PrimaryKey val id: String,
    val spotTitle: String,
    val medium: String,
    val mixFormula: String,
    val paperNotes: String,
    val valueRangeTag: String,
    val createdAtEpochMs: Long,
)

@Entity(tableName = "composition_presets")
data class CompositionPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val modeName: String,
    val thresholdPercent: Int,
    val reticleName: String,
    val cropName: String,
    val spiralRotationSteps: Int,
    val spiralMirrored: Boolean,
)
