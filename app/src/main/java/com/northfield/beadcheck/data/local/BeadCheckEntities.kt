package com.northfield.beadcheck.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.SavedRecipeBackup
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess

@Entity(tableName = "welder_machines")
data class WelderMachineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brandName: String,
    val maxAmps: Int,
    val maxVolts: Double,
    val supportedProcessesCsv: String,
    val isActive: Boolean,
    val updatedAtMs: Long,
) {
    fun brandEnum(): MachineBrand = runCatching { MachineBrand.valueOf(brandName) }.getOrDefault(MachineBrand.MILLER)
}

@Entity(tableName = "weld_recipes")
data class WeldRecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val processName: String,
    val materialName: String,
    val thicknessName: String,
    val jointName: String,
    val positionName: String,
    val stickRodName: String,
    val voltageTrimVolts: Float,
    val wireOrAmpTrimPct: Float,
    val travelSpeedName: String,
    val targetAmps: Int,
    val targetVolts: Double,
    val wireFeedIpm: Int,
    val gasCfh: Int,
    val notes: String,
    val createdAtMs: Long,
) {
    fun toBackup(): SavedRecipeBackup = SavedRecipeBackup(
        id = id,
        title = title,
        process = runCatching { WeldProcess.valueOf(processName) }.getOrDefault(WeldProcess.GMAW),
        material = runCatching { BaseMaterial.valueOf(materialName) }.getOrDefault(BaseMaterial.MILD_STEEL),
        thickness = runCatching { PlateThickness.valueOf(thicknessName) }.getOrDefault(PlateThickness.IN_1_8),
        jointType = runCatching { JointType.valueOf(jointName) }.getOrDefault(JointType.FILLET),
        position = runCatching { WeldPosition.valueOf(positionName) }.getOrDefault(WeldPosition.FLAT),
        stickRod = runCatching { StickRodSpec.valueOf(stickRodName) }.getOrDefault(StickRodSpec.E7018),
        voltageTrimVolts = voltageTrimVolts,
        wireOrAmpTrimPct = wireOrAmpTrimPct,
        travelSpeed = runCatching { TravelSpeed.valueOf(travelSpeedName) }.getOrDefault(TravelSpeed.NOMINAL),
        targetAmps = targetAmps,
        targetVolts = targetVolts,
        wireFeedIpm = wireFeedIpm,
        gasCfh = gasCfh,
        notes = notes,
        createdAtMs = createdAtMs,
    )
}

@Entity(tableName = "bead_audits")
data class BeadAuditEntity(
    @PrimaryKey val id: String,
    val defectTitle: String,
    val severity: String,
    val summary: String,
    val voltageDeltaVolts: Float,
    val wireSpeedDeltaIpm: Int,
    val travelSpeedAdvice: String,
    val gasFlowCfh: Int,
    val techniqueFix: String,
    val passed: Boolean,
    val isOfflinePreview: Boolean,
    val createdAtMs: Long,
)
