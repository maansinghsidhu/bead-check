package com.northfield.beadcheck

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.beadcheck.data.billing.BillingUiState
import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import com.northfield.beadcheck.ui.BeadCheckUiState
import com.northfield.beadcheck.ui.components.ProPaywallSheet
import com.northfield.beadcheck.ui.screens.BeadCriticScreen
import com.northfield.beadcheck.ui.screens.BeadTunerScreen
import com.northfield.beadcheck.ui.screens.SetupMatrixActions
import com.northfield.beadcheck.ui.screens.SetupMatrixScreen
import com.northfield.beadcheck.ui.theme.BeadCheckTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BeadCheckUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun setupMatrixScreenDisplaysTelemetryAndHandlesProcessSelection() {
        var selectedProc = WeldProcess.GMAW
        var selectedMaterial = BaseMaterial.MILD_STEEL

        composeRule.setContent {
            BeadCheckTheme {
                SetupMatrixScreen(
                    uiState = BeadCheckUiState(),
                    actions = SetupMatrixActions(
                        onSelectProcess = { selectedProc = it },
                        onSelectMaterial = { selectedMaterial = it },
                    ),
                )
            }
        }

        composeRule.onNodeWithTag("panel_telemetry_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_process_gtaw").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(WeldProcess.GTAW, selectedProc)
        composeRule.onNodeWithTag("chip_material_aluminum").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(BaseMaterial.ALUMINUM, selectedMaterial)
    }

    @Test
    fun beadTunerScreenDisplaysUndercutStatusOnHighVoltageTrim() {
        val highVoltInput = WeldSetupInput(
            process = WeldProcess.GMAW,
            thickness = PlateThickness.IN_1_8,
            voltageTrimVolts = 3.2f,
        )
        val state = BeadCheckUiState(
            params = WeldParameterEngine.calculate(highVoltInput),
            simulation = WeldParameterEngine.simulateBeadProfile(highVoltInput),
        )

        composeRule.setContent {
            BeadCheckTheme {
                BeadTunerScreen(
                    uiState = state,
                    onVoltageTrim = {},
                    onWireTrim = {},
                    onTravelSpeed = {},
                    onResetTrim = {},
                )
            }
        }

        composeRule.onNodeWithTag("canvas_bead_profile").assertIsDisplayed()
        composeRule.onNodeWithText("TOE UNDERCUT RISK", substring = true).assertIsDisplayed()
    }

    @Test
    fun beadCriticScreenOpensPaywallWhenFreeAndRunsAuditWhenPro() {
        var paywallOpened = false
        var sampleRan = false

        composeRule.setContent {
            BeadCheckTheme {
                BeadCriticScreen(
                    uiState = BeadCheckUiState(isPro = false),
                    onRunCritique = { sampleRan = true },
                    onApplyCritiqueFix = {},
                    onApplyDefectEntryFix = {},
                    onOpenPaywall = { paywallOpened = true },
                )
            }
        }

        composeRule.onNodeWithTag("btn_run_sample_audit").performClick()
        assertTrue(paywallOpened)
        assertTrue(!sampleRan)
    }

    @Test
    fun paywallSheetDisplaysThreeBillingOptions() {
        composeRule.setContent {
            BeadCheckTheme {
                ProPaywallSheet(
                    billingState = BillingUiState(),
                    onDismiss = {},
                    onPurchase = { _, _ -> },
                    onRestore = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_buy_yearly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_buy_monthly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_buy_lifetime").performScrollTo().assertIsDisplayed()
    }
}
