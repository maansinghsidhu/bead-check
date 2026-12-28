package com.northfield.beadcheck.ui

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.ui.components.ProPaywallSheet
import com.northfield.beadcheck.ui.screens.BeadCriticScreen
import com.northfield.beadcheck.ui.screens.BeadTunerScreen
import com.northfield.beadcheck.ui.screens.SettingsScreen
import com.northfield.beadcheck.ui.screens.SetupMatrixScreen
import com.northfield.beadcheck.ui.screens.ShopFleetScreen
import com.northfield.beadcheck.ui.theme.BeadCheckTheme
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BeadCheckAppRoot(viewModel: BeadCheckViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importRecipesFromUri(uri)
        }
    }

    val savedMsg = stringResource(R.string.recipe_saved_toast)
    val fixMsg = stringResource(R.string.critic_fix_applied)
    val importErrMsg = stringResource(R.string.import_error_toast)
    val csvReadyMsg = stringResource(R.string.csv_exported_toast)
    val wpsReadyMsg = stringResource(R.string.wps_generated_toast)

    LaunchedEffect(uiState.snackbarEvent) {
        val code = uiState.snackbarEvent ?: return@LaunchedEffect
        val text = when {
            code == "saved_recipe" -> savedMsg
            code == "fix_applied" -> fixMsg
            code == "import_error" -> importErrMsg
            code.startsWith("imported:") -> {
                val count = code.substringAfter(":").toIntOrNull() ?: 0
                context.getString(R.string.json_imported_toast, count)
            }
            else -> code
        }
        snackbarHostState.showSnackbar(text)
        viewModel.clearSnackbar()
    }

    BeadCheckTheme(
        themeMode = uiState.prefs.themeMode,
        dynamicColor = uiState.prefs.dynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                BeadCheckTopBar(
                    uiState = uiState,
                    onToggleGlove = { viewModel.toggleGloveMode() },
                    onToggleUnits = { viewModel.toggleUnitSystem() },
                    onOpenPaywall = { viewModel.openPaywall() },
                )
            },
            bottomBar = {
                NavigationBar {
                    val items = listOf(
                        Triple(BeadCheckTab.MATRIX, R.string.nav_matrix, Icons.Outlined.GridView),
                        Triple(BeadCheckTab.TUNER, R.string.nav_tuner, Icons.Outlined.Tune),
                        Triple(BeadCheckTab.CRITIC, R.string.nav_critic, Icons.Outlined.AutoAwesome),
                        Triple(BeadCheckTab.FLEET, R.string.nav_fleet, Icons.Outlined.PrecisionManufacturing),
                        Triple(BeadCheckTab.SETTINGS, R.string.nav_settings, Icons.Outlined.Build),
                    )
                    items.forEach { (tab, labelRes, icon) ->
                        val label = stringResource(labelRes)
                        NavigationBarItem(
                            selected = uiState.selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (uiState.selectedTab) {
                    BeadCheckTab.MATRIX -> SetupMatrixScreen(
                        uiState = uiState,
                        onSelectProcess = viewModel::selectProcess,
                        onSelectMaterial = viewModel::selectMaterial,
                        onSelectThickness = viewModel::selectThickness,
                        onSelectJoint = viewModel::selectJoint,
                        onSelectPosition = viewModel::selectPosition,
                        onSelectStickRod = viewModel::selectStickRod,
                        onSelectBrand = viewModel::selectMachineBrand,
                        onSaveRecipe = { title -> viewModel.saveRecipe(title) },
                        onExportCsv = {
                            scope.launch {
                                val file = viewModel.createSetupCsvFile()
                                shareFile(context, file, "text/csv")
                                viewModel.postSnackbar(csvReadyMsg)
                            }
                        },
                        onExportWpsPdf = {
                            if (!uiState.isPro) {
                                viewModel.openPaywall()
                            } else {
                                scope.launch {
                                    val file = viewModel.createWpsPdfFile(
                                        title = "${uiState.prefs.setupInput.process.name} ${uiState.prefs.setupInput.thickness.imperialLabel}",
                                        notes = "",
                                    )
                                    shareFile(context, file, "application/pdf")
                                    viewModel.postSnackbar(wpsReadyMsg)
                                }
                            }
                        },
                    )

                    BeadCheckTab.TUNER -> BeadTunerScreen(
                        uiState = uiState,
                        onVoltageTrim = viewModel::updateVoltageTrim,
                        onWireTrim = viewModel::updateWireTrim,
                        onTravelSpeed = viewModel::updateTravelSpeed,
                        onResetTrim = viewModel::resetTrim,
                    )

                    BeadCheckTab.CRITIC -> BeadCriticScreen(
                        uiState = uiState,
                        onRunCritique = viewModel::runBeadCritique,
                        onApplyCritiqueFix = { critique ->
                            viewModel.applyCritiqueFix(critique)
                            viewModel.selectTab(BeadCheckTab.TUNER)
                        },
                        onApplyDefectEntryFix = { entry ->
                            viewModel.updateVoltageTrim(uiState.prefs.setupInput.voltageTrimVolts + entry.suggestedVoltageDelta)
                            viewModel.selectTab(BeadCheckTab.TUNER)
                            viewModel.postSnackbar(fixMsg)
                        },
                        onOpenPaywall = viewModel::openPaywall,
                    )

                    BeadCheckTab.FLEET -> ShopFleetScreen(
                        uiState = uiState,
                        onAddMachine = viewModel::addMachine,
                        onSelectMachine = viewModel::setActiveMachine,
                        onDeleteMachine = viewModel::deleteMachine,
                        onLoadRecipe = viewModel::loadRecipe,
                        onDeleteRecipe = viewModel::deleteRecipe,
                        onExportJson = {
                            scope.launch {
                                val file = viewModel.createJsonBackupFile()
                                shareFile(context, file, "application/json")
                            }
                        },
                        onImportJson = {
                            importLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                        onGenerateWpsPdf = { title, notes ->
                            if (!uiState.isPro) {
                                viewModel.openPaywall()
                            } else {
                                scope.launch {
                                    val file = viewModel.createWpsPdfFile(title, notes)
                                    shareFile(context, file, "application/pdf")
                                    viewModel.postSnackbar(wpsReadyMsg)
                                }
                            }
                        },
                        onToggleAuditPass = viewModel::setAuditPassed,
                        onOpenPaywall = viewModel::openPaywall,
                    )

                    BeadCheckTab.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetDynamicColor = viewModel::setDynamicColor,
                        onToggleGloveMode = viewModel::toggleGloveMode,
                        onToggleUnits = viewModel::toggleUnitSystem,
                        onSetLanguageTag = viewModel::setLanguageTag,
                        onSetQaPreviewPro = viewModel::setQaPreviewPro,
                        onOpenPaywall = viewModel::openPaywall,
                        onRestorePurchases = viewModel::restorePurchases,
                        onSignInGoogle = viewModel::signInWithGoogle,
                        onSignOut = viewModel::signOut,
                        onSyncNow = viewModel::syncNow,
                    )
                }
            }

            if (uiState.showPaywall) {
                ProPaywallSheet(
                    billingState = uiState.billing,
                    onDismiss = viewModel::dismissPaywall,
                    onPurchase = viewModel::launchBilling,
                    onRestore = viewModel::restorePurchases,
                )
            }
        }
    }
}

@Composable
private fun BeadCheckTopBar(
    uiState: BeadCheckUiState,
    onToggleGlove: () -> Unit,
    onToggleUnits: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopBadgeChip(
                    label = if (uiState.prefs.unitSystem == UnitSystem.IMPERIAL) "IMP" else "MET",
                    active = false,
                    onClick = onToggleUnits,
                    modifier = Modifier.testTag("btn_toggle_units"),
                )
                TopBadgeChip(
                    label = if (uiState.prefs.shopGloveMode) {
                        stringResource(R.string.glove_mode_on)
                    } else {
                        stringResource(R.string.glove_mode_label)
                    },
                    active = uiState.prefs.shopGloveMode,
                    onClick = onToggleGlove,
                    modifier = Modifier.testTag("btn_toggle_glove"),
                )
                TopBadgeChip(
                    label = if (uiState.isPro) {
                        stringResource(R.string.pro_badge)
                    } else {
                        stringResource(R.string.free_badge)
                    },
                    active = uiState.isPro,
                    onClick = onOpenPaywall,
                    modifier = Modifier.testTag("btn_tier_badge"),
                )
            }
        }
    }
}

@Composable
private fun TopBadgeChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun shareFile(context: Context, file: File, mimeType: String) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, file.name).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
