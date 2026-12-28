package com.northfield.beadcheck.domain.engine

import androidx.annotation.StringRes
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.AiBeadCritique
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput

enum class DefectKey {
    POROSITY,
    UNDERCUT,
    COLD_LAP,
    BURN_THROUGH,
    TUNGSTEN_INCLUSION,
    SPATTER,
}

data class DefectGuideEntry(
    val key: DefectKey,
    @StringRes val nameRes: Int,
    @StringRes val summaryRes: Int,
    val suggestedVoltageDelta: Float,
    val suggestedWireDeltaIpm: Int,
    val rootCauses: List<String>,
    val correctiveSteps: List<String>,
)

object DefectCatalog {
    val entries: List<DefectGuideEntry> = listOf(
        DefectGuideEntry(
            key = DefectKey.POROSITY,
            nameRes = R.string.defect_porosity_name,
            summaryRes = R.string.defect_porosity_summary,
            suggestedVoltageDelta = 0f,
            suggestedWireDeltaIpm = 0,
            rootCauses = listOf(
                "Shielding gas flow too low (<15 CFH) or draft blowing gas away",
                "Mill scale, oil, moisture, or paint on joint surface",
                "Excessive nozzle stand-off (>3/4 in) or spatter-clogged gas cup",
            ),
            correctiveSteps = listOf(
                "Set gas flow to 25–30 CFH and clear nozzle spatter",
                "Grind base metal bright 1 in back from weld toes",
                "Shorten stick-out to 3/8–1/2 in and block shop fan drafts",
            ),
        ),
        DefectGuideEntry(
            key = DefectKey.UNDERCUT,
            nameRes = R.string.defect_undercut_name,
            summaryRes = R.string.defect_undercut_summary,
            suggestedVoltageDelta = -1.4f,
            suggestedWireDeltaIpm = -15,
            rootCauses = listOf(
                "Arc voltage too high or excessive amperage melting plate toes",
                "Travel speed too fast for molten pool to fill outer edge",
                "Steep work angle concentrating heat on vertical leg",
            ),
            correctiveSteps = listOf(
                "Drop Voltage trim -1.0 to -1.5 V",
                "Pause slightly at bead toes during weave",
                "Slow travel speed ~15% and aim 45° into fillet root",
            ),
        ),
        DefectGuideEntry(
            key = DefectKey.COLD_LAP,
            nameRes = R.string.defect_cold_lap_name,
            summaryRes = R.string.defect_cold_lap_summary,
            suggestedVoltageDelta = 1.5f,
            suggestedWireDeltaIpm = 10,
            rootCauses = listOf(
                "Voltage too low causing high, ropey crown with poor toe wetting",
                "Travel speed too slow allowing molten puddle to roll ahead of arc",
                "Leading edge of puddle blocking arc from base metal",
            ),
            correctiveSteps = listOf(
                "Raise Voltage trim +1.2 to +1.8 V for flatter toe fusion",
                "Keep arc on the leading third of the weld puddle",
                "Switch to slight push angle (10–15°) on GMAW",
            ),
        ),
        DefectGuideEntry(
            key = DefectKey.BURN_THROUGH,
            nameRes = R.string.defect_burn_through_name,
            summaryRes = R.string.defect_burn_through_summary,
            suggestedVoltageDelta = -1.2f,
            suggestedWireDeltaIpm = -35,
            rootCauses = listOf(
                "Heat input (amps × volts) exceeds plate thickness capacity",
                "Root gap too wide or travel speed too slow on thin sheet",
                "Wrong wire diameter (using .035 on 18–20 ga sheet)",
            ),
            correctiveSteps = listOf(
                "Trim wire speed / amps down 15–20% and voltage -1.0 V",
                "Increase travel speed or use stitch/spot-pulse timing",
                "Clamp copper or aluminum backing bar behind thin sheet",
            ),
        ),
        DefectGuideEntry(
            key = DefectKey.TUNGSTEN_INCLUSION,
            nameRes = R.string.defect_tungsten_name,
            summaryRes = R.string.defect_tungsten_summary,
            suggestedVoltageDelta = 0f,
            suggestedWireDeltaIpm = -15,
            rootCauses = listOf(
                "Electrode dipped into weld puddle or touched filler rod",
                "Tungsten undersized for AC amperage causing split/melted tip",
                "Insufficient post-flow gas oxidizing hot tungsten",
            ),
            correctiveSteps = listOf(
                "Re-grind clean axial point (DC) or step up to 3/32–1/8 in tungsten",
                "Increase post-flow to 7–10 seconds until tip loses orange glow",
                "Keep 1/16–3/32 in arc gap and feed filler into leading edge",
            ),
        ),
        DefectGuideEntry(
            key = DefectKey.SPATTER,
            nameRes = R.string.defect_spatter_name,
            summaryRes = R.string.defect_spatter_summary,
            suggestedVoltageDelta = 1.1f,
            suggestedWireDeltaIpm = -10,
            rootCauses = listOf(
                "Wire feed too high relative to voltage causing stubbing/popping",
                "Polarity reversed (DCEN on solid MIG wire instead of DCEP)",
                "Dirty base plate or poor work-clamp ground connection",
            ),
            correctiveSteps = listOf(
                "Raise Voltage +1.0 V or trim wire feed -10 IPM until bacon-sizzle hum",
                "Verify DCEP (+) lead for solid GMAW ER70S-6 wire",
                "Clamp ground directly to clean bare workpiece steel",
            ),
        ),
    )

    fun buildOfflineFallbackCritique(input: WeldSetupInput): AiBeadCritique {
        val sim = WeldParameterEngine.simulateBeadProfile(input)
        val params = WeldParameterEngine.calculate(input)
        val now = System.currentTimeMillis()
        return when {
            sim.undercutDepthRatio >= 0.35f -> AiBeadCritique(
                id = "crit_$now",
                defectTitle = "Toe Undercut Detected",
                severity = "Moderate",
                summary = "Upper toe edge shows localized heat undercut against ${input.thickness.imperialLabel} plate.",
                voltageDeltaVolts = -1.4f,
                wireSpeedDeltaIpm = if (input.process == WeldProcess.GMAW || input.process == WeldProcess.FCAW) -15 else 0,
                travelSpeedAdvice = "Slow travel ~10% and pause at bead toes",
                gasFlowCfh = params.gasCfh.coerceAtLeast(25),
                techniqueFix = "Reduce arc voltage -1.4 V and hold tighter 45° fillet bisector angle.",
                isOfflinePreview = true,
                timestampMs = now,
            )
            input.voltageTrimVolts <= -1.2f -> AiBeadCritique(
                id = "crit_$now",
                defectTitle = "Cold Lap / Convex Crown",
                severity = "High",
                summary = "Steep toe angle indicates insufficient arc wetting into the base plate.",
                voltageDeltaVolts = 1.5f,
                wireSpeedDeltaIpm = 0,
                travelSpeedAdvice = "Maintain steady 10° push angle on leading pool edge",
                gasFlowCfh = params.gasCfh.coerceAtLeast(25),
                techniqueFix = "Increase Voltage +1.5 V so weld toes feather smoothly into base metal.",
                isOfflinePreview = true,
                timestampMs = now,
            )
            else -> AiBeadCritique(
                id = "crit_$now",
                defectTitle = "Minor Micro-Porosity & Spatter Check",
                severity = "Low",
                summary = "Ripple spacing is consistent; slight spatter and pinholes suggest draft or stand-off drift.",
                voltageDeltaVolts = 0.6f,
                wireSpeedDeltaIpm = if (input.process == WeldProcess.GMAW || input.process == WeldProcess.FCAW) -10 else 0,
                travelSpeedAdvice = "Hold 3/8 in contact-tip-to-work distance",
                gasFlowCfh = (params.gasCfh + 4).coerceAtLeast(28),
                techniqueFix = "Boost shielding gas +4 CFH, clean mill scale, and add +0.6 V for smooth arc transfer.",
                isOfflinePreview = true,
                timestampMs = now,
            )
        }
    }
}
