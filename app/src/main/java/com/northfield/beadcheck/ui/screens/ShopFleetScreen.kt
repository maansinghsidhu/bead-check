package com.northfield.beadcheck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.northfield.beadcheck.R
import com.northfield.beadcheck.data.local.BeadAuditEntity
import com.northfield.beadcheck.data.local.WeldRecipeEntity
import com.northfield.beadcheck.data.local.WelderMachineEntity
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.ui.BeadCheckUiState

@Composable
fun ShopFleetScreen(
    uiState: BeadCheckUiState,
    actions: ShopFleetActions,
    modifier: Modifier = Modifier,
) {
    val minHeight = if (uiState.prefs.shopGloveMode) 56.dp else 48.dp
    var showAddMachine by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_fleet"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(text = stringResource(R.string.fleet_title), style = MaterialTheme.typography.titleLarge)
        }
        item {
            FleetMachinesHeader(
                isPro = uiState.isPro,
                hasMachines = uiState.machines.isNotEmpty(),
                minHeight = minHeight,
                onClickAdd = {
                    if (!uiState.isPro && uiState.machines.isNotEmpty()) {
                        actions.onOpenPaywall()
                    } else {
                        showAddMachine = true
                    }
                },
            )
        }
        items(uiState.machines, key = { it.id }) { machine ->
            MachineCard(
                machine = machine,
                canDelete = uiState.machines.size > 1,
                onSelect = { actions.onSelectMachine(machine) },
                onDelete = { actions.onDeleteMachine(machine.id) },
            )
        }
        item {
            RecipesBackupHeader(
                minHeight = minHeight,
                onExportJson = actions.onExportJson,
                onImportJson = actions.onImportJson,
            )
        }
        if (uiState.recipes.isEmpty()) {
            item { EmptyBanner(text = stringResource(R.string.fleet_empty_recipes)) }
        } else {
            items(uiState.recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    isPro = uiState.isPro,
                    minHeight = minHeight,
                    onLoad = { actions.onLoadRecipe(recipe) },
                    onExportPdf = { actions.onGenerateWpsPdf(recipe.title, recipe.notes) },
                    onDelete = { actions.onDeleteRecipe(recipe.id) },
                )
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = stringResource(R.string.fleet_audits_header), style = MaterialTheme.typography.titleMedium)
        }
        if (uiState.audits.isEmpty()) {
            item { EmptyBanner(text = stringResource(R.string.fleet_empty_audits)) }
        } else {
            items(uiState.audits, key = { it.id }) { audit ->
                AuditCard(
                    audit = audit,
                    minHeight = minHeight,
                    onTogglePass = { actions.onToggleAuditPass(audit.id, !audit.passed) },
                )
            }
        }
    }

    if (showAddMachine) {
        AddMachineDialog(
            onDismiss = { showAddMachine = false },
            onSave = { name, brand ->
                actions.onAddMachine(name, brand, 250)
                showAddMachine = false
            },
        )
    }
}

@Composable
private fun FleetMachinesHeader(
    isPro: Boolean,
    hasMachines: Boolean,
    minHeight: Dp,
    onClickAdd: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.fleet_machines_header),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(
            onClick = onClickAdd,
            modifier = Modifier
                .heightIn(min = minHeight)
                .testTag("btn_add_machine"),
        ) {
            Icon(
                imageVector = if (!isPro && hasMachines) Icons.Outlined.Lock else Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(text = stringResource(R.string.fleet_add_machine))
        }
    }
    if (!isPro) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.fleet_free_limit_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RecipesBackupHeader(
    minHeight: Dp,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = stringResource(R.string.fleet_recipes_header), style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onExportJson,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = minHeight)
                .testTag("btn_export_json"),
        ) {
            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(text = stringResource(R.string.fleet_export_json), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onImportJson,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = minHeight)
                .testTag("btn_import_json"),
        ) {
            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(text = stringResource(R.string.fleet_import_json), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun EmptyBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
    }
}

@Composable
private fun MachineCard(
    machine: WelderMachineEntity,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (machine.isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (machine.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = machine.name, style = MaterialTheme.typography.titleSmall)
                Text(text = "${machine.brandEnum().displayName} · ${machine.maxAmps} A", style = MaterialTheme.typography.bodyMedium)
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete_btn))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddMachineDialog(
    onDismiss: () -> Unit,
    onSave: (String, MachineBrand) -> Unit,
) {
    var machineName by rememberSaveable { mutableStateOf("") }
    var selectedBrand by rememberSaveable { mutableStateOf(MachineBrand.MILLER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(text = stringResource(R.string.machine_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = machineName,
                    onValueChange = { machineName = it },
                    placeholder = { Text(text = stringResource(R.string.machine_name_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_machine_name"),
                )
                Text(text = stringResource(R.string.machine_brand_label), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MachineBrand.entries.forEach { brand ->
                        FilterChip(
                            selected = selectedBrand == brand,
                            onClick = { selectedBrand = brand },
                            label = { Text(brand.displayName) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(machineName, selectedBrand) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_confirm_add_machine"),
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
private fun RecipeCard(
    recipe: WeldRecipeEntity,
    isPro: Boolean,
    minHeight: Dp,
    onLoad: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = recipe.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${recipe.processName} · ${recipe.targetAmps}A · ${"%.1f".format(recipe.targetVolts)}V",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete_btn))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onLoad,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = minHeight),
                ) {
                    Text(text = stringResource(R.string.fleet_load_recipe))
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = minHeight),
                ) {
                    Icon(
                        imageVector = if (isPro) Icons.Outlined.PictureAsPdf else Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(text = stringResource(R.string.export_wps_pdf_btn), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun AuditCard(
    audit: BeadAuditEntity,
    minHeight: Dp,
    onTogglePass: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = audit.defectTitle, style = MaterialTheme.typography.titleSmall)
            Text(
                text = audit.techniqueFix,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onTogglePass,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight),
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (audit.passed) {
                        stringResource(R.string.audit_mark_fail)
                    } else {
                        stringResource(R.string.audit_mark_pass)
                    },
                )
            }
        }
    }
}
