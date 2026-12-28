package com.northfield.notanview.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.notanview.domain.NotanCritique
import com.northfield.notanview.domain.ValueDistributionMetrics
import com.northfield.notanview.domain.ValueMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class AiCritiqueRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun evaluateStudy(
        valueMapBitmap: Bitmap,
        mode: ValueMode,
        metrics: ValueDistributionMetrics,
    ): NotanCritique = withContext(Dispatchers.IO) {
        val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
        if (!firebaseReady) {
            return@withContext buildOfflineCritique(mode, metrics)
        }

        runCatching {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val prompt =
                """
                You are a plein-air painting master critiquing a tonal value study.
                Mode: ${mode.name}
                Light mass: ${metrics.lightMassPercent}%, Midtone: ${metrics.midtoneMassPercent}%,
                Shadow: ${metrics.shadowMassPercent}%, Focal contrast: ${metrics.focalContrastScore}/100.
                Respond strictly as compact JSON with keys:
                focalAssessment, lightShadowBalance, pigmentRecipe, suggestedAdjustment.
                Keep each value concise (1-2 sentences) and recommend a limited-palette pigment mix
                (e.g. French Ultramarine + Burnt Sienna + Yellow Ochre).
                """.trimIndent()

            val response = model.generateContent(
                content {
                    image(valueMapBitmap)
                    text(prompt)
                },
            )
            val rawText = response.text.orEmpty()
            val cleaned = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val normalized = cleaned.replace("\"isLiveGemini\":false", "\"isLiveGemini\":true")
            val parsed = json.decodeFromString<NotanCritique>(normalized)
            parsed.copy(isLiveGemini = true)
        }.getOrElse {
            buildOfflineCritique(mode, metrics)
        }
    }

    fun buildOfflineCritique(
        mode: ValueMode,
        metrics: ValueDistributionMetrics,
    ): NotanCritique {
        val balanceNote = when {
            metrics.lightMassPercent in 30..65 && metrics.shadowMassPercent in 20..55 ->
                "Strong asymmetric notan grouping " +
                    "(${metrics.lightMassPercent}% light vs ${metrics.shadowMassPercent}% shadow) " +
                    "anchors the silhouette cleanly."
            metrics.lightMassPercent > 70 ->
                "High-key light dominance (${metrics.lightMassPercent}%). " +
                    "Group cast shadows into one connected dark shape to prevent washed-out planes."
            else ->
                "Low-key shadow dominance (${metrics.shadowMassPercent}%). " +
                    "Reserve crisp paper/highlight shapes near the primary focal edge."
        }

        val focalNote = if (metrics.focalContrastScore >= 60) {
            "Crisp focal contrast (${metrics.focalContrastScore}/100) " +
                "separates foreground silhouette from atmospheric midtones."
        } else {
            "Moderate value separation (${metrics.focalContrastScore}/100); " +
                "darken the core shadow anchor before mixing midtones."
        }

        val recipe = when (mode) {
            ValueMode.NOTAN_2, ValueMode.MUNSELL_3 ->
                "French Ultramarine (55%) + Burnt Sienna (45%) for deep neutral darks; " +
                    "Raw Sienna + Titanium White for sunlit planes."
            ValueMode.RED_ISOLATOR ->
                "Alizarin Crimson + Viridian (neutral darks) paired with " +
                    "Cadmium Yellow Pale + Yellow Ochre for warm highlights."
            else ->
                "Ultramarine Blue + Burnt Umber shadow mix, " +
                    "Yellow Ochre + Cobalt Blue midtones, Titanium White + Naples Yellow lights."
        }

        val nextStep =
            "Sweep threshold +/- 8% in ${mode.name.lowercase()} " +
                "to verify shadow shapes stay linked before blocking in color."

        return NotanCritique(
            focalAssessment = focalNote,
            lightShadowBalance = balanceNote,
            pigmentRecipe = recipe,
            suggestedAdjustment = nextStep,
            isLiveGemini = false,
        )
    }
}
