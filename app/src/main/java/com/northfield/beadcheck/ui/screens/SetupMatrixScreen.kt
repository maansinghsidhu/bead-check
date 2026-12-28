package com.northfield.beadcheck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import com.northfield.beadcheck.ui.BeadCheckUiState
import com.northfield.beadcheck.ui.theme.TelemetryNumberStyle

@Composable
fun SetupMatrixScreen(
    uiState: BeadCheckUiState,
    actions: SetupMatrixActions,
    modifier: Modifier = Modifier,
) {
    val setup = uiState.prefs.setupInput
    val gloveMode = uiState.prefs.shopGloveMode
    val minTapHeight = if (gloveMode) 56.dp else 48.dp
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("screen_matrix"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TelemetryReadoutPanel(uiState = uiState, gloveMode = gloveMode)
        ProcessAxisSection(setup.process, minTapHeight, actions.onSelectProcess)
        MaterialThicknessSection(
            material = setup.material,
            thickness = setup.thickness,
            unitSystem = uiState.prefs.unitSystem,
            minTapHeight = minTapHeight,
            onSelectMaterial = actions.onSelectMaterial,
            onSelectThickness = actions.onSelectThickness,
        )
        JointPositionSection(
            setup = setup,
            minTapHeight = minTapHeight,
            actions = actions,
        )
        MachineSpecsCard(params = uiState.params)
        MatrixExportActions(
            isPro = uiState.isPro,
            minTapHeight = minTapHeight,
            onOpenSave = { showSaveDialog = true },
            onExportCsv = actions.onExportCsv,
            onExportWpsPdf = actions.onExportWpsPdf,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showSaveDialog) {
        SaveRecipeDialog(
            onDismiss = { showSaveDialog = false },
            onConfirm = { title ->
                actions.onSaveRecipe(title)
                showSaveDialog = false
            },
        )
    }
}

@Composable
private fun ProcessAxisSection(
    selectedProcess: WeldProcess,
    minTapHeight: Dp,
    onSelectProcess: (WeldProcess) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    SectionTitle(text = stringResource(R.string.axis_process_title))
    Spacer(modifier = Modifier.height(8.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WeldProcess.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { proc ->
                    ProcessTile(
                        process = proc,
                        selected = selectedProcess == proc,
                        minHeight = minTapHeight,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectProcess(proc)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_process_${proc.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaterialThicknessSection(
    material: BaseMaterial,
    thickness: PlateThickness,
    unitSystem: UnitSystem,
    minTapHeight: Dp,
    onSelectMaterial: (BaseMaterial) -> Unit,
    onSelectThickness: (PlateThickness) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    SectionTitle(text = stringResource(R.string.axis_material_title))
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BaseMaterial.entries.forEach { mat ->
            val label = when (mat) {
                BaseMaterial.MILD_STEEL -> stringResource(R.string.material_mild_steel)
                BaseMaterial.STAINLESS_STEEL -> stringResource(R.string.material_stainless)
                BaseMaterial.ALUMINUM -> stringResource(R.string.material_aluminum)
            }
            MatrixChip(
                label = label,
                selected = material == mat,
                minHeight = minTapHeight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectMaterial(mat)
                },
                modifier = Modifier.testTag("chip_material_${mat.name.lowercase()}"),
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlateThickness.entries.forEach { thick ->
            val label = if (unitSystem == UnitSystem.IMPERIAL) thick.imperialLabel else thick.metricLabel
            MatrixChip(
                label = label,
                selected = thickness == thick,
                minHeight = minTapHeight,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectThickness(thick)
                },
                modifier = Modifier.testTag("chip_thickness_${thick.name.lowercase()}"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JointPositionSection(
    setup: WeldSetupInput,
    minTapHeight: Dp,
    actions: SetupMatrixActions,
) {
    SectionTitle(text = stringResource(R.string.axis_joint_title))
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JointType.entries.forEach { joint ->
            val label = when (joint) {
                JointType.BUTT -> stringResource(R.string.joint_butt)
                JointType.FILLET -> stringResource(R.string.joint_fillet)
                JointType.LAP -> stringResource(R.string.joint_lap)
                JointType.CORNER -> stringResource(R.string.joint_corner)
            }
            MatrixChip(
                label = label,
                selected = setup.jointType == joint,
                minHeight = minTapHeight,
                onClick = { actions.onSelectJoint(joint) },
                modifier = Modifier.testTag("chip_joint_${joint.name.lowercase()}"),
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WeldPosition.entries.forEach { pos ->
            val label = when (pos) {
                WeldPosition.FLAT -> stringResource(R.string.pos_flat)
                WeldPosition.HORIZONTAL -> stringResource(R.string.pos_horizontal)
                WeldPosition.VERTICAL -> stringResource(R.string.pos_vertical)
                WeldPosition.OVERHEAD -> stringResource(R.string.pos_overhead)
            }
            MatrixChip(
                label = label,
                selected = setup.position == pos,
                minHeight = minTapHeight,
                onClick = { actions.onSelectPosition(pos) },
                modifier = Modifier.testTag("chip_position_${pos.name.lowercase()}"),
            )
        }
    }
    if (setup.process == WeldProcess.SMAW) {
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StickRodSpec.entries.forEach { rod ->
                MatrixChip(
                    label = rod.label,
                    selected = setup.stickRod == rod,
                    minHeight = minTapHeight,
                    onClick = { actions.onSelectStickRod(rod) },
                    modifier = Modifier.testTag("chip_rod_${rod.name.lowercase()}"),
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(MachineBrand.entries) { brand ->
            MatrixChip(
                label = brand.displayName,
                selected = setup.machineBrand == brand,
                minHeight = minTapHeight,
                onClick = { actions.onSelectBrand(brand) },
                modifier = Modifier.testTag("chip_brand_${brand.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun MachineSpecsCard(params: WeldParameters) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpecRow(stringResource(R.string.metric_polarity), params.polarity)
            SpecRow(stringResource(R.string.metric_filler), "${params.fillerSpec} · ${params.electrodeOrCupSize}")
            SpecRow(stringResource(R.string.metric_gas_mix), params.shieldingGas)
            SpecRow(stringResource(R.string.metric_transfer), params.transferMode)
            SpecRow(stringResource(R.string.metric_passes), "${params.passesRecommended}x")
            SpecRow(stringResource(R.string.metric_machine_dial), params.machineDialLabel)
        }
    }
}

@Composable
private fun MatrixExportActions(
    isPro: Boolean,
    minTapHeight: Dp,
    onOpenSave: () -> Unit,
    onExportCsv: () -> Unit,
    onExportWpsPdf: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onOpenSave,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minTapHeight)
                .testTag("btn_save_recipe"),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(text = stringResource(R.string.save_recipe_btn), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = minTapHeight)
                    .testTag("btn_export_csv"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_csv_btn), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onExportWpsPdf,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = minTapHeight)
                    .testTag("btn_export_wps_pdf"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(
                    imageVector = if (isPro) Icons.Outlined.PictureAsPdf else Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = stringResource(R.string.export_wps_pdf_btn), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SaveRecipeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var recipeTitleDraft by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(text = stringResource(R.string.save_dialog_title)) },
        text = {
            OutlinedTextField(
                value = recipeTitleDraft,
                onValueChange = { recipeTitleDraft = it },
                placeholder = { Text(text = stringResource(R.string.recipe_name_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_recipe_title"),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(recipeTitleDraft) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_save_recipe"),
            ) {
                Text(text = stringResource(R.string.save_btn))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(text = stringResource(R.string.cancel_btn))
            }
        },
    )
}

@Composable
private fun TelemetryReadoutPanel(
    uiState: BeadCheckUiState,
    gloveMode: Boolean,
) {
    val params = uiState.params
    val units = uiState.prefs.unitSystem
    val wfsLabel = if (units == UnitSystem.IMPERIAL) {
        stringResource(R.string.metric_wfs_ipm)
    } else {
        stringResource(R.string.metric_wfs_mpm)
    }
    val wfsValue = when {
        params.wireFeedIpm == 0 -> "—"
        units == UnitSystem.IMPERIAL -> "${params.wireFeedIpm}"
        else -> "%.1f".format(params.wireFeedMetersPerMin)
    }
    val gasLabel = if (units == UnitSystem.IMPERIAL) {
        stringResource(R.string.metric_gas_cfh)
    } else {
        stringResource(R.string.metric_gas_lpm)
    }
    val gasValue = when {
        params.gasCfh == 0 -> "—"
        units == UnitSystem.IMPERIAL -> "${params.gasCfh}"
        else -> "%.1f".format(params.gasLitersPerMin)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (gloveMode) 2.dp else 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("panel_telemetry_readout"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.telemetry_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "${params.ampsMin}–${params.ampsMax} A",
                    style = TelemetryNumberStyle.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (LocalDensity.current.fontScale > 1.25f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadoutTile(
                            label = stringResource(R.string.metric_amps),
                            value = "${params.targetAmps}",
                            accent = true,
                            gloveMode = gloveMode,
                            modifier = Modifier.weight(1f).testTag("readout_amps"),
                        )
                        ReadoutTile(
                            label = stringResource(R.string.metric_volts),
                            value = "%.1f".format(params.targetVolts),
                            accent = false,
                            gloveMode = gloveMode,
                            modifier = Modifier.weight(1f).testTag("readout_volts"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadoutTile(
                            label = wfsLabel,
                            value = wfsValue,
                            accent = false,
                            gloveMode = gloveMode,
                            modifier = Modifier.weight(1f).testTag("readout_wfs"),
                        )
                        ReadoutTile(
                            label = gasLabel,
                            value = gasValue,
                            accent = false,
                            gloveMode = gloveMode,
                            modifier = Modifier.weight(1f).testTag("readout_gas"),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReadoutTile(
                        label = stringResource(R.string.metric_amps),
                        value = "${params.targetAmps}",
                        accent = true,
                        gloveMode = gloveMode,
                        modifier = Modifier.weight(1f).testTag("readout_amps"),
                    )
                    ReadoutTile(
                        label = stringResource(R.string.metric_volts),
                        value = "%.1f".format(params.targetVolts),
                        accent = false,
                        gloveMode = gloveMode,
                        modifier = Modifier.weight(1f).testTag("readout_volts"),
                    )
                    ReadoutTile(
                        label = wfsLabel,
                        value = wfsValue,
                        accent = false,
                        gloveMode = gloveMode,
                        modifier = Modifier.weight(1f).testTag("readout_wfs"),
                    )
                    ReadoutTile(
                        label = gasLabel,
                        value = gasValue,
                        accent = false,
                        gloveMode = gloveMode,
                        modifier = Modifier.weight(1f).testTag("readout_gas"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadoutTile(
    label: String,
    value: String,
    accent: Boolean,
    gloveMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = if (gloveMode) 12.dp else 9.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TelemetryNumberStyle.copy(fontSize = if (gloveMode) 22.sp else 19.sp),
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProcessTile(
    process: WeldProcess,
    selected: Boolean,
    minHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleRes = when (process) {
        WeldProcess.GMAW -> R.string.process_gmaw_short
        WeldProcess.GTAW -> R.string.process_gtaw_short
        WeldProcess.SMAW -> R.string.process_smaw_short
        WeldProcess.FCAW -> R.string.process_fcaw_short
    }
    val descRes = when (process) {
        WeldProcess.GMAW -> R.string.process_gmaw_desc
        WeldProcess.GTAW -> R.string.process_gtaw_desc
        WeldProcess.SMAW -> R.string.process_smaw_desc
        WeldProcess.FCAW -> R.string.process_fcaw_desc
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(descRes),
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MatrixChip(
    label: String,
    selected: Boolean,
    minHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = modifier
            .heightIn(min = minHeight)
            .widthIn(min = 64.dp),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f),
        )
    }
}
