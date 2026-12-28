package com.northfield.mortiseid.domain.export

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class LedgerExportRow(
    val id: String,
    val title: String,
    val walkthroughName: String,
    val species: String,
    val eraWindow: String,
    val confidencePercent: Int,
    val askPriceUsd: Double,
    val estimatedRetailUsd: Double,
    val projectedNetProfitUsd: Double,
    val notes: String,
)

object CsvSanitizer {
    private const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    private const val MAX_IMPORT_ITEMS = 500
    private val FORMULA_TRIGGERS = setOf('=', '+', '-', '@', '\t', '\r')
    private val json = Json { ignoreUnknownKeys = true }

    fun sanitizeCell(raw: String): String {
        val cleaned = raw.replace('\u0000', ' ')
        val trimmedLeading = cleaned.trimStart()
        val firstNonSpace = trimmedLeading.firstOrNull()
        val neutralized = if (firstNonSpace != null && firstNonSpace in FORMULA_TRIGGERS) {
            "'$cleaned"
        } else {
            cleaned
        }
        val needsQuotes = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportLedgerCsv(rows: List<LedgerExportRow>): String {
        val header = listOf(
            "id",
            "title",
            "walkthrough",
            "species",
            "era_window",
            "confidence_pct",
            "ask_usd",
            "retail_usd",
            "net_profit_usd",
            "notes",
        ).joinToString(",")
        val body = rows.joinToString("\n") { row ->
            listOf(
                sanitizeCell(row.id),
                sanitizeCell(row.title),
                sanitizeCell(row.walkthroughName),
                sanitizeCell(row.species),
                sanitizeCell(row.eraWindow),
                row.confidencePercent.toString(),
                "%.2f".format(row.askPriceUsd),
                "%.2f".format(row.estimatedRetailUsd),
                "%.2f".format(row.projectedNetProfitUsd),
                sanitizeCell(row.notes),
            ).joinToString(",")
        }
        return if (body.isEmpty()) header else "$header\n$body"
    }

    fun parseBoundedBackupJson(rawJson: String): Result<List<LedgerExportRow>> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 2 MB safety limit."))
        }
        return runCatching {
            val parsed = json.decodeFromString<List<LedgerExportRow>>(rawJson)
            require(parsed.size <= MAX_IMPORT_ITEMS) {
                "Import exceeds maximum $MAX_IMPORT_ITEMS records."
            }
            parsed
        }
    }
}
