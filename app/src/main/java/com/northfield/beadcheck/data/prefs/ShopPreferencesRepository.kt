package com.northfield.beadcheck.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.ThemeMode
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.shopDataStore: DataStore<Preferences> by preferencesDataStore(name = "beadcheck_shop_prefs")

data class ShopPreferences(
    val setupInput: WeldSetupInput = WeldSetupInput(),
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val shopGloveMode: Boolean = false,
    val qaPreviewPro: Boolean = false,
    val languageTag: String = "",
)

class ShopPreferencesRepository(private val context: Context) {
    private object Keys {
        val process = stringPreferencesKey("setup_process")
        val material = stringPreferencesKey("setup_material")
        val thickness = stringPreferencesKey("setup_thickness")
        val joint = stringPreferencesKey("setup_joint")
        val position = stringPreferencesKey("setup_position")
        val stickRod = stringPreferencesKey("setup_stick_rod")
        val machineBrand = stringPreferencesKey("setup_machine_brand")
        val voltageTrim = floatPreferencesKey("setup_voltage_trim")
        val wireTrim = floatPreferencesKey("setup_wire_trim")
        val travelSpeed = stringPreferencesKey("setup_travel_speed")
        val unitSystem = stringPreferencesKey("unit_system")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val shopGloveMode = booleanPreferencesKey("shop_glove_mode")
        val qaPreviewPro = booleanPreferencesKey("qa_preview_pro")
        val languageTag = stringPreferencesKey("language_tag")
    }

    val preferencesFlow: Flow<ShopPreferences> = context.shopDataStore.data
        .map { prefs -> prefs.toShopPreferences() }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): ShopPreferences = withContext(Dispatchers.IO) {
        context.shopDataStore.data.first().toShopPreferences()
    }

    suspend fun saveSetupInput(input: WeldSetupInput) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { prefs ->
                prefs[Keys.process] = input.process.name
                prefs[Keys.material] = input.material.name
                prefs[Keys.thickness] = input.thickness.name
                prefs[Keys.joint] = input.jointType.name
                prefs[Keys.position] = input.position.name
                prefs[Keys.stickRod] = input.stickRod.name
                prefs[Keys.machineBrand] = input.machineBrand.name
                prefs[Keys.voltageTrim] = input.voltageTrimVolts
                prefs[Keys.wireTrim] = input.wireOrAmpTrimPct
                prefs[Keys.travelSpeed] = input.travelSpeed.name
            }
        }
    }

    suspend fun setUnitSystem(unitSystem: UnitSystem) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.unitSystem] = unitSystem.name }
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.themeMode] = themeMode.name }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.dynamicColor] = enabled }
        }
    }

    suspend fun setShopGloveMode(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.shopGloveMode] = enabled }
        }
    }

    suspend fun setQaPreviewPro(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.qaPreviewPro] = enabled }
        }
    }

    suspend fun setLanguageTag(tag: String) {
        withContext(Dispatchers.IO) {
            context.shopDataStore.edit { it[Keys.languageTag] = tag }
        }
    }

    private fun Preferences.toShopPreferences(): ShopPreferences {
        val setup = WeldSetupInput(
            process = parseEnum(this[Keys.process], WeldProcess.GMAW),
            material = parseEnum(this[Keys.material], BaseMaterial.MILD_STEEL),
            thickness = parseEnum(this[Keys.thickness], PlateThickness.IN_1_8),
            jointType = parseEnum(this[Keys.joint], JointType.FILLET),
            position = parseEnum(this[Keys.position], WeldPosition.FLAT),
            stickRod = parseEnum(this[Keys.stickRod], StickRodSpec.E7018),
            machineBrand = parseEnum(this[Keys.machineBrand], MachineBrand.MILLER),
            voltageTrimVolts = this[Keys.voltageTrim] ?: 0f,
            wireOrAmpTrimPct = this[Keys.wireTrim] ?: 0f,
            travelSpeed = parseEnum(this[Keys.travelSpeed], TravelSpeed.NOMINAL),
        )
        return ShopPreferences(
            setupInput = setup,
            unitSystem = parseEnum(this[Keys.unitSystem], UnitSystem.IMPERIAL),
            themeMode = parseEnum(this[Keys.themeMode], ThemeMode.SYSTEM),
            dynamicColor = this[Keys.dynamicColor] ?: false,
            shopGloveMode = this[Keys.shopGloveMode] ?: false,
            qaPreviewPro = this[Keys.qaPreviewPro] ?: false,
            languageTag = this[Keys.languageTag] ?: "",
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
