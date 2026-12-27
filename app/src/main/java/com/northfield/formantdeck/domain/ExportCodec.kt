package com.northfield.formantdeck.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AnkiDeckBundle(
    val formatVersion: Int = 1,
    val app: String = "FormantDeck",
    val exportedAtMs: Long,
    val pairs: List<MinimalPair>,
)

data class DrillCsvRow(
    val pairId: String,
    val languageFamily: String,
    val contrast: String,
    val ipaA: String,
    val ipaB: String,
    val attempts: Int,
    val correct: Int,
    val accuracyPercent: Int,
    val streak: Int,
)

object ExportCodec {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_ITEMS = 500

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val formulaTriggerChars = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val trimmedLeading = raw.trimStart(' ')
        val neutralized = if (trimmedLeading.isNotEmpty() && trimmedLeading[0] in formulaTriggerChars) {
            "'$raw"
        } else {
            raw
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportDrillCsv(rows: List<DrillCsvRow>): String {
        val header = listOf(
            "pair_id",
            "language_family",
            "contrast",
            "ipa_a",
            "ipa_b",
            "attempts",
            "correct",
            "accuracy_pct",
            "streak",
        ).joinToString(",")
        val body = rows.joinToString("\n") { row ->
            listOf(
                sanitizeCsvCell(row.pairId),
                sanitizeCsvCell(row.languageFamily),
                sanitizeCsvCell(row.contrast),
                sanitizeCsvCell(row.ipaA),
                sanitizeCsvCell(row.ipaB),
                row.attempts.toString(),
                row.correct.toString(),
                row.accuracyPercent.toString(),
                row.streak.toString(),
            ).joinToString(",")
        }
        return if (body.isEmpty()) header else "$header\n$body"
    }

    fun exportAnkiJson(pairs: List<MinimalPair>, exportedAtMs: Long): String {
        val bounded = pairs.take(MAX_IMPORT_ITEMS)
        return json.encodeToString(
            AnkiDeckBundle(
                exportedAtMs = exportedAtMs,
                pairs = bounded,
            ),
        )
    }

    fun importAnkiJson(rawJson: String): Result<List<MinimalPair>> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 2 MB limit"))
        }
        return runCatching {
            val bundle = json.decodeFromString<AnkiDeckBundle>(rawJson)
            require(bundle.pairs.size <= MAX_IMPORT_ITEMS) {
                "Import exceeds maximum $MAX_IMPORT_ITEMS minimal pairs"
            }
            bundle.pairs.map { pair ->
                pair.copy(
                    id = pair.id.take(64).trim(),
                    languageFamily = pair.languageFamily.take(40).trim(),
                    contrastLabel = pair.contrastLabel.take(80).trim(),
                    wordA = pair.wordA.take(64).trim(),
                    wordB = pair.wordB.take(64).trim(),
                )
            }
        }
    }
}
