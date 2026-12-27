package com.northfield.formantdeck.cloud

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.formantdeck.domain.AcousticMapper
import com.northfield.formantdeck.domain.ArticulatoryEvaluation
import com.northfield.formantdeck.domain.FormantSynthesizer
import com.northfield.formantdeck.domain.IpaVowel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class GeminiPhonemeJson(
    val accuracyScore: Int = 78,
    val estimatedF1Hz: Int = 400,
    val estimatedF2Hz: Int = 1800,
    val tongueHeightAdvice: String = "",
    val tongueBacknessAdvice: String = "",
    val lipRoundingAdvice: String = "",
    val voicingAdvice: String = "",
    val summary: String = "",
)

class PhonemeAiCoach(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun evaluateShadowingTake(
        targetVowel: IpaVowel,
        recordedPcm: ShortArray,
    ): ArticulatoryEvaluation = withContext(Dispatchers.IO) {
        val (localF1, localF2) = FormantSynthesizer.estimateFormantsFromPcm(recordedPcm)
        val localFallback = AcousticMapper.buildArticulatoryEvaluation(
            targetVowel = targetVowel,
            estimatedF1Hz = localF1,
            estimatedF2Hz = localF2,
            isCloudAi = false,
        )

        val firebaseInitialized = runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

        if (!firebaseInitialized) {
            return@withContext localFallback
        }

        return@withContext runCatching {
            val wavBytes = FormantSynthesizer.encodeWav(recordedPcm)
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    temperature = 0.2f
                    maxOutputTokens = 450
                },
            )
            val promptText = """
                You are an acoustic phonetics coach evaluating a user's shadowed pronunciation clip.
                Target IPA vowel: /${targetVowel.symbol}/ (${targetVowel.name})
                Example word: "${targetVowel.exampleWord}" (${targetVowel.exampleIpa}).
                Target F1=${targetVowel.f1Hz} Hz, F2=${targetVowel.f2Hz} Hz,
                Rounded=${targetVowel.rounded}.
                Local estimate: F1=$localF1 Hz, F2=$localF2 Hz.
                Return ONLY a valid JSON object with exact keys:
                accuracyScore (int 0..100), estimatedF1Hz (int), estimatedF2Hz (int),
                tongueHeightAdvice (string), tongueBacknessAdvice (string),
                lipRoundingAdvice (string), voicingAdvice (string), summary (string).
            """.trimIndent()

            val response = model.generateContent(
                content {
                    inlineData(bytes = wavBytes, mimeType = "audio/wav")
                    text(promptText)
                },
            )
            val raw = response.text?.trim().orEmpty()
            if (raw.isBlank()) {
                localFallback
            } else {
                val parsed = json.decodeFromString<GeminiPhonemeJson>(raw)
                ArticulatoryEvaluation(
                    accuracyScore = parsed.accuracyScore.coerceIn(1, 100),
                    estimatedF1Hz = parsed.estimatedF1Hz.coerceIn(200, 1000),
                    estimatedF2Hz = parsed.estimatedF2Hz.coerceIn(500, 2800),
                    tongueHeightAdvice = parsed.tongueHeightAdvice.ifBlank {
                        localFallback.tongueHeightAdvice
                    },
                    tongueBacknessAdvice = parsed.tongueBacknessAdvice.ifBlank {
                        localFallback.tongueBacknessAdvice
                    },
                    lipRoundingAdvice = parsed.lipRoundingAdvice.ifBlank {
                        localFallback.lipRoundingAdvice
                    },
                    voicingAdvice = parsed.voicingAdvice.ifBlank {
                        localFallback.voicingAdvice
                    },
                    summary = parsed.summary.ifBlank { localFallback.summary },
                    isCloudAi = true,
                )
            }
        }.getOrElse {
            localFallback
        }
    }
}
