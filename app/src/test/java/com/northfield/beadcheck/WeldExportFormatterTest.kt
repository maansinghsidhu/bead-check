package com.northfield.beadcheck

import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.export.WeldExportFormatter
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.SavedRecipeBackup
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeldExportFormatterTest {

    @Test
    fun `sanitizeCsvCell neutralizes formula injection prefixes`() {
        assertEquals("\"'=cmd|' /C calc'!A0\"", WeldExportFormatter.sanitizeCsvCell("=cmd|' /C calc'!A0"))
        assertEquals("\"'+1+1\"", WeldExportFormatter.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-10V\"", WeldExportFormatter.sanitizeCsvCell("-10V"))
        assertEquals("\"'@SUM(A1:A2)\"", WeldExportFormatter.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'\tbad\"", WeldExportFormatter.sanitizeCsvCell("\tbad"))
        assertEquals("\"'\\rbad\"".replace("\\r", "\r"), WeldExportFormatter.sanitizeCsvCell("\rbad"))
        assertEquals("\"' =cmd\"", WeldExportFormatter.sanitizeCsvCell(" =cmd"))
        assertEquals("\"1/8 Fillet\"", WeldExportFormatter.sanitizeCsvCell("1/8 Fillet"))
    }

    @Test
    fun `csv export escapes recipe title and preserves metrics`() {
        val input = WeldSetupInput()
        val params = WeldParameterEngine.calculate(input)
        val csv = WeldExportFormatter.formatSetupCsv("=SUM(1,2)", input, params)
        assertTrue(csv.contains("\"'=SUM(1,2)\""))
        assertTrue(csv.contains("\"GMAW\""))
    }

    @Test
    fun `json backup round trip works and rejects oversized payloads`() {
        val sample = listOf(
            SavedRecipeBackup(
                id = "rec_1",
                title = "Shop Bumper",
                process = WeldProcess.GMAW,
                material = BaseMaterial.MILD_STEEL,
                thickness = PlateThickness.IN_1_8,
                jointType = JointType.FILLET,
                position = WeldPosition.FLAT,
                stickRod = StickRodSpec.E7018,
                voltageTrimVolts = 0.5f,
                wireOrAmpTrimPct = 0f,
                travelSpeed = TravelSpeed.NOMINAL,
                targetAmps = 165,
                targetVolts = 20.3,
                wireFeedIpm = 365,
                gasCfh = 28,
                createdAtMs = 1700000000000L,
            ),
        )
        val encoded = WeldExportFormatter.exportRecipesJson(sample)
        val decoded = WeldExportFormatter.parseRecipesJson(encoded.encodeToByteArray())
        assertTrue(decoded.isSuccess)
        assertEquals("Shop Bumper", decoded.getOrThrow().first().title)

        val oversized = ByteArray(WeldExportFormatter.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        assertTrue(WeldExportFormatter.parseRecipesJson(oversized).isFailure)
    }
}
