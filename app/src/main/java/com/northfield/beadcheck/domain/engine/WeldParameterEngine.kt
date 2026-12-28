package com.northfield.beadcheck.domain.engine

import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.BeadProfileSimulation
import com.northfield.beadcheck.domain.model.BeadRiskStatus
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Deterministic metallurgical welding parameter engine covering GMAW, GTAW, SMAW, and FCAW
 * across mild steel, stainless steel, and aluminum from 24 ga (0.6 mm) to 1/2" (12.7 mm).
 */
object WeldParameterEngine {

    fun calculate(input: WeldSetupInput): WeldParameters {
        val base = baseTable(input)
        val jointAmpFactor = when (input.jointType) {
            JointType.BUTT -> 1.00
            JointType.FILLET -> 1.07
            JointType.LAP -> 1.04
            JointType.CORNER -> 0.91
        }
        val posAmpFactor = when (input.position) {
            WeldPosition.FLAT -> 1.00
            WeldPosition.HORIZONTAL -> 0.96
            WeldPosition.VERTICAL -> 0.87
            WeldPosition.OVERHEAD -> 0.84
        }
        val posVoltOffset = when (input.position) {
            WeldPosition.FLAT -> 0.0
            WeldPosition.HORIZONTAL -> -0.3
            WeldPosition.VERTICAL -> -0.9
            WeldPosition.OVERHEAD -> -1.1
        }

        val trimAmpMultiplier = 1.0 + (input.wireOrAmpTrimPct / 100.0)
        val totalAmpFactor = jointAmpFactor * posAmpFactor * trimAmpMultiplier

        val targetAmps = (base.amps * totalAmpFactor).roundToInt().coerceIn(20, 400)
        val ampsMin = (targetAmps * 0.90).roundToInt().coerceAtLeast(15)
        val ampsMax = (targetAmps * 1.10).roundToInt().coerceAtMost(420)

        val targetVolts = if (input.process == WeldProcess.GTAW || input.process == WeldProcess.SMAW) {
            (base.volts + posVoltOffset + (input.voltageTrimVolts * 0.6))
                .coerceIn(9.5, 34.0)
        } else {
            (base.volts + posVoltOffset + input.voltageTrimVolts)
                .coerceIn(13.5, 33.0)
        }.let { (it * 10.0).roundToInt() / 10.0 }

        val wireFeedIpm = if (base.wfsIpm > 0) {
            (base.wfsIpm * totalAmpFactor).roundToInt().coerceIn(60, 750)
        } else {
            0
        }

        val travelSpeedFactor = when (input.travelSpeed) {
            TravelSpeed.SLOW -> 0.78
            TravelSpeed.NOMINAL -> 1.0
            TravelSpeed.FAST -> 1.24
        }
        val travelSpeedIpm = ((base.travelIpm * travelSpeedFactor) * 10.0).roundToInt() / 10.0

        val passes = when {
            input.thickness.inches >= 0.500 -> if (input.process == WeldProcess.GTAW) 4 else 3
            input.thickness.inches >= 0.375 -> if (input.process == WeldProcess.GTAW) 3 else 2
            input.thickness.inches >= 0.250 && input.process == WeldProcess.SMAW -> 2
            else -> 1
        }

        val dialLabel = mapMachineDial(
            brand = input.machineBrand,
            process = input.process,
            volts = targetVolts,
            amps = targetAmps,
            wfsIpm = wireFeedIpm,
        )

        return WeldParameters(
            ampsMin = ampsMin,
            ampsMax = ampsMax,
            targetAmps = targetAmps,
            targetVolts = targetVolts,
            wireFeedIpm = wireFeedIpm,
            gasCfh = base.gasCfh,
            shieldingGas = base.gasMix,
            polarity = base.polarity,
            fillerSpec = base.filler,
            electrodeOrCupSize = base.electrodeOrCup,
            transferMode = base.transferMode,
            passesRecommended = passes,
            machineDialLabel = dialLabel,
            travelSpeedIpm = travelSpeedIpm,
        )
    }

    fun simulateBeadProfile(input: WeldSetupInput): BeadProfileSimulation {
        val vTrim = input.voltageTrimVolts
        val wTrim = input.wireOrAmpTrimPct / 25f // -1..+1
        val speedFactor = when (input.travelSpeed) {
            TravelSpeed.SLOW -> -0.35f
            TravelSpeed.NOMINAL -> 0f
            TravelSpeed.FAST -> 0.35f
        }

        // Voltage flattens crown and widens bead; excess voltage creates toe undercut
        val crown = (0.46f + (wTrim * 0.22f) - (vTrim * 0.06f) - (speedFactor * 0.20f))
            .coerceIn(0.15f, 0.95f)
        val penetration = (0.50f + (wTrim * 0.26f) + (vTrim * 0.04f) - (speedFactor * 0.25f))
            .coerceIn(0.14f, 1.0f)
        val haz = (0.44f + (vTrim * 0.06f) + (wTrim * 0.16f) - (speedFactor * 0.24f))
            .coerceIn(0.20f, 0.96f)
        val beadWidth = (0.52f + (vTrim * 0.07f) - (speedFactor * 0.22f))
            .coerceIn(0.28f, 0.95f)

        val undercutDepth = ((vTrim - 1.6f) * 0.25f + (speedFactor * 0.35f).coerceAtLeast(0f))
            .coerceIn(0f, 1f)
        val spatter = (abs(vTrim + 1.2f) * 0.14f + (wTrim - vTrim * 0.25f).coerceAtLeast(0f) * 0.45f)
            .coerceIn(0.05f, 1f)

        val thinGauge = input.thickness.inches <= 0.065
        val risk = when {
            (thinGauge && wTrim > 0.38f && input.travelSpeed == TravelSpeed.SLOW) ||
                penetration > 0.88f -> BeadRiskStatus.BURN_THROUGH
            vTrim >= 2.0f || undercutDepth >= 0.42f -> BeadRiskStatus.UNDERCUT
            vTrim <= -2.0f && wTrim > 0.15f -> BeadRiskStatus.COLD_LAP
            vTrim <= -1.6f || (input.process == WeldProcess.GMAW && spatter > 0.65f) ->
                BeadRiskStatus.HIGH_SPATTER
            crown > 0.72f || penetration < 0.28f -> BeadRiskStatus.COLD_LAP
            else -> BeadRiskStatus.OPTIMAL
        }

        return BeadProfileSimulation(
            crownHeightRatio = crown,
            penetrationRatio = penetration,
            hazWidthRatio = haz,
            undercutDepthRatio = undercutDepth,
            spatterIntensity = spatter,
            beadWidthRatio = beadWidth,
            riskStatus = risk,
        )
    }

    private fun mapMachineDial(
        brand: MachineBrand,
        process: WeldProcess,
        volts: Double,
        amps: Int,
        wfsIpm: Int,
    ): String {
        return when (brand) {
            MachineBrand.MILLER -> if (process == WeldProcess.GMAW || process == WeldProcess.FCAW) {
                val tap = (((volts - 14.0) / 14.0) * 9.0 + 1.0).coerceIn(1.0, 10.0)
                val wfsDial = ((wfsIpm / 600.0) * 100.0).roundToInt().coerceIn(10, 100)
                "V %.1f / WFS %d%%".format(tap, wfsDial)
            } else {
                "$amps A Digital"
            }
            MachineBrand.LINCOLN -> if (process == WeldProcess.GMAW || process == WeldProcess.FCAW) {
                val letters = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
                val idx = (((volts - 14.5) / 13.5) * 9.0).roundToInt().coerceIn(0, letters.lastIndex)
                val wfsKnob = ((wfsIpm / 600.0) * 9.0 + 1.0).coerceIn(1.0, 10.0)
                "Tap ${letters[idx]} / Dial %.1f".format(wfsKnob)
            } else {
                "$amps A Output"
            }
            MachineBrand.HOBART -> if (process == WeldProcess.GMAW || process == WeldProcess.FCAW) {
                val tap = (((volts - 14.5) / 10.5) * 4.0 + 1.0).roundToInt().coerceIn(1, 5)
                val wfsKnob = ((wfsIpm / 550.0) * 100.0).roundToInt().coerceIn(10, 100)
                "Tap $tap / Feed $wfsKnob"
            } else {
                "$amps A Range"
            }
            MachineBrand.ESAB, MachineBrand.GENERIC -> if (wfsIpm > 0) {
                "%.1f V / %d IPM".format(volts, wfsIpm)
            } else {
                "$amps A / %.1f V".format(volts)
            }
        }
    }

    private data class BaseCurve(
        val amps: Int,
        val volts: Double,
        val wfsIpm: Int,
        val gasCfh: Int,
        val gasMix: String,
        val polarity: String,
        val filler: String,
        val electrodeOrCup: String,
        val transferMode: String,
        val travelIpm: Double,
    )

    private fun baseTable(input: WeldSetupInput): BaseCurve {
        val t = input.thickness
        return when (input.process) {
            WeldProcess.GMAW -> gmawCurve(input.material, t)
            WeldProcess.GTAW -> gtawCurve(input.material, t)
            WeldProcess.SMAW -> smawCurve(input.material, t, input.stickRod)
            WeldProcess.FCAW -> fcawCurve(input.material, t)
        }
    }

    private fun gmawCurve(material: BaseMaterial, t: PlateThickness): BaseCurve {
        val isAl = material == BaseMaterial.ALUMINUM
        val isSs = material == BaseMaterial.STAINLESS_STEEL
        val gas = when (material) {
            BaseMaterial.MILD_STEEL -> if (t.inches >= 0.250) "90/10 Ar-CO2" else "75/25 Ar-CO2"
            BaseMaterial.STAINLESS_STEEL -> "98/2 Ar-O2 (Tri-Mix)"
            BaseMaterial.ALUMINUM -> "100% Argon"
        }
        val wireSize = when {
            isAl -> if (t.inches >= 0.188) ".047\" (3/64\")" else ".035\" Spool Gun"
            t.inches <= 0.048 -> ".023\" (0.6mm)"
            t.inches <= 0.188 -> ".030\" (0.8mm)"
            t.inches <= 0.375 -> ".035\" (0.9mm)"
            else -> ".045\" (1.2mm)"
        }
        val filler = when (material) {
            BaseMaterial.MILD_STEEL -> "ER70S-6 $wireSize"
            BaseMaterial.STAINLESS_STEEL -> "ER308LSi $wireSize"
            BaseMaterial.ALUMINUM -> "ER4043 / ER5356 $wireSize"
        }
        val transfer = when {
            isAl -> "Spray Pulse"
            t.inches >= 0.250 -> "Spray Transfer"
            else -> "Short-Circuit"
        }
        val (amps, volts, wfs, cfh, travel) = when (t) {
            PlateThickness.GA24 -> listOf(42, 15.0, 125, 18, 16.0)
            PlateThickness.GA20 -> listOf(60, 16.0, 155, 20, 15.0)
            PlateThickness.GA18 -> listOf(80, 17.0, 195, 22, 14.0)
            PlateThickness.GA16 -> listOf(102, 17.8, 240, 24, 13.0)
            PlateThickness.GA14 -> listOf(125, 18.6, 285, 25, 12.0)
            PlateThickness.IN_1_8 -> listOf(155, 19.8, 345, 28, 11.0)
            PlateThickness.IN_3_16 -> listOf(190, 21.5, 410, 32, 10.0)
            PlateThickness.IN_1_4 -> listOf(235, 25.0, 440, 35, 9.5)
            PlateThickness.IN_3_8 -> listOf(275, 27.0, 495, 40, 8.5)
            PlateThickness.IN_1_2 -> listOf(310, 28.5, 530, 42, 8.0)
        }
        val alMult = if (isAl) 1.15 else if (isSs) 0.94 else 1.0
        val wfsAdjusted = (wfs.toDouble() * if (isAl) 1.38 else 1.0).roundToInt()
        val voltsAdjusted = (volts.toDouble() + if (isAl) 2.2 else if (isSs) -0.4 else 0.0)
        return BaseCurve(
            amps = (amps.toDouble() * alMult).roundToInt(),
            volts = voltsAdjusted,
            wfsIpm = wfsAdjusted,
            gasCfh = cfh.toInt() + if (isAl) 8 else 0,
            gasMix = gas,
            polarity = "DCEP (+)",
            filler = filler,
            electrodeOrCup = if (isAl) "5/8\" Nozzle" else "1/2\" Nozzle",
            transferMode = transfer,
            travelIpm = travel.toDouble(),
        )
    }

    private fun gtawCurve(material: BaseMaterial, t: PlateThickness): BaseCurve {
        val isAl = material == BaseMaterial.ALUMINUM
        val isSs = material == BaseMaterial.STAINLESS_STEEL
        val tungsten = when {
            t.inches <= 0.048 -> "1/16\" (1.6mm) 2% Lanthanated"
            t.inches <= 0.125 -> "3/32\" (2.4mm) 2% Lanthanated"
            else -> "1/8\" (3.2mm) 2% Lanthanated"
        }
        val cup = when {
            isSs -> "#8 Gas Lens"
            t.inches <= 0.060 -> "#6 Cup"
            t.inches <= 0.188 -> "#7 Cup"
            else -> "#8 Cup"
        }
        val baseAmps = when (t) {
            PlateThickness.GA24 -> 28
            PlateThickness.GA20 -> 42
            PlateThickness.GA18 -> 55
            PlateThickness.GA16 -> 72
            PlateThickness.GA14 -> 92
            PlateThickness.IN_1_8 -> 130
            PlateThickness.IN_3_16 -> 180
            PlateThickness.IN_1_4 -> 225
            PlateThickness.IN_3_8 -> 275
            PlateThickness.IN_1_2 -> 320
        }
        val factor = when {
            isAl -> 1.12
            isSs -> 0.85
            else -> 1.0
        }
        val filler = when (material) {
            BaseMaterial.MILD_STEEL -> "ER70S-2 Rod"
            BaseMaterial.STAINLESS_STEEL -> "ER308L Rod"
            BaseMaterial.ALUMINUM -> "ER4043 / 5356 Rod"
        }
        return BaseCurve(
            amps = (baseAmps * factor).roundToInt(),
            volts = if (isAl) 15.5 else 12.2,
            wfsIpm = 0,
            gasCfh = if (t.inches >= 0.250) 22 else 16,
            gasMix = "100% Argon",
            polarity = if (isAl) "AC (70% Bal / 120Hz)" else "DCEN (-)",
            filler = filler,
            electrodeOrCup = "$tungsten · $cup",
            transferMode = if (isAl) "AC Squarewave" else "DC Lift/HF",
            travelIpm = if (t.inches >= 0.250) 4.5 else 6.0,
        )
    }

    private fun smawCurve(
        material: BaseMaterial,
        t: PlateThickness,
        rod: StickRodSpec,
    ): BaseCurve {
        val dia = when {
            t.inches <= 0.060 -> "1/16\" (1.6mm)"
            t.inches <= 0.125 -> "3/32\" (2.4mm)"
            t.inches <= 0.250 -> "1/8\" (3.2mm)"
            else -> "5/32\" (4.0mm)"
        }
        val baseAmps = when (t) {
            PlateThickness.GA24 -> 35
            PlateThickness.GA20 -> 45
            PlateThickness.GA18 -> 55
            PlateThickness.GA16 -> 68
            PlateThickness.GA14 -> 82
            PlateThickness.IN_1_8 -> 105
            PlateThickness.IN_3_16 -> 125
            PlateThickness.IN_1_4 -> 145
            PlateThickness.IN_3_8 -> 170
            PlateThickness.IN_1_2 -> 195
        }
        val rodOffset = when (rod) {
            StickRodSpec.E6010 -> -10
            StickRodSpec.E6011 -> -6
            StickRodSpec.E6013 -> 0
            StickRodSpec.E7018 -> 8
        }
        val matFactor = if (material == BaseMaterial.STAINLESS_STEEL) 0.88 else 1.0
        val polarity = when (rod) {
            StickRodSpec.E6013 -> "DCEP / AC"
            StickRodSpec.E6011 -> "DCEP / AC"
            else -> "DCEP (+)"
        }
        val fillerName = when (material) {
            BaseMaterial.STAINLESS_STEEL -> "E308L-16 $dia"
            BaseMaterial.ALUMINUM -> "E4043 Stick $dia"
            BaseMaterial.MILD_STEEL -> "${rod.label} $dia"
        }
        return BaseCurve(
            amps = ((baseAmps + rodOffset) * matFactor).roundToInt().coerceAtLeast(30),
            volts = 23.5,
            wfsIpm = 0,
            gasCfh = 0,
            gasMix = "Self-Flux Shielded",
            polarity = polarity,
            filler = fillerName,
            electrodeOrCup = dia,
            transferMode = "Drag / Whip-Pause",
            travelIpm = if (t.inches >= 0.250) 5.5 else 7.5,
        )
    }

    private fun fcawCurve(material: BaseMaterial, t: PlateThickness): BaseCurve {
        val wire = if (t.inches >= 0.250) ".035\" (0.9mm)" else ".030\" (0.8mm)"
        val isDualShield = t.inches >= 0.250
        val (amps, volts, wfs) = when (t) {
            PlateThickness.GA24 -> Triple(50, 15.5, 130)
            PlateThickness.GA20 -> Triple(65, 16.5, 160)
            PlateThickness.GA18 -> Triple(82, 17.2, 190)
            PlateThickness.GA16 -> Triple(100, 18.0, 225)
            PlateThickness.GA14 -> Triple(120, 18.8, 260)
            PlateThickness.IN_1_8 -> Triple(148, 19.8, 315)
            PlateThickness.IN_3_16 -> Triple(180, 21.2, 365)
            PlateThickness.IN_1_4 -> Triple(220, 24.0, 415)
            PlateThickness.IN_3_8 -> Triple(260, 25.8, 465)
            PlateThickness.IN_1_2 -> Triple(295, 27.2, 510)
        }
        val filler = if (material == BaseMaterial.STAINLESS_STEEL) {
            "E308LT1-1 $wire"
        } else if (isDualShield) {
            "E71T-1 $wire"
        } else {
            "E71T-11 $wire"
        }
        return BaseCurve(
            amps = amps,
            volts = volts,
            wfsIpm = wfs,
            gasCfh = if (isDualShield) 35 else 0,
            gasMix = if (isDualShield) "75/25 Ar-CO2" else "Self-Shielded (No Gas)",
            polarity = if (isDualShield) "DCEP (+)" else "DCEN (-)",
            filler = filler,
            electrodeOrCup = "Flux Tip / 1/2\" CTWD",
            transferMode = if (isDualShield) "Dual-Shield Spray" else "Self-Shield Globular",
            travelIpm = if (t.inches >= 0.250) 9.0 else 11.5,
        )
    }
}
