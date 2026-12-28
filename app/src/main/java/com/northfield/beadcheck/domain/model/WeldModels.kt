package com.northfield.beadcheck.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class WeldProcess {
    GMAW,
    GTAW,
    SMAW,
    FCAW,
}

@Serializable
enum class BaseMaterial {
    MILD_STEEL,
    STAINLESS_STEEL,
    ALUMINUM,
}

@Serializable
enum class PlateThickness(
    val imperialLabel: String,
    val metricLabel: String,
    val inches: Double,
    val millimeters: Double,
) {
    GA24("24 ga", "0.6 mm", 0.024, 0.6),
    GA20("20 ga", "0.9 mm", 0.036, 0.9),
    GA18("18 ga", "1.2 mm", 0.048, 1.2),
    GA16("16 ga", "1.5 mm", 0.060, 1.5),
    GA14("14 ga", "1.9 mm", 0.075, 1.9),
    IN_1_8("1/8\"", "3.2 mm", 0.125, 3.2),
    IN_3_16("3/16\"", "4.8 mm", 0.188, 4.8),
    IN_1_4("1/4\"", "6.4 mm", 0.250, 6.4),
    IN_3_8("3/8\"", "9.5 mm", 0.375, 9.5),
    IN_1_2("1/2\"", "12.7 mm", 0.500, 12.7),
}

@Serializable
enum class JointType {
    BUTT,
    FILLET,
    LAP,
    CORNER,
}

@Serializable
enum class WeldPosition {
    FLAT,
    HORIZONTAL,
    VERTICAL,
    OVERHEAD,
}

@Serializable
enum class TravelSpeed {
    SLOW,
    NOMINAL,
    FAST,
}

@Serializable
enum class StickRodSpec(val label: String) {
    E6010("E6010"),
    E6011("E6011"),
    E6013("E6013"),
    E7018("E7018"),
}

@Serializable
enum class MachineBrand(val displayName: String) {
    MILLER("Miller"),
    LINCOLN("Lincoln Electric"),
    HOBART("Hobart"),
    ESAB("ESAB"),
    GENERIC("Standard Digital"),
}

@Serializable
enum class UnitSystem {
    IMPERIAL,
    METRIC,
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
enum class BeadRiskStatus {
    OPTIMAL,
    COLD_LAP,
    UNDERCUT,
    BURN_THROUGH,
    HIGH_SPATTER,
}

@Serializable
data class WeldSetupInput(
    val process: WeldProcess = WeldProcess.GMAW,
    val material: BaseMaterial = BaseMaterial.MILD_STEEL,
    val thickness: PlateThickness = PlateThickness.IN_1_8,
    val jointType: JointType = JointType.FILLET,
    val position: WeldPosition = WeldPosition.FLAT,
    val stickRod: StickRodSpec = StickRodSpec.E7018,
    val machineBrand: MachineBrand = MachineBrand.MILLER,
    val voltageTrimVolts: Float = 0f,
    val wireOrAmpTrimPct: Float = 0f,
    val travelSpeed: TravelSpeed = TravelSpeed.NOMINAL,
)

data class WeldParameters(
    val ampsMin: Int,
    val ampsMax: Int,
    val targetAmps: Int,
    val targetVolts: Double,
    val wireFeedIpm: Int,
    val gasCfh: Int,
    val shieldingGas: String,
    val polarity: String,
    val fillerSpec: String,
    val electrodeOrCupSize: String,
    val transferMode: String,
    val passesRecommended: Int,
    val machineDialLabel: String,
    val travelSpeedIpm: Double,
) {
    val wireFeedMetersPerMin: Double get() = wireFeedIpm * 0.0254
    val gasLitersPerMin: Double get() = gasCfh * 0.471947
}

data class BeadProfileSimulation(
    val crownHeightRatio: Float,
    val penetrationRatio: Float,
    val hazWidthRatio: Float,
    val undercutDepthRatio: Float,
    val spatterIntensity: Float,
    val beadWidthRatio: Float,
    val riskStatus: BeadRiskStatus,
)

@Serializable
data class AiBeadCritique(
    val id: String,
    val defectTitle: String,
    val severity: String,
    val summary: String,
    val voltageDeltaVolts: Float,
    val wireSpeedDeltaIpm: Int,
    val travelSpeedAdvice: String,
    val gasFlowCfh: Int,
    val techniqueFix: String,
    val isOfflinePreview: Boolean,
    val timestampMs: Long,
)

@Serializable
data class SavedRecipeBackup(
    val id: String,
    val title: String,
    val process: WeldProcess,
    val material: BaseMaterial,
    val thickness: PlateThickness,
    val jointType: JointType,
    val position: WeldPosition,
    val stickRod: StickRodSpec,
    val voltageTrimVolts: Float,
    val wireOrAmpTrimPct: Float,
    val travelSpeed: TravelSpeed,
    val targetAmps: Int,
    val targetVolts: Double,
    val wireFeedIpm: Int,
    val gasCfh: Int,
    val notes: String = "",
    val createdAtMs: Long,
)

@Serializable
data class WeldBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtMs: Long,
    val recipes: List<SavedRecipeBackup>,
)
