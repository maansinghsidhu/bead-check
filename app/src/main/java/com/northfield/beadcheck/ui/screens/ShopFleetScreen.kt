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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.northfield.beadcheck.R
import com.northfield.beadcheck.data.local.BeadAuditEntity
import com.northfield.beadcheck.data.local.WeldRecipeEntity
import com.northfield.beadcheck.data.local.WelderMachineEntity
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.ui.BeadCheckUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun ShopFleetScreen(
    uiState: BeadCheckUiState,
    onAddMachine: (String, MachineBrand, Int) -> Unit,
    onSelectMachine: (WelderMachineEntity) -> Unit,
    onDeleteMachine: (String) -> Unit,
    onLoadRecipe: (WeldRecipeEntity) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onGenerateWpsPdf: (String, String) -> Unit,
    onToggleAuditPass: (String, Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minHeight = if (uiState.prefs.shopGloveMode) 56.dp else 48.dp
    var showAddMachine by rememberSaveable { mutableStateOf(false) }
    var machineName by rememberSaveable { mutableStateOf("") }
    var selectedBrand by rememberSaveable { mutableStateOf(MachineBrand.MILLER) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_fleet"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.fleet_title),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        // Welder Fleet Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.fleet_machines_header),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(
                    onClick = {
                        if (!uiState.isPro && uiState.machines.isNotEmpty()) {
                            onOpenPaywall()
                        } else {
                            showAddMachine = true
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = minHeight)
                        .testTag("btn_add_machine"),
                ) {
                    Icon(
                        imageVector = if (!uiState.isPro && uiState.machines.isNotEmpty()) {
                            Icons.Outlined.Lock
                        } else {
                            Icons.Outlined.Add
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = stringResource(R.string.fleet_add_machine))
                }
            }
            if (!uiState.isPro) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.fleet_free_limit_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(uiState.machines, key = { it.id }) { machine ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (machine.isActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (machine.isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    },
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectMachine(machine) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = machine.name,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "${machine.brandEnum().displayName} · ${machine.maxAmps} A",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (uiState.machines.size > 1) {
                        IconButton(onClick = { onDeleteMachine(machine.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete_btn),
                            )
                        }
                    }
                }
            }
        }

        // Saved Weld Recipes Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.fleet_recipes_header),
                style = MaterialTheme.typography.titleMedium,
            )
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
                    Text(
                        text = stringResource(R.string.fleet_export_json),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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
                    Text(
                        text = stringResource(R.string.fleet_import_json),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (uiState.recipes.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.fleet_empty_recipes),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        } else {
            items(uiState.recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    isPro = uiState.isPro,
                    minHeight = minHeight,
                    onLoad = { onLoadRecipe(recipe) },
                    onExportPdf = { onGenerateWpsPdf(recipe.title, recipe.notes) },
                    onDelete = { onDeleteRecipe(recipe.id) },
                )
            }
        }

        // Bead Audit History
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.fleet_audits_header),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (uiState.audits.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.fleet_empty_audits),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        } else {
            items(uiState.audits, key = { it.id }) { audit ->
                AuditCard(
                    audit = audit,
                    minHeight = minHeight,
                    onTogglePass = { onToggleAuditPass(audit.id, !audit.passed) },
                )
            }
        }
    }

    if (showAddMachine) {
        AlertDialog(
            onDismissRequest = { showAddMachine = false },
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(text = stringResource(R.string.machine_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = machineName,
                        onValueChange = { machineName = it },
                        placeholder = { Text(text = stringResource(R.string.machine_name_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(R.string.machine_brand_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MachineBrand.entries.forEach { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand },
                                label = { Text(brand.displayName) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddMachine(machineName, selectedBrand, 250)
                        machineName = ""
                        showAddMachine = false
                    },
                ) {
                    Text(text = stringResource(R.string.save_btn))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMachine = false }) {
                    Text(text = stringResource(R.string.cancel_btn))
                }
            },
        )
    }
}

@Composable
private fun RecipeCard(
    recipe: WeldRecipeEntity,
    isPro: Boolean,
    minHeight: androidx.compose.ui.unit.Dp,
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
                    Text(
                        text = stringResource(R.string.export_wps_pdf_btn),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuditCard(
    audit: BeadAuditEntity,
    minHeight: androidx.compose.ui.unit.Dp,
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
