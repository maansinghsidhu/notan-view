package com.northfield.notanview.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.notanview.NotanViewApp
import com.northfield.notanview.R
import com.northfield.notanview.data.billing.BillingUiState
import com.northfield.notanview.data.billing.ProPlan
import com.northfield.notanview.data.local.PigmentCardEntity
import com.northfield.notanview.data.local.StudioPreferences
import com.northfield.notanview.data.local.StudyArchiveGateway
import com.northfield.notanview.data.local.ValueStudyEntity
import com.northfield.notanview.data.sync.CloudAuthState
import com.northfield.notanview.domain.AspectCrop
import com.northfield.notanview.domain.FieldScenePreset
import com.northfield.notanview.domain.ProceduralFieldScene
import com.northfield.notanview.domain.ReticleType
import com.northfield.notanview.domain.StudyExporter
import com.northfield.notanview.domain.ValueDistributionMetrics
import com.northfield.notanview.domain.ValueMode
import com.northfield.notanview.domain.ValueStudyProcessor
import com.northfield.notanview.widget.NotanQuickStudyWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class ActiveSheet {
    NONE,
    STUDIES,
    PIGMENTS,
    PRO_UPGRADE,
    SETTINGS,
}

data class NotanUiState(
    val mode: ValueMode = ValueMode.NOTAN_2,
    val thresholdPercent: Int = 48,
    val reticle: ReticleType = ReticleType.GOLDEN_SPIRAL,
    val spiralRotationSteps: Int = 0,
    val spiralMirrored: Boolean = false,
    val crop: AspectCrop = AspectCrop.FULL,
    val scenePreset: FieldScenePreset = FieldScenePreset.COASTAL_HEADLAND,
    val isLiveCameraActive: Boolean = false,
    val hasImportedPhoto: Boolean = false,
    val processedBitmap: Bitmap? = null,
    val metrics: ValueDistributionMetrics = ValueDistributionMetrics(48, 20, 32, 74, 52),
    val preferences: StudioPreferences = StudioPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val studies: List<ValueStudyEntity> = emptyList(),
    val pigmentCards: List<PigmentCardEntity> = emptyList(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val selectedCritiqueStudyId: String? = null,
    val isAiEvaluating: Boolean = false,
    val transientBanner: String? = null,
    val lastExportedUri: Uri? = null,
    val lastExportedFileName: String? = null,
)

class NotanViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val container = (application as NotanViewApp).container
    private val dao = container.dao
    private val prefsRepo = container.preferences
    private val billingManager = container.billingManager
    private val aiRepo = container.aiCritiqueRepository
    private val cloudSyncRepo = container.cloudSyncRepository
    private val archiveGateway = StudyArchiveGateway(application)
    private val json = Json { ignoreUnknownKeys = true }

    private val initialScenePreset = FieldScenePreset.entries.getOrElse(savedStateHandle[KEY_SCENE] ?: 0) {
        FieldScenePreset.COASTAL_HEADLAND
    }

    private var currentSourceBitmap: Bitmap =
        ProceduralFieldScene.renderSceneBitmap(initialScenePreset)

    private val mutableUiState = MutableStateFlow(
        NotanUiState(
            mode = ValueMode.entries.getOrElse(savedStateHandle[KEY_MODE] ?: 0) { ValueMode.NOTAN_2 },
            thresholdPercent = savedStateHandle[KEY_THRESHOLD] ?: 48,
            reticle = ReticleType.entries.getOrElse(savedStateHandle[KEY_RETICLE] ?: 2) {
                ReticleType.GOLDEN_SPIRAL
            },
            spiralRotationSteps = savedStateHandle[KEY_SPIRAL_ROT] ?: 0,
            spiralMirrored = savedStateHandle[KEY_SPIRAL_MIRROR] ?: false,
            crop = AspectCrop.entries.getOrElse(savedStateHandle[KEY_CROP] ?: 0) { AspectCrop.FULL },
            scenePreset = initialScenePreset,
            activeSheet = ActiveSheet.entries.getOrElse(savedStateHandle[KEY_SHEET] ?: 0) {
                ActiveSheet.NONE
            },
        ),
    )
    val uiState: StateFlow<NotanUiState> = mutableUiState.asStateFlow()

    init {
        billingManager.startConnection()
        observeDataStreams()
        reprocessCurrentBitmap()
    }

    private fun observeDataStreams() {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collectLatest { prefs ->
                billingManager.setDebugProPreview(prefs.debugProPreview)
                mutableUiState.update { it.copy(preferences = prefs) }
                reprocessCurrentBitmap()
            }
        }
        viewModelScope.launch {
            billingManager.state.collectLatest { billing ->
                mutableUiState.update { it.copy(billing = billing) }
            }
        }
        viewModelScope.launch {
            cloudSyncRepo.authState.collectLatest { auth ->
                mutableUiState.update { it.copy(cloudAuth = auth) }
            }
        }
        viewModelScope.launch {
            dao.observeStudies().collectLatest { list ->
                mutableUiState.update { it.copy(studies = list) }
            }
        }
        viewModelScope.launch {
            dao.observePigmentCards().collectLatest { cards ->
                mutableUiState.update { it.copy(pigmentCards = cards) }
            }
        }
    }

    fun selectValueMode(mode: ValueMode) {
        if (mode.isProOnly && !mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        savedStateHandle[KEY_MODE] = mode.ordinal
        mutableUiState.update { it.copy(mode = mode) }
        reprocessCurrentBitmap()
    }

    fun setThresholdPercent(percent: Int) {
        val clamped = ValueStudyProcessor.clampThreshold(percent)
        if (clamped == mutableUiState.value.thresholdPercent) return
        savedStateHandle[KEY_THRESHOLD] = clamped
        mutableUiState.update { it.copy(thresholdPercent = clamped) }
        reprocessCurrentBitmap()
    }

    fun cycleReticle() {
        val next = ReticleType.entries[(mutableUiState.value.reticle.ordinal + 1) % ReticleType.entries.size]
        savedStateHandle[KEY_RETICLE] = next.ordinal
        mutableUiState.update { it.copy(reticle = next) }
    }

    fun rotateSpiral90() {
        val next = (mutableUiState.value.spiralRotationSteps + 1) % 4
        savedStateHandle[KEY_SPIRAL_ROT] = next
        mutableUiState.update { it.copy(spiralRotationSteps = next) }
    }

    fun toggleSpiralMirror() {
        val next = !mutableUiState.value.spiralMirrored
        savedStateHandle[KEY_SPIRAL_MIRROR] = next
        mutableUiState.update { it.copy(spiralMirrored = next) }
    }

    fun cycleCrop() {
        val next = AspectCrop.entries[(mutableUiState.value.crop.ordinal + 1) % AspectCrop.entries.size]
        savedStateHandle[KEY_CROP] = next.ordinal
        mutableUiState.update { it.copy(crop = next) }
    }

    fun cycleScenePreset() {
        val entries = FieldScenePreset.entries
        val next = entries[(mutableUiState.value.scenePreset.ordinal + 1) % entries.size]
        savedStateHandle[KEY_SCENE] = next.ordinal
        mutableUiState.update {
            it.copy(scenePreset = next, hasImportedPhoto = false, isLiveCameraActive = false)
        }
        viewModelScope.launch(Dispatchers.Default) {
            currentSourceBitmap = ProceduralFieldScene.renderSceneBitmap(next)
            reprocessCurrentBitmap()
        }
    }

    fun setImportedBitmap(bitmap: Bitmap) {
        currentSourceBitmap = bitmap
        mutableUiState.update { it.copy(hasImportedPhoto = true, isLiveCameraActive = false) }
        reprocessCurrentBitmap()
    }

    fun setLiveCameraActive(active: Boolean) {
        mutableUiState.update { it.copy(isLiveCameraActive = active) }
    }

    fun updateFromCameraFrame(pixels: IntArray, width: Int, height: Int) {
        if (!mutableUiState.value.isLiveCameraActive) return
        val state = mutableUiState.value
        val result = ValueStudyProcessor.processArgbPixels(
            sourcePixels = pixels,
            width = width,
            height = height,
            mode = state.mode,
            thresholdPercent = state.thresholdPercent,
            customSteps = state.preferences.customSteps,
            sunlightBoost = state.preferences.sunlightBoost,
        )
        val srcBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
        val outBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(result.pixels, 0, width, 0, 0, width, height)
        }
        currentSourceBitmap = srcBmp
        mutableUiState.update { it.copy(processedBitmap = outBmp, metrics = result.metrics) }
    }

    fun openSheet(sheet: ActiveSheet) {
        savedStateHandle[KEY_SHEET] = sheet.ordinal
        mutableUiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        savedStateHandle[KEY_SHEET] = ActiveSheet.NONE.ordinal
        mutableUiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun captureCurrentStudy(customTitle: String? = null) {
        val snapshot = mutableUiState.value
        val src = currentSourceBitmap
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val (processed, metrics) = ValueStudyProcessor.processBitmap(
                    source = src,
                    mode = snapshot.mode,
                    thresholdPercent = snapshot.thresholdPercent,
                    customSteps = snapshot.preferences.customSteps,
                    sunlightBoost = snapshot.preferences.sunlightBoost,
                )
                val id = UUID.randomUUID().toString()
                val studiesDir = File(getApplication<Application>().filesDir, "studies").apply { mkdirs() }
                val origFile = File(studiesDir, "${id}_orig.png")
                val valFile = File(studiesDir, "${id}_val.png")
                FileOutputStream(origFile).use { src.compress(Bitmap.CompressFormat.PNG, 90, it) }
                FileOutputStream(valFile).use { processed.compress(Bitmap.CompressFormat.PNG, 90, it) }

                val sceneTitle = snapshot.scenePreset.name.lowercase()
                    .replace('_', ' ')
                    .replaceFirstChar { it.uppercase() }
                val title = customTitle?.takeIf { it.isNotBlank() }
                    ?: "$sceneTitle · ${snapshot.mode.name}"
                val stepCount = if (snapshot.mode == ValueMode.CUSTOM_STEPS) {
                    snapshot.preferences.customSteps
                } else {
                    snapshot.mode.stepCount
                }

                val entity = ValueStudyEntity(
                    id = id,
                    title = title,
                    modeName = snapshot.mode.name,
                    thresholdPercent = snapshot.thresholdPercent,
                    stepCount = stepCount,
                    reticleName = snapshot.reticle.name,
                    cropName = snapshot.crop.name,
                    lightPercent = metrics.lightMassPercent,
                    midtonePercent = metrics.midtoneMassPercent,
                    shadowPercent = metrics.shadowMassPercent,
                    contrastScore = metrics.focalContrastScore,
                    originalPath = origFile.absolutePath,
                    valueMapPath = valFile.absolutePath,
                    createdAtEpochMs = System.currentTimeMillis(),
                )
                dao.upsertStudy(entity)
                mutableUiState.update { cur ->
                    val merged = listOf(entity) + cur.studies.filterNot { it.id == entity.id }
                    cur.copy(
                        studies = merged,
                        transientBanner = "${entity.title} (${metrics.lightMassPercent}% Light)",
                    )
                }
                prefsRepo.updateLatestStudyMetrics(
                    metrics.lightMassPercent,
                    metrics.shadowMassPercent,
                    snapshot.mode.name,
                )
                runCatching { NotanQuickStudyWidget().updateAll(getApplication()) }
            }.onFailure { err ->
                mutableUiState.update {
                    it.copy(transientBanner = "ERROR: ${err.message ?: "Capture failed"}")
                }
            }
        }
    }

    fun deleteStudy(study: ValueStudyEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { File(study.originalPath).delete() }
            runCatching { File(study.valueMapPath).delete() }
            dao.deleteStudyById(study.id)
        }
    }

    fun runAiCritiqueForStudy(study: ValueStudyEntity) {
        if (!mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        viewModelScope.launch {
            mutableUiState.update { it.copy(isAiEvaluating = true, selectedCritiqueStudyId = study.id) }
            val bmp = withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(study.valueMapPath) ?: currentSourceBitmap
            }
            val mode = runCatching { ValueMode.valueOf(study.modeName) }.getOrDefault(ValueMode.MUNSELL_5)
            val metrics = ValueDistributionMetrics(
                lightMassPercent = study.lightPercent,
                midtoneMassPercent = study.midtonePercent,
                shadowMassPercent = study.shadowPercent,
                focalContrastScore = study.contrastScore,
                meanLuminancePercent = study.lightPercent,
            )
            val critique = aiRepo.evaluateStudy(bmp, mode, metrics)
            val encoded = json.encodeToString(critique)
            withContext(Dispatchers.IO) { dao.updateCritique(study.id, encoded) }
            mutableUiState.update { it.copy(isAiEvaluating = false) }
        }
    }

    fun addPigmentCard(spotTitle: String, medium: String, mixFormula: String, paperNotes: String) {
        val cleanSpot = spotTitle.trim()
        val cleanFormula = mixFormula.trim()
        if (cleanSpot.isEmpty() || cleanFormula.isEmpty()) return
        val metrics = mutableUiState.value.metrics
        val card = PigmentCardEntity(
            id = UUID.randomUUID().toString(),
            spotTitle = cleanSpot,
            medium = medium,
            mixFormula = cleanFormula,
            paperNotes = paperNotes.trim(),
            valueRangeTag = "${metrics.lightMassPercent}%L / ${metrics.shadowMassPercent}%S",
            createdAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertPigmentCard(card)
            mutableUiState.update { cur ->
                val merged = listOf(card) + cur.pigmentCards.filterNot { it.id == card.id }
                cur.copy(pigmentCards = merged, transientBanner = cleanSpot)
            }
        }
    }

    fun deletePigmentCard(id: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deletePigmentCardById(id) }
    }

    fun runArchiveExport(action: ArchiveExportAction, onReady: (Uri, String) -> Unit) {
        if (action is ArchiveExportAction.Pdf && !mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        viewModelScope.launch {
            val (uri, fileName) = when (action) {
                is ArchiveExportAction.Png ->
                    archiveGateway.exportComparisonPng(action.study, currentSourceBitmap)
                is ArchiveExportAction.Pdf -> {
                    val latestPigment = mutableUiState.value.pigmentCards.firstOrNull()
                        ?.let { "${it.spotTitle}: ${it.mixFormula}" }
                    archiveGateway.exportFieldStudyPdf(
                        study = action.study,
                        fallbackBitmap = currentSourceBitmap,
                        latestPigmentFormula = latestPigment,
                        critique = StudyExporter.decodeCritique(action.study.critiqueJson),
                    )
                }
                ArchiveExportAction.Csv -> archiveGateway.exportStudiesCsv(dao.getAllStudies())
                ArchiveExportAction.Json ->
                    archiveGateway.exportJsonBackup(dao.getAllStudies(), dao.getAllPigmentCards())
            }
            mutableUiState.update {
                it.copy(lastExportedUri = uri, lastExportedFileName = fileName, transientBanner = fileName)
            }
            onReady(uri, fileName)
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            archiveGateway.importJsonBackup(uri, currentSourceBitmap).onSuccess { (studies, pigments) ->
                withContext(Dispatchers.IO) {
                    dao.upsertStudies(studies)
                    dao.upsertPigmentCards(pigments)
                }
                mutableUiState.update { it.copy(transientBanner = "Imported ${studies.size} studies") }
            }.onFailure { err ->
                mutableUiState.update { it.copy(transientBanner = err.message ?: "Import failed") }
            }
        }
    }

    fun updatePreference(update: StudioPrefUpdate) {
        viewModelScope.launch {
            when (update) {
                is StudioPrefUpdate.Sunlight -> prefsRepo.setSunlightBoost(update.enabled)
                is StudioPrefUpdate.DynamicColor -> prefsRepo.setDynamicColor(update.enabled)
                is StudioPrefUpdate.VolumeShutter -> prefsRepo.setVolumeShutterEnabled(update.enabled)
                is StudioPrefUpdate.CustomSteps -> prefsRepo.setCustomSteps(update.steps)
                is StudioPrefUpdate.DebugPro -> {
                    prefsRepo.setDebugProPreview(update.enabled)
                    billingManager.setDebugProPreview(update.enabled)
                }
            }
        }
    }

    fun purchasePlan(activity: Activity, plan: ProPlan) = billingManager.launchPurchase(activity, plan)

    fun restorePurchases() = billingManager.restorePurchases()

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepo.signInWithGoogle(activity).onFailure { err ->
                mutableUiState.update { it.copy(transientBanner = err.message) }
            }
        }
    }

    fun signOutGoogle() = cloudSyncRepo.signOut()

    fun syncSketchbookNow() {
        if (!mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        viewModelScope.launch {
            val studies = withContext(Dispatchers.IO) { dao.getAllStudies() }
            val pigments = withContext(Dispatchers.IO) { dao.getAllPigmentCards() }
            cloudSyncRepo.syncAll(studies, pigments, mutableUiState.value.preferences)
                .onSuccess { (s, p) ->
                    mutableUiState.update { it.copy(transientBanner = "Synced $s studies & $p pigments") }
                }
                .onFailure { err ->
                    mutableUiState.update { it.copy(transientBanner = err.message) }
                }
        }
    }

    fun clearTransientBanner() {
        mutableUiState.update { it.copy(transientBanner = null) }
    }

    fun shareUri(context: Context, uri: Uri, mimeType: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            val chooser = Intent.createChooser(shareIntent, context.getString(R.string.app_name))
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    private fun reprocessCurrentBitmap() {
        val state = mutableUiState.value
        val src = currentSourceBitmap
        viewModelScope.launch(Dispatchers.Default) {
            val (outBmp, metrics) = ValueStudyProcessor.processBitmap(
                source = src,
                mode = state.mode,
                thresholdPercent = state.thresholdPercent,
                customSteps = state.preferences.customSteps,
                sunlightBoost = state.preferences.sunlightBoost,
            )
            mutableUiState.update { it.copy(processedBitmap = outBmp, metrics = metrics) }
        }
    }

    private companion object {
        const val KEY_MODE = "mode"
        const val KEY_THRESHOLD = "threshold"
        const val KEY_RETICLE = "reticle"
        const val KEY_SPIRAL_ROT = "spiral_rot"
        const val KEY_SPIRAL_MIRROR = "spiral_mirror"
        const val KEY_CROP = "crop"
        const val KEY_SCENE = "scene"
        const val KEY_SHEET = "sheet"
    }
}

sealed interface ArchiveExportAction {
    data class Png(val study: ValueStudyEntity) : ArchiveExportAction
    data class Pdf(val study: ValueStudyEntity) : ArchiveExportAction
    data object Csv : ArchiveExportAction
    data object Json : ArchiveExportAction
}

sealed interface StudioPrefUpdate {
    data class Sunlight(val enabled: Boolean) : StudioPrefUpdate
    data class DynamicColor(val enabled: Boolean) : StudioPrefUpdate
    data class VolumeShutter(val enabled: Boolean) : StudioPrefUpdate
    data class CustomSteps(val steps: Int) : StudioPrefUpdate
    data class DebugPro(val enabled: Boolean) : StudioPrefUpdate
}
