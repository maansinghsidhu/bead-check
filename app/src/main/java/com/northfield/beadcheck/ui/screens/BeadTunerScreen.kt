package com.northfield.beadcheck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.ui.BeadCheckUiState
import com.northfield.beadcheck.ui.components.BeadProfileCanvas
import com.northfield.beadcheck.ui.theme.TelemetryNumberStyle

@Composable
fun BeadTunerScreen(
    uiState: BeadCheckUiState,
    onVoltageTrim: (Float) -> Unit,
    onWireTrim: (Float) -> Unit,
    onTravelSpeed: (TravelSpeed) -> Unit,
    onResetTrim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val setup = uiState.prefs.setupInput
    val minHeight = if (uiState.prefs.shopGloveMode) 56.dp else 48.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_tuner"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(text = stringResource(R.string.tuner_title), style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.tuner_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            BeadProfileCanvas(
                simulation = uiState.simulation,
                jointType = setup.jointType,
                modifier = Modifier.testTag("canvas_bead_profile"),
            )
        }
        item {
            TunerSlidersCard(
                uiState = uiState,
                minHeight = minHeight,
                onVoltageTrim = onVoltageTrim,
                onWireTrim = onWireTrim,
                onTravelSpeed = onTravelSpeed,
                onResetTrim = onResetTrim,
            )
        }
    }
}

@Composable
private fun TunerSlidersCard(
    uiState: BeadCheckUiState,
    minHeight: Dp,
    onVoltageTrim: (Float) -> Unit,
    onWireTrim: (Float) -> Unit,
    onTravelSpeed: (TravelSpeed) -> Unit,
    onResetTrim: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val setup = uiState.prefs.setupInput
    val params = uiState.params

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${params.targetAmps} A · ${"%.1f".format(params.targetVolts)} V",
                    style = TelemetryNumberStyle.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_tuner_live_amps_volts"),
                )
                Text(
                    text = if (params.wireFeedIpm > 0) "${params.wireFeedIpm} IPM" else "${params.travelSpeedIpm} IPM",
                    style = TelemetryNumberStyle.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            TrimSliderRow(
                label = stringResource(R.string.slider_voltage_trim),
                valueText = "%+.1f V".format(setup.voltageTrimVolts),
                value = setup.voltageTrimVolts,
                valueRange = -4.0f..4.0f,
                steps = 15,
                primaryAccent = true,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onVoltageTrim(it)
                },
                testTag = "slider_voltage_trim",
            )

            TrimSliderRow(
                label = stringResource(R.string.slider_wire_trim),
                valueText = "%+.0f%%".format(setup.wireOrAmpTrimPct),
                value = setup.wireOrAmpTrimPct,
                valueRange = -25f..25f,
                steps = 9,
                primaryAccent = false,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onWireTrim(it)
                },
                testTag = "slider_wire_trim",
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = stringResource(R.string.slider_travel_speed), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TravelSpeed.entries.forEach { spd ->
                        val label = when (spd) {
                            TravelSpeed.SLOW -> stringResource(R.string.travel_slow)
                            TravelSpeed.NOMINAL -> stringResource(R.string.travel_nominal)
                            TravelSpeed.FAST -> stringResource(R.string.travel_fast)
                        }
                        FilterChip(
                            selected = setup.travelSpeed == spd,
                            onClick = { onTravelSpeed(spd) },
                            label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = minHeight)
                                .testTag("chip_travel_${spd.name.lowercase()}"),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onResetTrim,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .testTag("btn_reset_trim"),
            ) {
                Text(text = stringResource(R.string.reset_trim_btn))
            }
        }
    }
}

@Composable
private fun TrimSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    primaryAccent: Boolean,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val accentColor = if (primaryAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text(text = valueText, style = TelemetryNumberStyle.copy(fontSize = 14.sp), color = accentColor)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
            modifier = Modifier.testTag(testTag),
        )
    }
}
