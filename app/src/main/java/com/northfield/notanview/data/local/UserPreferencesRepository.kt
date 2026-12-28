package com.northfield.notanview.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private val dataStores = ConcurrentHashMap<String, DataStore<Preferences>>()

private fun getStudioDataStore(context: Context): DataStore<Preferences> {
    val file = context.applicationContext.filesDir.resolve("datastore/notanview_studio_prefs.preferences_pb")
    return dataStores.getOrPut(file.absolutePath) {
        PreferenceDataStoreFactory.create(produceFile = { file })
    }
}

data class StudioPreferences(
    val sunlightBoost: Boolean = false,
    val dynamicColor: Boolean = false,
    val volumeShutterEnabled: Boolean = true,
    val customSteps: Int = 7,
    val debugProPreview: Boolean = false,
    val lastLightPercent: Int = 0,
    val lastShadowPercent: Int = 0,
    val lastModeName: String = "NOTAN_2",
)

class UserPreferencesRepository(context: Context) {
    private val dataStore = getStudioDataStore(context)

    private object Keys {
        val SUNLIGHT_BOOST = booleanPreferencesKey("sunlight_boost")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val VOLUME_SHUTTER = booleanPreferencesKey("volume_shutter")
        val CUSTOM_STEPS = intPreferencesKey("custom_steps")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_LIGHT_PCT = intPreferencesKey("last_light_pct")
        val LAST_SHADOW_PCT = intPreferencesKey("last_shadow_pct")
        val LAST_MODE_NAME = stringPreferencesKey("last_mode_name")
    }

    val preferencesFlow: Flow<StudioPreferences> =
        dataStore.data
            .map { prefs ->
                StudioPreferences(
                    sunlightBoost = prefs[Keys.SUNLIGHT_BOOST] ?: false,
                    dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                    volumeShutterEnabled = prefs[Keys.VOLUME_SHUTTER] ?: true,
                    customSteps = (prefs[Keys.CUSTOM_STEPS] ?: 7).coerceIn(2, 12),
                    debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                    lastLightPercent = prefs[Keys.LAST_LIGHT_PCT] ?: 0,
                    lastShadowPercent = prefs[Keys.LAST_SHADOW_PCT] ?: 0,
                    lastModeName = prefs[Keys.LAST_MODE_NAME] ?: "NOTAN_2",
                )
            }
            .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): StudioPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setSunlightBoost(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.SUNLIGHT_BOOST] = enabled }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setVolumeShutterEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.VOLUME_SHUTTER] = enabled }
        }
    }

    suspend fun setCustomSteps(steps: Int) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.CUSTOM_STEPS] = steps.coerceIn(2, 12) }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updateLatestStudyMetrics(lightPct: Int, shadowPct: Int, modeName: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[Keys.LAST_LIGHT_PCT] = lightPct
                it[Keys.LAST_SHADOW_PCT] = shadowPct
                it[Keys.LAST_MODE_NAME] = modeName
            }
        }
    }
}
