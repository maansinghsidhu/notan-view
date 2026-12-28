package com.northfield.notanview.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.OutputStream

object StudyExporter {
    const val MAX_BACKUP_BYTES = 1_048_576
    const val MAX_BACKUP_RECORDS = 500

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val first = raw.trimStart().firstOrNull()
        val safe = if (isFormulaPrefix(first)) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun isFormulaPrefix(ch: Char?): Boolean =
        ch == '=' || ch == '+' || ch == '-' || ch == '@' || ch == '\t' || ch == '\r'

    fun buildStudiesCsv(studies: List<StudyBackupItem>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "id,title,mode,threshold_percent,step_count,reticle,crop," +
                "light_pct,midtone_pct,shadow_pct,contrast_score,created_epoch_ms",
        )
        for (item in studies) {
            sb.append(sanitizeCsvCell(item.id)).append(',')
            sb.append(sanitizeCsvCell(item.title)).append(',')
            sb.append(sanitizeCsvCell(item.modeName)).append(',')
            sb.append(item.thresholdPercent).append(',')
            sb.append(item.stepCount).append(',')
            sb.append(sanitizeCsvCell(item.reticleName)).append(',')
            sb.append(sanitizeCsvCell(item.cropName)).append(',')
            sb.append(item.lightPercent).append(',')
            sb.append(item.midtonePercent).append(',')
            sb.append(item.shadowPercent).append(',')
            sb.append(item.contrastScore).append(',')
            sb.append(item.createdAtEpochMs).appendLine()
        }
        return sb.toString()
    }

    fun decodeCritique(jsonStr: String?): NotanCritique? {
        if (jsonStr.isNullOrBlank()) return null
        return runCatching { json.decodeFromString<NotanCritique>(jsonStr) }.getOrNull()
    }

    fun encodeBackupJson(bundle: StudyBackupBundle): String = json.encodeToString(bundle)

    fun decodeBackupJson(rawBytes: ByteArray): Result<StudyBackupBundle> {
        if (rawBytes.size > MAX_BACKUP_BYTES) {
            return Result.failure(IllegalArgumentException("Backup file exceeds 1 MB safety limit"))
        }
        return runCatching {
            val bundle = json.decodeFromString<StudyBackupBundle>(rawBytes.decodeToString())
            require(
                bundle.studies.size <= MAX_BACKUP_RECORDS &&
                    bundle.pigments.size <= MAX_BACKUP_RECORDS,
            ) {
                "Backup exceeds 500 record import limit"
            }
            bundle
        }
    }

    fun createComparisonSheetBitmap(
        original: Bitmap,
        valueMap: Bitmap,
        title: String,
        modeLabel: String,
        metrics: ValueDistributionMetrics,
    ): Bitmap {
        val panelW = 540
        val panelH = 720
        val padding = 32
        val headerH = 96
        val footerH = 88
        val totalW = padding * 3 + panelW * 2
        val totalH = headerH + panelH + footerH

        val sheet = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.parseColor("#F2F0EC"))

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151815")
            textSize = 32f
            isFakeBoldText = true
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#434942")
            textSize = 22f
        }
        val summaryLine =
            "$modeLabel  |  Light ${metrics.lightMassPercent}%  " +
                "Mid ${metrics.midtoneMassPercent}%  Shadow ${metrics.shadowMassPercent}%"
        canvas.drawText(title.take(40), padding.toFloat(), 48f, titlePaint)
        canvas.drawText(summaryLine, padding.toFloat(), 80f, metaPaint)

        val leftRect = Rect(padding, headerH, padding + panelW, headerH + panelH)
        val rightRect = Rect(padding * 2 + panelW, headerH, padding * 2 + panelW * 2, headerH + panelH)
        canvas.drawBitmap(original, null, leftRect, null)
        canvas.drawBitmap(valueMap, null, rightRect, null)

        val borderPaint = Paint().apply {
            color = Color.parseColor("#2D5A4C")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(leftRect, borderPaint)
        canvas.drawRect(rightRect, borderPaint)

        canvas.drawText(
            "NotanView Plein-Air Value Study  |  Focal Contrast Score: ${metrics.focalContrastScore}/100",
            padding.toFloat(),
            (headerH + panelH + 52).toFloat(),
            metaPaint,
        )
        return sheet
    }

    fun writeFieldStudyPdf(
        outputStream: OutputStream,
        original: Bitmap,
        valueMap: Bitmap,
        title: String,
        modeLabel: String,
        metrics: ValueDistributionMetrics,
        pigmentFormula: String?,
        critique: NotanCritique?,
    ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#F2F0EC") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151815")
            textSize = 20f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D332D")
            textSize = 11f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D5A4C")
            textSize = 12f
            isFakeBoldText = true
        }

        val pdfMeta =
            "Mode: $modeLabel  |  Light ${metrics.lightMassPercent}%  " +
                "Mid ${metrics.midtoneMassPercent}%  Shadow ${metrics.shadowMassPercent}%  |  " +
                "Contrast ${metrics.focalContrastScore}/100"
        canvas.drawText("NotanView Field Study Sheet — ${title.take(36)}", 32f, 44f, headingPaint)
        canvas.drawText(pdfMeta, 32f, 66f, bodyPaint)

        val leftRect = Rect(32, 86, 286, 420)
        val rightRect = Rect(309, 86, 563, 420)
        canvas.drawBitmap(original, null, leftRect, null)
        canvas.drawBitmap(valueMap, null, rightRect, null)

        var y = 452f
        canvas.drawText("Pigment Palette Notes", 32f, y, accentPaint)
        y += 18f
        canvas.drawText((pigmentFormula ?: "No linked pigment mix recorded").take(84), 32f, y, bodyPaint)
        y += 28f

        if (critique != null) {
            canvas.drawText("Value-Mass & Composition Critique", 32f, y, accentPaint)
            y += 18f
            val lines = listOf(
                "Focal: ${critique.focalAssessment}",
                "Notan Balance: ${critique.lightShadowBalance}",
                "Pigment Mix: ${critique.pigmentRecipe}",
                "Next Adjustment: ${critique.suggestedAdjustment}",
            )
            for (line in lines) {
                for (chunk in wrapText(line, 86)) {
                    canvas.drawText(chunk, 32f, y, bodyPaint)
                    y += 15f
                }
                y += 6f
            }
        }

        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        val current = StringBuilder()
        for (word in words) {
            if (current.length + word.length + 1 > maxChars && current.isNotEmpty()) {
                lines += current.toString()
                current.clear()
            }
            if (current.isNotEmpty()) current.append(' ')
            current.append(word)
        }
        if (current.isNotEmpty()) lines += current.toString()
        return lines
    }
}
