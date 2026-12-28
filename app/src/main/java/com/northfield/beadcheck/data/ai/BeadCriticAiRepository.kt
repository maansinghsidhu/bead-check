package com.northfield.beadcheck.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.beadcheck.domain.engine.DefectCatalog
import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.model.AiBeadCritique
import com.northfield.beadcheck.domain.model.WeldSetupInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.min

class BeadCriticAiRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Serializable
    private data class GeminiCritiquePayload(
        val defectTitle: String = "Weld Bead Analysis",
        val severity: String = "Moderate",
        val summary: String = "",
        val voltageDeltaVolts: Float = 0f,
        val wireSpeedDeltaIpm: Int = 0,
        val travelSpeedAdvice: String = "Maintain steady travel speed",
        val gasFlowCfh: Int = 25,
        val techniqueFix: String = "",
    )

    suspend fun analyzeBeadPhoto(
        imageUri: Uri?,
        setupInput: WeldSetupInput,
    ): AiBeadCritique = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext DefectCatalog.buildOfflineFallbackCritique(setupInput)
        }

        val bitmap = imageUri?.let { loadScaledBitmap(it) }
        val params = WeldParameterEngine.calculate(setupInput)

        val prompt = buildString {
            appendLine("You are an AWS CWI certified welding inspector.")
            appendLine("Inspect this weld bead and setup context:")
            appendLine("Process: ${setupInput.process.name}, Material: ${setupInput.material.name},")
            appendLine(
                "Thickness: ${setupInput.thickness.imperialLabel}, Joint: ${setupInput.jointType.name},",
            )
            appendLine(
                "Position: ${setupInput.position.name}, Target: ${params.targetAmps}A, " +
                    "${params.targetVolts}V, ${params.wireFeedIpm} IPM, ${params.gasCfh} CFH.",
            )
            appendLine("Diagnose defects (toe undercut, wormhole porosity, cold lap, burn-through, spatter, HAZ discoloration).")
            appendLine("Respond ONLY with valid JSON matching keys:")
            appendLine(
                """{"defectTitle":"","severity":"Low|Moderate|High","summary":"",""" +
                    """"voltageDeltaVolts":0.0,"wireSpeedDeltaIpm":0,"travelSpeedAdvice":"","gasFlowCfh":25,"techniqueFix":""}""",
            )
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName = "gemini-2.5-flash")
            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
            val cleaned = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = json.decodeFromString(GeminiCritiquePayload.serializer(), cleaned)
            AiBeadCritique(
                id = "ai_${System.currentTimeMillis()}",
                defectTitle = parsed.defectTitle.ifBlank { "AI Weld Bead Diagnosis" },
                severity = parsed.severity.ifBlank { "Moderate" },
                summary = parsed.summary.ifBlank { "Inspect toe wetting and travel consistency." },
                voltageDeltaVolts = parsed.voltageDeltaVolts.coerceIn(-4f, 4f),
                wireSpeedDeltaIpm = parsed.wireSpeedDeltaIpm.coerceIn(-80, 80),
                travelSpeedAdvice = parsed.travelSpeedAdvice.ifBlank { "Hold steady travel speed" },
                gasFlowCfh = parsed.gasFlowCfh.coerceIn(0, 50),
                techniqueFix = parsed.techniqueFix.ifBlank { "Adjust arc length and clean base metal." },
                isOfflinePreview = false,
                timestampMs = System.currentTimeMillis(),
            )
        }.getOrElse {
            DefectCatalog.buildOfflineFallbackCritique(setupInput)
        }
    }

    private fun loadScaledBitmap(uri: Uri): Bitmap? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            if (bytes.isEmpty() || bytes.size > 12_000_000) return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            val maxDim = maxOf(opts.outWidth, opts.outHeight).coerceAtLeast(1)
            val sample = (maxDim / 1024).coerceAtLeast(1)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = min(sample, 8) }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
        }.getOrNull()
    }
}
