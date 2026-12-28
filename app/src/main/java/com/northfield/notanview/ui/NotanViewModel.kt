package com.northfield.notanview.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.notanview.NotanViewApp
import com.northfield.notanview.data.billing.BillingUiState
import com.northfield.notanview.data.billing.ProPlan
import com.northfield.notanview.data.local.PigmentCardEntity
import com.northfield.notanview.data.local.StudioPreferences
import com.northfield.notanview.data.local.ValueStudyEntity
import com.northfield.notanview.data.sync.CloudAuthState
import com.northfield.notanview.domain.AspectCrop
import com.northfield.notanview.domain.FieldScenePreset
import com.northfield.notanview.domain.NotanCritique
import com.northfield.notanview.domain.PigmentBackupItem
import com.northfield.notanview.domain.ProceduralFieldScene
import com.northfield.notanview.domain.ReticleType
import com.northfield.notanview.domain.StudyBackupBundle
import com.northfield.notanview.domain.StudyBackupItem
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
    private val json = Json { ignoreUnknownKeys = true }

    private var currentSourceBitmap: Bitmap = ProceduralFieldScene.renderSceneBitmap(FieldScenePreset.COASTAL_HEADLAND)

    private val mutableUiState = MutableStateFlow(
        NotanUiState(
            mode = ValueMode.entries.getOrElse(savedStateHandle[KEY_MODE] ?: 0) { ValueMode.NOTAN_2 },
            thresholdPercent = savedStateHandle[KEY_THRESHOLD] ?: 48,
            reticle = ReticleType.entries.getOrElse(savedStateHandle[KEY_RETICLE] ?: 2) { ReticleType.GOLDEN_SPIRAL },
            spiralRotationSteps = savedStateHandle[KEY_SPIRAL_ROT] ?: 0,
            spiralMirrored = savedStateHandle[KEY_SPIRAL_MIRROR] ?: false,
            crop = AspectCrop.entries.getOrElse(savedStateHandle[KEY_CROP] ?: 0) { AspectCrop.FULL },
            scenePreset = FieldScenePreset.entries.getOrElse(savedStateHandle[KEY_SCENE] ?: 0) { FieldScenePreset.COASTAL_HEADLAND },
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

    fun applyLaunchMode(mode: ValueMode) {
        selectValueMode(mode)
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

    fun selectReticle(reticle: ReticleType) {
        savedStateHandle[KEY_RETICLE] = reticle.ordinal
        mutableUiState.update { it.copy(reticle = reticle) }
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
        val next = FieldScenePreset.entries[(mutableUiState.value.scenePreset.ordinal + 1) % FieldScenePreset.entries.size]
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
        mutableUiState.update {
            it.copy(processedBitmap = outBmp, metrics = result.metrics)
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        mutableUiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        mutableUiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun captureCurrentStudy(customTitle: String? = null) {
        val snapshot = mutableUiState.value
        val src = currentSourceBitmap
        viewModelScope.launch(Dispatchers.IO) {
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
            FileOutputStream(origFile).use { src.compress(Bitmap.CompressFormat.PNG, 95, it) }
            FileOutputStream(valFile).use { processed.compress(Bitmap.CompressFormat.PNG, 95, it) }

            val title = customTitle?.takeIf { it.isNotBlank() }
                ?: "${snapshot.scenePreset.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }} · ${snapshot.mode.name}"

            val entity = ValueStudyEntity(
                id = id,
                title = title,
                modeName = snapshot.mode.name,
                thresholdPercent = snapshot.thresholdPercent,
                stepCount = if (snapshot.mode == ValueMode.CUSTOM_STEPS) snapshot.preferences.customSteps else snapshot.mode.stepCount,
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
            prefsRepo.updateLatestStudyMetrics(metrics.lightMassPercent, metrics.shadowMassPercent, snapshot.mode.name)
            runCatching { NotanQuickStudyWidget().updateAll(getApplication()) }
            mutableUiState.update {
                it.copy(transientBanner = "${entity.title} (${metrics.lightMassPercent}% Light)")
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
            withContext(Dispatchers.IO) {
                dao.updateCritique(study.id, encoded)
            }
            mutableUiState.update { it.copy(isAiEvaluating = false) }
        }
    }

    fun decodeCritique(jsonStr: String?): NotanCritique? {
        if (jsonStr.isNullOrBlank()) return null
        return runCatching { json.decodeFromString<NotanCritique>(jsonStr) }.getOrNull()
    }

    fun addPigmentCard(
        spotTitle: String,
        medium: String,
        mixFormula: String,
        paperNotes: String,
    ) {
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
            mutableUiState.update { it.copy(transientBanner = cleanSpot) }
        }
    }

    fun deletePigmentCard(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deletePigmentCardById(id)
        }
    }

    fun exportStudyPng(study: ValueStudyEntity): File? = null // Handled async via exportStudyPngAsync

    fun exportComparisonPng(study: ValueStudyEntity, onReady: (Uri, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val orig = BitmapFactory.decodeFile(study.originalPath) ?: currentSourceBitmap
            val valBmp = BitmapFactory.decodeFile(study.valueMapPath) ?: currentSourceBitmap
            val metrics = ValueDistributionMetrics(
                study.lightPercent,
                study.midtonePercent,
                study.shadowPercent,
                study.contrastScore,
                study.lightPercent,
            )
            val sheet = StudyExporter.createComparisonSheetBitmap(orig, valBmp, study.title, study.modeName, metrics)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "notanview_study_${study.id.take(8)}.png"
            val outFile = File(exportDir, fileName)
            FileOutputStream(outFile).use { sheet.compress(Bitmap.CompressFormat.PNG, 96, it) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            mutableUiState.update {
                it.copy(
                    lastExportedUri = uri,
                    lastExportedFileName = fileName,
                    transientBanner = fileName,
                )
            }
            withContext(Dispatchers.Main) { onReady(uri, fileName) }
        }
    }

    fun exportFieldStudyPdf(study: ValueStudyEntity, onReady: (Uri, String) -> Unit) {
        if (!mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val orig = BitmapFactory.decodeFile(study.originalPath) ?: currentSourceBitmap
            val valBmp = BitmapFactory.decodeFile(study.valueMapPath) ?: currentSourceBitmap
            val metrics = ValueDistributionMetrics(
                study.lightPercent,
                study.midtonePercent,
                study.shadowPercent,
                study.contrastScore,
                study.lightPercent,
            )
            val latestPigment = mutableUiState.value.pigmentCards.firstOrNull()?.let { "${it.spotTitle}: ${it.mixFormula}" }
            val critique = decodeCritique(study.critiqueJson)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "notanview_sheet_${study.id.take(8)}.pdf"
            val outFile = File(exportDir, fileName)
            FileOutputStream(outFile).use { stream ->
                StudyExporter.writeFieldStudyPdf(
                    outputStream = stream,
                    original = orig,
                    valueMap = valBmp,
                    title = study.title,
                    modeLabel = study.modeName,
                    metrics = metrics,
                    pigmentFormula = latestPigment,
                    critique = critique,
                )
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            mutableUiState.update {
                it.copy(
                    lastExportedUri = uri,
                    lastExportedFileName = fileName,
                    transientBanner = fileName,
                )
            }
            withContext(Dispatchers.Main) { onReady(uri, fileName) }
        }
    }

    fun exportStudiesCsv(onReady: (Uri, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val items = dao.getAllStudies().map { s ->
                StudyBackupItem(
                    id = s.id,
                    title = s.title,
                    modeName = s.modeName,
                    thresholdPercent = s.thresholdPercent,
                    stepCount = s.stepCount,
                    reticleName = s.reticleName,
                    cropName = s.cropName,
                    lightPercent = s.lightPercent,
                    midtonePercent = s.midtonePercent,
                    shadowPercent = s.shadowPercent,
                    contrastScore = s.contrastScore,
                    critiqueJson = s.critiqueJson,
                    createdAtEpochMs = s.createdAtEpochMs,
                )
            }
            val csv = StudyExporter.buildStudiesCsv(items)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "notanview_studies.csv"
            val outFile = File(exportDir, fileName)
            outFile.writeText(csv, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            mutableUiState.update {
                it.copy(lastExportedUri = uri, lastExportedFileName = fileName, transientBanner = fileName)
            }
            withContext(Dispatchers.Main) { onReady(uri, fileName) }
        }
    }

    fun exportJsonBackup(onReady: (Uri, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val studies = dao.getAllStudies().map { s ->
                StudyBackupItem(
                    id = s.id,
                    title = s.title,
                    modeName = s.modeName,
                    thresholdPercent = s.thresholdPercent,
                    stepCount = s.stepCount,
                    reticleName = s.reticleName,
                    cropName = s.cropName,
                    lightPercent = s.lightPercent,
                    midtonePercent = s.midtonePercent,
                    shadowPercent = s.shadowPercent,
                    contrastScore = s.contrastScore,
                    critiqueJson = s.critiqueJson,
                    createdAtEpochMs = s.createdAtEpochMs,
                )
            }
            val pigments = dao.getAllPigmentCards().map { p ->
                PigmentBackupItem(
                    id = p.id,
                    spotTitle = p.spotTitle,
                    medium = p.medium,
                    mixFormula = p.mixFormula,
                    paperNotes = p.paperNotes,
                    valueRangeTag = p.valueRangeTag,
                    createdAtEpochMs = p.createdAtEpochMs,
                )
            }
            val jsonText = StudyExporter.encodeBackupJson(StudyBackupBundle(studies = studies, pigments = pigments))
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "notanview_backup.json"
            val outFile = File(exportDir, fileName)
            outFile.writeText(jsonText, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            mutableUiState.update {
                it.copy(lastExportedUri = uri, lastExportedFileName = fileName, transientBanner = fileName)
            }
            withContext(Dispatchers.Main) { onReady(uri, fileName) }
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
            }.getOrElse { ByteArray(0) }
            val parsed = StudyExporter.decodeBackupJson(bytes)
            parsed.onSuccess { bundle ->
                val studiesDir = File(context.filesDir, "studies").apply { mkdirs() }
                val fallbackOrig = File(studiesDir, "imported_placeholder.png")
                if (!fallbackOrig.exists()) {
                    FileOutputStream(fallbackOrig).use { currentSourceBitmap.compress(Bitmap.CompressFormat.PNG, 90, it) }
                }
                val studyEntities = bundle.studies.map { item ->
                    ValueStudyEntity(
                        id = item.id,
                        title = item.title,
                        modeName = item.modeName,
                        thresholdPercent = item.thresholdPercent,
                        stepCount = item.stepCount,
                        reticleName = item.reticleName,
                        cropName = item.cropName,
                        lightPercent = item.lightPercent,
                        midtonePercent = item.midtonePercent,
                        shadowPercent = item.shadowPercent,
                        contrastScore = item.contrastScore,
                        originalPath = fallbackOrig.absolutePath,
                        valueMapPath = fallbackOrig.absolutePath,
                        critiqueJson = item.critiqueJson,
                        createdAtEpochMs = item.createdAtEpochMs,
                    )
                }
                val pigmentEntities = bundle.pigments.map { p ->
                    PigmentCardEntity(
                        id = p.id,
                        spotTitle = p.spotTitle,
                        medium = p.medium,
                        mixFormula = p.mixFormula,
                        paperNotes = p.paperNotes,
                        valueRangeTag = p.valueRangeTag,
                        createdAtEpochMs = p.createdAtEpochMs,
                    )
                }
                dao.upsertStudies(studyEntities)
                dao.upsertPigmentCards(pigmentEntities)
                mutableUiState.update { it.copy(transientBanner = "Imported ${studyEntities.size} studies") }
            }.onFailure { err ->
                mutableUiState.update { it.copy(transientBanner = err.message ?: "Import failed") }
            }
        }
    }

    fun setSunlightBoost(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSunlightBoost(enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setVolumeShutterEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setVolumeShutterEnabled(enabled) }
    }

    fun setCustomSteps(steps: Int) {
        viewModelScope.launch { prefsRepo.setCustomSteps(steps) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDebugProPreview(enabled)
            billingManager.setDebugProPreview(enabled)
        }
    }

    fun purchasePlan(activity: Activity, plan: ProPlan) {
        billingManager.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = cloudSyncRepo.signInWithGoogle(activity)
            res.onFailure { err ->
                mutableUiState.update { it.copy(transientBanner = err.message) }
            }
        }
    }

    fun signOutGoogle() {
        cloudSyncRepo.signOut()
    }

    fun syncSketchbookNow() {
        if (!mutableUiState.value.billing.hasProAccess) {
            mutableUiState.update { it.copy(activeSheet = ActiveSheet.PRO_UPGRADE) }
            return
        }
        viewModelScope.launch {
            val studies = withContext(Dispatchers.IO) { dao.getAllStudies() }
            val pigments = withContext(Dispatchers.IO) { dao.getAllPigmentCards() }
            val res = cloudSyncRepo.syncAll(studies, pigments, mutableUiState.value.preferences)
            res.onSuccess { (s, p) ->
                mutableUiState.update { it.copy(transientBanner = "Synced $s studies & $p pigments") }
            }.onFailure { err ->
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
        context.startActivity(Intent.createChooser(shareIntent, context.getString(com.northfield.notanview.R.string.app_name)))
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
            mutableUiState.update {
                it.copy(processedBitmap = outBmp, metrics = metrics)
            }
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
    }
}
