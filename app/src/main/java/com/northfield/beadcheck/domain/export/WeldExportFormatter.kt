package com.northfield.beadcheck.domain.export

import com.northfield.beadcheck.domain.model.SavedRecipeBackup
import com.northfield.beadcheck.domain.model.WeldBackupBundle
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldSetupInput
import kotlinx.serialization.json.Json

object WeldExportFormatter {
    const val MAX_IMPORT_BYTES: Int = 1_048_576
    const val MAX_IMPORT_RECIPES: Int = 250

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    /**
     * Neutralizes spreadsheet CSV formula injection by prefixing cells starting with
     * '=', '+', '-', '@', '\t', or '\r' with a single quote before RFC-4180 quoting.
     */
    fun sanitizeCsvCell(raw: String): String {
        val firstNonWs = raw.trimStart()
        val hasFormulaStart = raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r', '\n')
        val hasTrimmedFormula = firstNonWs.isNotEmpty() && firstNonWs[0] in charArrayOf('=', '+', '-', '@')
        val neutralized = if (hasFormulaStart || hasTrimmedFormula) "'$raw" else raw
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun formatSetupCsv(
        title: String,
        input: WeldSetupInput,
        params: WeldParameters,
    ): String {
        val headers = listOf(
            "Recipe",
            "Process",
            "Material",
            "Thickness",
            "Joint",
            "Position",
            "Amps",
            "Volts",
            "WireIPM",
            "GasCFH",
            "ShieldingGas",
            "Polarity",
            "FillerSpec",
            "MachineDial",
        )
        val row = listOf(
            title,
            input.process.name,
            input.material.name,
            input.thickness.imperialLabel,
            input.jointType.name,
            input.position.name,
            "${params.targetAmps}",
            "%.1f".format(params.targetVolts),
            "${params.wireFeedIpm}",
            "${params.gasCfh}",
            params.shieldingGas,
            params.polarity,
            params.fillerSpec,
            params.machineDialLabel,
        )
        return buildString {
            appendLine(headers.joinToString(",") { sanitizeCsvCell(it) })
            appendLine(row.joinToString(",") { sanitizeCsvCell(it) })
        }
    }

    fun exportRecipesJson(recipes: List<SavedRecipeBackup>): String {
        val bundle = WeldBackupBundle(
            schemaVersion = 1,
            exportedAtMs = System.currentTimeMillis(),
            recipes = recipes,
        )
        return json.encodeToString(WeldBackupBundle.serializer(), bundle)
    }

    fun parseRecipesJson(bytes: ByteArray): Result<List<SavedRecipeBackup>> {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 1 MB limit or is empty"))
        }
        return runCatching {
            val decoded = json.decodeFromString(WeldBackupBundle.serializer(), bytes.decodeToString())
            require(decoded.recipes.size <= MAX_IMPORT_RECIPES) {
                "Backup exceeds maximum recipe count ($MAX_IMPORT_RECIPES)"
            }
            decoded.recipes
        }
    }
}
