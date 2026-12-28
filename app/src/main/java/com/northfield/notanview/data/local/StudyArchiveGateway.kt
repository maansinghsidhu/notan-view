package com.northfield.notanview.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.notanview.domain.NotanCritique
import com.northfield.notanview.domain.PigmentBackupItem
import com.northfield.notanview.domain.StudyBackupBundle
import com.northfield.notanview.domain.StudyBackupItem
import com.northfield.notanview.domain.StudyExporter
import com.northfield.notanview.domain.ValueDistributionMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class StudyArchiveGateway(private val context: Context) {
    suspend fun exportComparisonPng(
        study: ValueStudyEntity,
        fallbackBitmap: Bitmap,
    ): Pair<Uri, String> = withContext(Dispatchers.IO) {
        val orig = BitmapFactory.decodeFile(study.originalPath) ?: fallbackBitmap
        val valBmp = BitmapFactory.decodeFile(study.valueMapPath) ?: fallbackBitmap
        val metrics = study.toMetrics()
        val sheet = StudyExporter.createComparisonSheetBitmap(orig, valBmp, study.title, study.modeName, metrics)
        val fileName = "notanview_study_${study.id.take(8)}.png"
        val outFile = File(exportsDir(), fileName)
        FileOutputStream(outFile).use { sheet.compress(Bitmap.CompressFormat.PNG, 96, it) }
        uriFor(outFile) to fileName
    }

    suspend fun exportFieldStudyPdf(
        study: ValueStudyEntity,
        fallbackBitmap: Bitmap,
        latestPigmentFormula: String?,
        critique: NotanCritique?,
    ): Pair<Uri, String> = withContext(Dispatchers.IO) {
        val orig = BitmapFactory.decodeFile(study.originalPath) ?: fallbackBitmap
        val valBmp = BitmapFactory.decodeFile(study.valueMapPath) ?: fallbackBitmap
        val fileName = "notanview_sheet_${study.id.take(8)}.pdf"
        val outFile = File(exportsDir(), fileName)
        FileOutputStream(outFile).use { stream ->
            StudyExporter.writeFieldStudyPdf(
                outputStream = stream,
                original = orig,
                valueMap = valBmp,
                title = study.title,
                modeLabel = study.modeName,
                metrics = study.toMetrics(),
                pigmentFormula = latestPigmentFormula,
                critique = critique,
            )
        }
        uriFor(outFile) to fileName
    }

    suspend fun exportStudiesCsv(studies: List<ValueStudyEntity>): Pair<Uri, String> =
        withContext(Dispatchers.IO) {
            val csv = StudyExporter.buildStudiesCsv(studies.map { it.toBackupItem() })
            val fileName = "notanview_studies.csv"
            val outFile = File(exportsDir(), fileName)
            outFile.writeText(csv, Charsets.UTF_8)
            uriFor(outFile) to fileName
        }

    suspend fun exportJsonBackup(
        studies: List<ValueStudyEntity>,
        pigments: List<PigmentCardEntity>,
    ): Pair<Uri, String> = withContext(Dispatchers.IO) {
        val bundle = StudyBackupBundle(
            studies = studies.map { it.toBackupItem() },
            pigments = pigments.map { p ->
                PigmentBackupItem(
                    id = p.id,
                    spotTitle = p.spotTitle,
                    medium = p.medium,
                    mixFormula = p.mixFormula,
                    paperNotes = p.paperNotes,
                    valueRangeTag = p.valueRangeTag,
                    createdAtEpochMs = p.createdAtEpochMs,
                )
            },
        )
        val fileName = "notanview_backup.json"
        val outFile = File(exportsDir(), fileName)
        outFile.writeText(StudyExporter.encodeBackupJson(bundle), Charsets.UTF_8)
        uriFor(outFile) to fileName
    }

    suspend fun importJsonBackup(
        uri: Uri,
        fallbackBitmap: Bitmap,
    ): Result<Pair<List<ValueStudyEntity>, List<PigmentCardEntity>>> = withContext(Dispatchers.IO) {
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
        }.getOrElse { ByteArray(0) }
        StudyExporter.decodeBackupJson(bytes).map { bundle ->
            val studiesDir = File(context.filesDir, "studies").apply { mkdirs() }
            val fallbackOrig = File(studiesDir, "imported_placeholder.png")
            if (!fallbackOrig.exists()) {
                FileOutputStream(fallbackOrig).use { fallbackBitmap.compress(Bitmap.CompressFormat.PNG, 90, it) }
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
            studyEntities to pigmentEntities
        }
    }

    private fun exportsDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    private fun uriFor(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    private fun ValueStudyEntity.toMetrics(): ValueDistributionMetrics = ValueDistributionMetrics(
        lightMassPercent = lightPercent,
        midtoneMassPercent = midtonePercent,
        shadowMassPercent = shadowPercent,
        focalContrastScore = contrastScore,
        meanLuminancePercent = lightPercent,
    )

    private fun ValueStudyEntity.toBackupItem(): StudyBackupItem = StudyBackupItem(
        id = id,
        title = title,
        modeName = modeName,
        thresholdPercent = thresholdPercent,
        stepCount = stepCount,
        reticleName = reticleName,
        cropName = cropName,
        lightPercent = lightPercent,
        midtonePercent = midtonePercent,
        shadowPercent = shadowPercent,
        contrastScore = contrastScore,
        critiqueJson = critiqueJson,
        createdAtEpochMs = createdAtEpochMs,
    )
}
