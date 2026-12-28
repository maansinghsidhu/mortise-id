package com.northfield.mortiseid.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.mortiseid.domain.engine.FurnitureDatingEngine
import com.northfield.mortiseid.domain.model.InspectionEvidence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiMacroInspectionResult(
    val suspectedEra: String,
    val woodSpeciesGuess: String,
    val joineryObservation: String,
    val workshopOrigin: String,
    val hardwareVerdict: String,
    val confidenceNotes: String,
    val isLiveGemini: Boolean = false,
)

class JoineryAiRepository(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun inspectMacroPhoto(
        evidence: InspectionEvidence,
        photoUri: Uri?,
        userHint: String,
    ): AiMacroInspectionResult = withContext(Dispatchers.IO) {
        val bitmap = photoUri?.let(::decodeBoundedBitmap)
        val hasFirebase = FirebaseApp.getApps(context).isNotEmpty()
        if (!hasFirebase) {
            return@withContext deterministicPreview(evidence, userHint, isLive = false)
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")

            val prompt = buildString {
                appendLine(
                    "You are an expert antique furniture conservator analyzing macro " +
                        "joinery, saw marks, wood grain, and maker stamps.",
                )
                appendLine(
                    "Return ONLY valid JSON with exact keys: suspectedEra, woodSpeciesGuess, " +
                        "joineryObservation, workshopOrigin, hardwareVerdict, confidenceNotes.",
                )
                appendLine(
                    "Wizard evidence baseline: dovetail=${evidence.dovetail}, " +
                        "saw=${evidence.sawMark}, veneer=${evidence.veneer}, " +
                        "hardware=${evidence.hardwareScrew}, species=${evidence.species}.",
                )
                if (userHint.isNotBlank()) {
                    appendLine("Inspector note: ${userHint.take(280)}")
                }
            }

            val response = model.generateContent(
                content {
                    if (bitmap != null) {
                        image(bitmap)
                    }
                    text(prompt)
                },
            )
            val raw = response.text?.trim().orEmpty()
            val cleaned = raw.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val parsed = json.decodeFromString<AiMacroInspectionResult>(cleaned)
            parsed.copy(isLiveGemini = true)
        }.getOrElse {
            deterministicPreview(evidence, userHint, isLive = false)
        }
    }

    fun deterministicPreview(
        evidence: InspectionEvidence,
        userHint: String,
        isLive: Boolean = false,
    ): AiMacroInspectionResult {
        val verdict = FurnitureDatingEngine.evaluate(evidence)
        val hintSummary = if (userHint.isNotBlank()) " Note checked: ${userHint.take(90)}." else ""
        return AiMacroInspectionResult(
            suspectedEra = "${verdict.eraStartYear}-${verdict.eraEndYear} (${verdict.eraLabel})",
            woodSpeciesGuess = evidence.species.name.replace('_', ' ').lowercase()
                .replaceFirstChar { it.uppercase() },
            joineryObservation = verdict.primaryTells.firstOrNull() ?: "Uniform structural joinery signature.",
            workshopOrigin = if (verdict.midYear < 1860) {
                "Regional bench-made cabinet shop (Eastern US / British trade)"
            } else if (verdict.midYear < 1920) {
                "Midwest / Grand Rapids mechanized factory production"
            } else {
                "Mid-century studio or Scandinavian export workshop"
            },
            hardwareVerdict = verdict.redFlags.firstOrNull()
                ?: "Fastener & pull silhouette aligns with ${verdict.eraStartYear}-${verdict.eraEndYear} hardware.",
            confidenceNotes = "Offline structural baseline (${verdict.confidencePercent}% convergence).$hintSummary",
            isLiveGemini = isLive,
        )
    }

    private fun decodeBoundedBitmap(uri: Uri): Bitmap? = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes()
        } ?: return null
        if (bytes.isEmpty() || bytes.size > 12 * 1024 * 1024) return null
        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }.getOrNull()
}
