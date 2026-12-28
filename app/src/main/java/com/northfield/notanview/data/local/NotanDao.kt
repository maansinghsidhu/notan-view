package com.northfield.notanview.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotanDao {
    @Query("SELECT * FROM value_studies ORDER BY createdAtEpochMs DESC")
    fun observeStudies(): Flow<List<ValueStudyEntity>>

    @Query("SELECT * FROM value_studies ORDER BY createdAtEpochMs DESC")
    suspend fun getAllStudies(): List<ValueStudyEntity>

    @Query("SELECT * FROM value_studies ORDER BY createdAtEpochMs DESC LIMIT 1")
    suspend fun getLatestStudy(): ValueStudyEntity?

    @Upsert
    suspend fun upsertStudy(study: ValueStudyEntity)

    @Upsert
    suspend fun upsertStudies(studies: List<ValueStudyEntity>)

    @Query("UPDATE value_studies SET critiqueJson = :critiqueJson WHERE id = :id")
    suspend fun updateCritique(id: String, critiqueJson: String)

    @Query("DELETE FROM value_studies WHERE id = :id")
    suspend fun deleteStudyById(id: String)

    @Query("SELECT * FROM pigment_cards ORDER BY createdAtEpochMs DESC")
    fun observePigmentCards(): Flow<List<PigmentCardEntity>>

    @Query("SELECT * FROM pigment_cards ORDER BY createdAtEpochMs DESC")
    suspend fun getAllPigmentCards(): List<PigmentCardEntity>

    @Upsert
    suspend fun upsertPigmentCard(card: PigmentCardEntity)

    @Upsert
    suspend fun upsertPigmentCards(cards: List<PigmentCardEntity>)

    @Query("DELETE FROM pigment_cards WHERE id = :id")
    suspend fun deletePigmentCardById(id: String)

    @Query("SELECT * FROM composition_presets ORDER BY name ASC")
    fun observePresets(): Flow<List<CompositionPresetEntity>>

    @Upsert
    suspend fun upsertPreset(preset: CompositionPresetEntity)
}
