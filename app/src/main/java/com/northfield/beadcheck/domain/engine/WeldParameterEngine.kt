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

    private data class GmawNominal(
        val amps: Int,
        val volts: Double,
        val wfsIpm: Int,
        val gasCfh: Int,
        val travelIpm: Double,
    )

    private val gmawNominalMap: Map<PlateThickness, GmawNominal> = mapOf(
        PlateThickness.GA24 to GmawNominal(42, 15.0, 125, 18, 16.0),
        PlateThickness.GA20 to GmawNominal(60, 16.0, 155, 20, 15.0),
        PlateThickness.GA18 to GmawNominal(80, 17.0, 195, 22, 14.0),
        PlateThickness.GA16 to GmawNominal(102, 17.8, 240, 24, 13.0),
        PlateThickness.GA14 to GmawNominal(125, 18.6, 285, 25, 12.0),
        PlateThickness.IN_1_8 to GmawNominal(155, 19.8, 345, 28, 11.0),
        PlateThickness.IN_3_16 to GmawNominal(190, 21.5, 410, 32, 10.0),
        PlateThickness.IN_1_4 to GmawNominal(235, 25.0, 440, 35, 9.5),
        PlateThickness.IN_3_8 to GmawNominal(275, 27.0, 495, 40, 8.5),
        PlateThickness.IN_1_2 to GmawNominal(310, 28.5, 530, 42, 8.0),
    )

    private val gtawAmpsMap: Map<PlateThickness, Int> = mapOf(
        PlateThickness.GA24 to 28,
        PlateThickness.GA20 to 42,
        PlateThickness.GA18 to 55,
        PlateThickness.GA16 to 72,
        PlateThickness.GA14 to 92,
        PlateThickness.IN_1_8 to 130,
        PlateThickness.IN_3_16 to 180,
        PlateThickness.IN_1_4 to 225,
        PlateThickness.IN_3_8 to 275,
        PlateThickness.IN_1_2 to 320,
    )

    private val smawAmpsMap: Map<PlateThickness, Int> = mapOf(
        PlateThickness.GA24 to 35,
        PlateThickness.GA20 to 45,
        PlateThickness.GA18 to 55,
        PlateThickness.GA16 to 68,
        PlateThickness.GA14 to 82,
        PlateThickness.IN_1_8 to 105,
        PlateThickness.IN_3_16 to 125,
        PlateThickness.IN_1_4 to 145,
        PlateThickness.IN_3_8 to 170,
        PlateThickness.IN_1_2 to 195,
    )

    private val fcawNominalMap: Map<PlateThickness, Triple<Int, Double, Int>> = mapOf(
        PlateThickness.GA24 to Triple(50, 15.5, 130),
        PlateThickness.GA20 to Triple(65, 16.5, 160),
        PlateThickness.GA18 to Triple(82, 17.2, 190),
        PlateThickness.GA16 to Triple(100, 18.0, 225),
        PlateThickness.GA14 to Triple(120, 18.8, 260),
        PlateThickness.IN_1_8 to Triple(148, 19.8, 315),
        PlateThickness.IN_3_16 to Triple(180, 21.2, 365),
        PlateThickness.IN_1_4 to Triple(220, 24.0, 415),
        PlateThickness.IN_3_8 to Triple(260, 25.8, 465),
        PlateThickness.IN_1_2 to Triple(295, 27.2, 510),
    )

    fun calculate(input: WeldSetupInput): WeldParameters {
        val base = baseTable(input)
        val totalAmpFactor = jointAmpFactor(input.jointType) *
            positionAmpFactor(input.position) *
            (1.0 + (input.wireOrAmpTrimPct / 100.0))

        val targetAmps = (base.amps * totalAmpFactor).roundToInt().coerceIn(20, 400)
        val targetVolts = computeTargetVolts(input, base.volts)
        val wireFeedIpm = if (base.wfsIpm > 0) {
            (base.wfsIpm * totalAmpFactor).roundToInt().coerceIn(60, 750)
        } else {
            0
        }
        val travelSpeedIpm = computeTravelSpeedIpm(base.travelIpm, input.travelSpeed)
        val passes = recommendedPasses(input.thickness, input.process)
        val dialLabel = mapMachineDial(input.machineBrand, input.process, targetVolts, targetAmps, wireFeedIpm)

        return WeldParameters(
            ampsMin = (targetAmps * 0.90).roundToInt().coerceAtLeast(15),
            ampsMax = (targetAmps * 1.10).roundToInt().coerceAtMost(420),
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

    private fun jointAmpFactor(joint: JointType): Double = when (joint) {
        JointType.BUTT -> 1.00
        JointType.FILLET -> 1.07
        JointType.LAP -> 1.04
        JointType.CORNER -> 0.91
    }

    private fun positionAmpFactor(pos: WeldPosition): Double = when (pos) {
        WeldPosition.FLAT -> 1.00
        WeldPosition.HORIZONTAL -> 0.96
        WeldPosition.VERTICAL -> 0.87
        WeldPosition.OVERHEAD -> 0.84
    }

    private fun computeTargetVolts(input: WeldSetupInput, baseVolts: Double): Double {
        val posOffset = when (input.position) {
            WeldPosition.FLAT -> 0.0
            WeldPosition.HORIZONTAL -> -0.3
            WeldPosition.VERTICAL -> -0.9
            WeldPosition.OVERHEAD -> -1.1
        }
        val raw = if (input.process == WeldProcess.GTAW || input.process == WeldProcess.SMAW) {
            (baseVolts + posOffset + (input.voltageTrimVolts * 0.6)).coerceIn(9.5, 34.0)
        } else {
            (baseVolts + posOffset + input.voltageTrimVolts).coerceIn(13.5, 33.0)
        }
        return (raw * 10.0).roundToInt() / 10.0
    }

    private fun computeTravelSpeedIpm(baseTravel: Double, speed: TravelSpeed): Double {
        val factor = when (speed) {
            TravelSpeed.SLOW -> 0.78
            TravelSpeed.NOMINAL -> 1.0
            TravelSpeed.FAST -> 1.24
        }
        return ((baseTravel * factor) * 10.0).roundToInt() / 10.0
    }

    private fun recommendedPasses(t: PlateThickness, process: WeldProcess): Int = when {
        t.inches >= 0.500 -> if (process == WeldProcess.GTAW) 4 else 3
        t.inches >= 0.375 -> if (process == WeldProcess.GTAW) 3 else 2
        t.inches >= 0.250 && process == WeldProcess.SMAW -> 2
        else -> 1
    }

    fun simulateBeadProfile(input: WeldSetupInput): BeadProfileSimulation {
        val vTrim = input.voltageTrimVolts
        val wTrim = input.wireOrAmpTrimPct / 25f
        val speedFactor = when (input.travelSpeed) {
            TravelSpeed.SLOW -> -0.35f
            TravelSpeed.NOMINAL -> 0f
            TravelSpeed.FAST -> 0.35f
        }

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
        val wireProcess = process == WeldProcess.GMAW || process == WeldProcess.FCAW
        return when (brand) {
            MachineBrand.MILLER -> if (wireProcess) {
                val tap = (((volts - 14.0) / 14.0) * 9.0 + 1.0).coerceIn(1.0, 10.0)
                val wfsDial = ((wfsIpm / 600.0) * 100.0).roundToInt().coerceIn(10, 100)
                "V %.1f / WFS %d%%".format(tap, wfsDial)
            } else {
                "$amps A Digital"
            }
            MachineBrand.LINCOLN -> if (wireProcess) {
                val letters = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
                val idx = (((volts - 14.5) / 13.5) * 9.0).roundToInt().coerceIn(0, letters.lastIndex)
                val wfsKnob = ((wfsIpm / 600.0) * 9.0 + 1.0).coerceIn(1.0, 10.0)
                "Tap ${letters[idx]} / Dial %.1f".format(wfsKnob)
            } else {
                "$amps A Output"
            }
            MachineBrand.HOBART -> if (wireProcess) {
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
        return when (input.process) {
            WeldProcess.GMAW -> gmawCurve(input.material, input.thickness)
            WeldProcess.GTAW -> gtawCurve(input.material, input.thickness)
            WeldProcess.SMAW -> smawCurve(input.material, input.thickness, input.stickRod)
            WeldProcess.FCAW -> fcawCurve(input.material, input.thickness)
        }
    }

    private fun gmawCurve(material: BaseMaterial, t: PlateThickness): BaseCurve {
        val nominal = gmawNominalMap.getValue(t)
        val isAl = material == BaseMaterial.ALUMINUM
        val isSs = material == BaseMaterial.STAINLESS_STEEL
        val gas = when (material) {
            BaseMaterial.MILD_STEEL -> if (t.inches >= 0.250) "90/10 Ar-CO2" else "75/25 Ar-CO2"
            BaseMaterial.STAINLESS_STEEL -> "98/2 Ar-O2 (Tri-Mix)"
            BaseMaterial.ALUMINUM -> "100% Argon"
        }
        val wireSize = gmawWireSize(isAl, t)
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
        val alMult = when {
            isAl -> 1.15
            isSs -> 0.94
            else -> 1.0
        }
        val wfsAdjusted = (nominal.wfsIpm * if (isAl) 1.38 else 1.0).roundToInt()
        val voltsAdjusted = nominal.volts + when {
            isAl -> 2.2
            isSs -> -0.4
            else -> 0.0
        }
        return BaseCurve(
            amps = (nominal.amps * alMult).roundToInt(),
            volts = voltsAdjusted,
            wfsIpm = wfsAdjusted,
            gasCfh = nominal.gasCfh + if (isAl) 8 else 0,
            gasMix = gas,
            polarity = "DCEP (+)",
            filler = filler,
            electrodeOrCup = if (isAl) "5/8\" Nozzle" else "1/2\" Nozzle",
            transferMode = transfer,
            travelIpm = nominal.travelIpm,
        )
    }

    private fun gmawWireSize(isAl: Boolean, t: PlateThickness): String = when {
        isAl -> if (t.inches >= 0.188) ".047\" (3/64\")" else ".035\" Spool Gun"
        t.inches <= 0.048 -> ".023\" (0.6mm)"
        t.inches <= 0.188 -> ".030\" (0.8mm)"
        t.inches <= 0.375 -> ".035\" (0.9mm)"
        else -> ".045\" (1.2mm)"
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
        val baseAmps = gtawAmpsMap.getValue(t)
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
        val baseAmps = smawAmpsMap.getValue(t)
        val rodOffset = when (rod) {
            StickRodSpec.E6010 -> -10
            StickRodSpec.E6011 -> -6
            StickRodSpec.E6013 -> 0
            StickRodSpec.E7018 -> 8
        }
        val matFactor = if (material == BaseMaterial.STAINLESS_STEEL) 0.88 else 1.0
        val polarity = if (rod == StickRodSpec.E6013 || rod == StickRodSpec.E6011) "DCEP / AC" else "DCEP (+)"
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
        val (amps, volts, wfs) = fcawNominalMap.getValue(t)
        val filler = when {
            material == BaseMaterial.STAINLESS_STEEL -> "E308LT1-1 $wire"
            isDualShield -> "E71T-1 $wire"
            else -> "E71T-11 $wire"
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
