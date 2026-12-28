package com.northfield.beadcheck.ui.screens

import android.app.Activity
import com.northfield.beadcheck.data.local.WeldRecipeEntity
import com.northfield.beadcheck.data.local.WelderMachineEntity
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.ThemeMode
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess

data class SetupMatrixActions(
    val onSelectProcess: (WeldProcess) -> Unit = {},
    val onSelectMaterial: (BaseMaterial) -> Unit = {},
    val onSelectThickness: (PlateThickness) -> Unit = {},
    val onSelectJoint: (JointType) -> Unit = {},
    val onSelectPosition: (WeldPosition) -> Unit = {},
    val onSelectStickRod: (StickRodSpec) -> Unit = {},
    val onSelectBrand: (MachineBrand) -> Unit = {},
    val onSaveRecipe: (String) -> Unit = {},
    val onExportCsv: () -> Unit = {},
    val onExportWpsPdf: () -> Unit = {},
)

data class ShopFleetActions(
    val onAddMachine: (String, MachineBrand, Int) -> Unit = { _, _, _ -> },
    val onSelectMachine: (WelderMachineEntity) -> Unit = {},
    val onDeleteMachine: (String) -> Unit = {},
    val onLoadRecipe: (WeldRecipeEntity) -> Unit = {},
    val onDeleteRecipe: (String) -> Unit = {},
    val onExportJson: () -> Unit = {},
    val onImportJson: () -> Unit = {},
    val onGenerateWpsPdf: (String, String) -> Unit = { _, _ -> },
    val onToggleAuditPass: (String, Boolean) -> Unit = { _, _ -> },
    val onOpenPaywall: () -> Unit = {},
)

data class SettingsActions(
    val onSetThemeMode: (ThemeMode) -> Unit = {},
    val onSetDynamicColor: (Boolean) -> Unit = {},
    val onToggleGloveMode: () -> Unit = {},
    val onToggleUnits: () -> Unit = {},
    val onSetLanguageTag: (String) -> Unit = {},
    val onSetQaPreviewPro: (Boolean) -> Unit = {},
    val onOpenPaywall: () -> Unit = {},
    val onRestorePurchases: () -> Unit = {},
    val onSignInGoogle: (Activity) -> Unit = {},
    val onSignOut: () -> Unit = {},
    val onSyncNow: () -> Unit = {},
)
