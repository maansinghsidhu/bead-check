package com.northfield.beadcheck

import com.northfield.beadcheck.domain.engine.DefectCatalog
import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.BeadRiskStatus
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeldParameterEngineTest {

    @Test
    fun `gmaw mild steel 1_8 fillet produces expected nominal target`() {
        val params = WeldParameterEngine.calculate(
            WeldSetupInput(
                process = WeldProcess.GMAW,
                material = BaseMaterial.MILD_STEEL,
                thickness = PlateThickness.IN_1_8,
                jointType = JointType.FILLET,
                position = WeldPosition.FLAT,
            ),
        )
        assertTrue(params.targetAmps in 140..190)
        assertTrue(params.targetVolts in 18.0..22.0)
        assertTrue(params.wireFeedIpm in 310..410)
        assertEquals("75/25 Ar-CO2", params.shieldingGas)
        assertEquals("DCEP (+)", params.polarity)
    }

    @Test
    fun `gtaw aluminum uses AC polarity and 100 percent argon`() {
        val params = WeldParameterEngine.calculate(
            WeldSetupInput(
                process = WeldProcess.GTAW,
                material = BaseMaterial.ALUMINUM,
                thickness = PlateThickness.IN_1_8,
                jointType = JointType.BUTT,
                position = WeldPosition.FLAT,
            ),
        )
        assertTrue(params.polarity.startsWith("AC"))
        assertEquals("100% Argon", params.shieldingGas)
        assertEquals(0, params.wireFeedIpm)
    }

    @Test
    fun `vertical position reduces amperage and voltage compared to flat`() {
        val flat = WeldParameterEngine.calculate(
            WeldSetupInput(position = WeldPosition.FLAT),
        )
        val vertical = WeldParameterEngine.calculate(
            WeldSetupInput(position = WeldPosition.VERTICAL),
        )
        assertTrue(vertical.targetAmps < flat.targetAmps)
        assertTrue(vertical.targetVolts < flat.targetVolts)
    }

    @Test
    fun `smaw e7018 runs hotter than e6010 on same plate`() {
        val p6010 = WeldParameterEngine.calculate(
            WeldSetupInput(process = WeldProcess.SMAW, stickRod = StickRodSpec.E6010),
        )
        val p7018 = WeldParameterEngine.calculate(
            WeldSetupInput(process = WeldProcess.SMAW, stickRod = StickRodSpec.E7018),
        )
        assertTrue(p7018.targetAmps > p6010.targetAmps)
    }

    @Test
    fun `brand dial mapping outputs miller and lincoln conventions`() {
        val miller = WeldParameterEngine.calculate(
            WeldSetupInput(process = WeldProcess.GMAW, machineBrand = MachineBrand.MILLER),
        )
        val lincoln = WeldParameterEngine.calculate(
            WeldSetupInput(process = WeldProcess.GMAW, machineBrand = MachineBrand.LINCOLN),
        )
        assertTrue(miller.machineDialLabel.contains("WFS"))
        assertTrue(lincoln.machineDialLabel.startsWith("Tap "))
    }

    @Test
    fun `bead profile simulation flags undercut cold lap and burn through`() {
        val nominal = WeldParameterEngine.simulateBeadProfile(WeldSetupInput())
        assertEquals(BeadRiskStatus.OPTIMAL, nominal.riskStatus)

        val undercut = WeldParameterEngine.simulateBeadProfile(
            WeldSetupInput(voltageTrimVolts = 3.2f),
        )
        assertEquals(BeadRiskStatus.UNDERCUT, undercut.riskStatus)

        val coldLap = WeldParameterEngine.simulateBeadProfile(
            WeldSetupInput(voltageTrimVolts = -2.6f, wireOrAmpTrimPct = 15f),
        )
        assertEquals(BeadRiskStatus.COLD_LAP, coldLap.riskStatus)

        val burnThrough = WeldParameterEngine.simulateBeadProfile(
            WeldSetupInput(
                thickness = PlateThickness.GA20,
                wireOrAmpTrimPct = 25f,
                travelSpeed = TravelSpeed.SLOW,
            ),
        )
        assertEquals(BeadRiskStatus.BURN_THROUGH, burnThrough.riskStatus)
    }

    @Test
    fun `offline fallback critique proposes negative voltage on high undercut`() {
        val critique = DefectCatalog.buildOfflineFallbackCritique(
            WeldSetupInput(voltageTrimVolts = 3.0f),
        )
        assertTrue(critique.voltageDeltaVolts < 0f)
        assertTrue(critique.isOfflinePreview)
    }
}
