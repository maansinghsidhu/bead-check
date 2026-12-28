package com.northfield.beadcheck.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.beadcheck.BeadCheckApplication
import com.northfield.beadcheck.data.ai.BeadCriticAiRepository
import com.northfield.beadcheck.data.billing.BillingUiState
import com.northfield.beadcheck.data.local.BeadAuditEntity
import com.northfield.beadcheck.data.local.BeadCheckDatabase
import com.northfield.beadcheck.data.local.WeldRecipeEntity
import com.northfield.beadcheck.data.local.WelderMachineEntity
import com.northfield.beadcheck.data.prefs.ShopPreferences
import com.northfield.beadcheck.data.prefs.ShopPreferencesRepository
import com.northfield.beadcheck.data.sync.CloudSyncRepository
import com.northfield.beadcheck.data.sync.CloudSyncState
import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.export.WeldExportFormatter
import com.northfield.beadcheck.domain.export.WpsPdfGenerator
import com.northfield.beadcheck.domain.model.AiBeadCritique
import com.northfield.beadcheck.domain.model.BaseMaterial
import com.northfield.beadcheck.domain.model.BeadProfileSimulation
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.domain.model.MachineBrand
import com.northfield.beadcheck.domain.model.PlateThickness
import com.northfield.beadcheck.domain.model.StickRodSpec
import com.northfield.beadcheck.domain.model.ThemeMode
import com.northfield.beadcheck.domain.model.TravelSpeed
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldPosition
import com.northfield.beadcheck.domain.model.WeldProcess
import com.northfield.beadcheck.domain.model.WeldSetupInput
import com.northfield.beadcheck.widget.BeadCheckGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

enum class BeadCheckTab {
    MATRIX,
    TUNER,
    CRITIC,
    FLEET,
    SETTINGS,
}

data class BeadCheckUiState(
    val prefs: ShopPreferences = ShopPreferences(),
    val params: WeldParameters = WeldParameterEngine.calculate(WeldSetupInput()),
    val simulation: BeadProfileSimulation = WeldParameterEngine.simulateBeadProfile(WeldSetupInput()),
    val billing: BillingUiState = BillingUiState(),
    val isPro: Boolean = false,
    val machines: List<WelderMachineEntity> = emptyList(),
    val recipes: List<WeldRecipeEntity> = emptyList(),
    val audits: List<BeadAuditEntity> = emptyList(),
    val syncState: CloudSyncState = CloudSyncState(),
    val latestCritique: AiBeadCritique? = null,
    val isAnalyzingBead: Boolean = false,
    val selectedTab: BeadCheckTab = BeadCheckTab.MATRIX,
    val showPaywall: Boolean = false,
    val snackbarEvent: String? = null,
)

class BeadCheckViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val prefsRepo = ShopPreferencesRepository(application)
    private val dao = BeadCheckDatabase.getInstance(application).beadCheckDao()
    private val billingRepo = (application as BeadCheckApplication).billingRepository
    private val aiRepo = BeadCriticAiRepository(application)
    private val syncRepo = CloudSyncRepository(application, dao)

    private val initialTab = savedStateHandle.get<String>("selected_tab")
        ?.let { runCatching { BeadCheckTab.valueOf(it) }.getOrNull() }
        ?: BeadCheckTab.MATRIX
    private val selectedTab = MutableStateFlow(initialTab)
    private val showPaywall = MutableStateFlow(savedStateHandle.get<Boolean>("show_paywall") ?: false)
    private val latestCritique = MutableStateFlow<AiBeadCritique?>(null)
    private val isAnalyzing = MutableStateFlow(false)
    private val snackbarEvent = MutableStateFlow<String?>(null)

    private val transientFlow: Flow<TransientUi> = combine(
        selectedTab,
        showPaywall,
        latestCritique,
        isAnalyzing,
        snackbarEvent,
    ) { tab, paywall, critique, analyzing, snack ->
        TransientUi(tab, paywall, critique, analyzing, snack)
    }

    private val dataFlow: Flow<PersistedUi> = combine(
        prefsRepo.preferencesFlow,
        billingRepo.billingState,
        dao.observeMachines(),
        dao.observeRecipes(),
        dao.observeAudits(),
    ) { prefs, billing, machines, recipes, audits ->
        PersistedUi(prefs, billing, machines, recipes, audits)
    }

    val uiState: StateFlow<BeadCheckUiState> = combine(
        dataFlow,
        syncRepo.syncState,
        transientFlow,
    ) { persisted: PersistedUi, sync: CloudSyncState, ui: TransientUi ->
        val setup = persisted.prefs.setupInput
        val isPro = persisted.billing.isPlayProActive || persisted.prefs.qaPreviewPro
        BeadCheckUiState(
            prefs = persisted.prefs,
            params = WeldParameterEngine.calculate(setup),
            simulation = WeldParameterEngine.simulateBeadProfile(setup),
            billing = persisted.billing,
            isPro = isPro,
            machines = persisted.machines,
            recipes = persisted.recipes,
            audits = persisted.audits,
            syncState = sync,
            latestCritique = ui.critique,
            isAnalyzingBead = ui.analyzing,
            selectedTab = ui.tab,
            showPaywall = ui.paywall,
            snackbarEvent = ui.snack,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BeadCheckUiState(),
    )

    init {
        syncRepo.refreshAuthState()
    }

    fun selectTab(tab: BeadCheckTab) {
        selectedTab.value = tab
        savedStateHandle["selected_tab"] = tab.name
    }

    fun handleLaunchIntentAction(action: String?) {
        when (action) {
            "com.northfield.beadcheck.ACTION_OPEN_MATRIX_MIG" -> {
                selectTab(BeadCheckTab.MATRIX)
                selectProcess(WeldProcess.GMAW)
            }
            "com.northfield.beadcheck.ACTION_OPEN_MATRIX_TIG" -> {
                selectTab(BeadCheckTab.MATRIX)
                selectProcess(WeldProcess.GTAW)
            }
            "com.northfield.beadcheck.ACTION_OPEN_CRITIC" -> {
                selectTab(BeadCheckTab.CRITIC)
            }
        }
    }

    fun openPaywall() {
        showPaywall.value = true
        savedStateHandle["show_paywall"] = true
    }

    fun dismissPaywall() {
        showPaywall.value = false
        savedStateHandle["show_paywall"] = false
    }

    fun clearSnackbar() {
        snackbarEvent.value = null
    }

    fun postSnackbar(msg: String) {
        snackbarEvent.value = msg
    }

    fun onResumeRefresh() {
        billingRepo.refreshPurchases()
        syncRepo.refreshAuthState()
    }

    fun selectProcess(process: WeldProcess) = updateSetup { it.copy(process = process) }

    fun selectMaterial(material: BaseMaterial) = updateSetup { it.copy(material = material) }

    fun selectThickness(thickness: PlateThickness) = updateSetup { it.copy(thickness = thickness) }

    fun selectJoint(jointType: JointType) = updateSetup { it.copy(jointType = jointType) }

    fun selectPosition(position: WeldPosition) = updateSetup { it.copy(position = position) }

    fun selectStickRod(stickRod: StickRodSpec) = updateSetup { it.copy(stickRod = stickRod) }

    fun selectMachineBrand(brand: MachineBrand) = updateSetup { it.copy(machineBrand = brand) }

    fun updateVoltageTrim(volts: Float) = updateSetup {
        val snapped = (volts * 10f).toInt() / 10f
        it.copy(voltageTrimVolts = snapped.coerceIn(-4.0f, 4.0f))
    }

    fun updateWireTrim(pct: Float) = updateSetup {
        it.copy(wireOrAmpTrimPct = pct.coerceIn(-25f, 25f))
    }

    fun updateTravelSpeed(speed: TravelSpeed) = updateSetup { it.copy(travelSpeed = speed) }

    fun resetTrim() = updateSetup {
        it.copy(voltageTrimVolts = 0f, wireOrAmpTrimPct = 0f, travelSpeed = TravelSpeed.NOMINAL)
    }

    private fun updateSetup(transform: (WeldSetupInput) -> WeldSetupInput) {
        viewModelScope.launch {
            val current = prefsRepo.getSnapshot().setupInput
            val next = transform(current)
            prefsRepo.saveSetupInput(next)
            BeadCheckGlanceWidget.refreshAll(getApplication())
        }
    }

    fun toggleGloveMode() {
        viewModelScope.launch {
            val current = prefsRepo.getSnapshot().shopGloveMode
            prefsRepo.setShopGloveMode(!current)
        }
    }

    fun toggleUnitSystem() {
        viewModelScope.launch {
            val current = prefsRepo.getSnapshot().unitSystem
            val next = if (current == UnitSystem.IMPERIAL) UnitSystem.METRIC else UnitSystem.IMPERIAL
            prefsRepo.setUnitSystem(next)
            BeadCheckGlanceWidget.refreshAll(getApplication())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setQaPreviewPro(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setQaPreviewPro(enabled) }
    }

    fun setLanguageTag(tag: String) {
        viewModelScope.launch {
            prefsRepo.setLanguageTag(tag)
            val locales = if (tag.isBlank()) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(tag)
            }
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    fun saveRecipe(title: String, notes: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val state = uiState.value
            val setup = state.prefs.setupInput
            val p = state.params
            val cleanTitle = title.trim().ifBlank {
                "${setup.process.name} ${setup.thickness.imperialLabel} ${setup.jointType.name}"
            }
            dao.upsertRecipe(
                WeldRecipeEntity(
                    id = "rec_${System.currentTimeMillis()}",
                    title = cleanTitle,
                    processName = setup.process.name,
                    materialName = setup.material.name,
                    thicknessName = setup.thickness.name,
                    jointName = setup.jointType.name,
                    positionName = setup.position.name,
                    stickRodName = setup.stickRod.name,
                    voltageTrimVolts = setup.voltageTrimVolts,
                    wireOrAmpTrimPct = setup.wireOrAmpTrimPct,
                    travelSpeedName = setup.travelSpeed.name,
                    targetAmps = p.targetAmps,
                    targetVolts = p.targetVolts,
                    wireFeedIpm = p.wireFeedIpm,
                    gasCfh = p.gasCfh,
                    notes = notes.trim(),
                    createdAtMs = System.currentTimeMillis(),
                ),
            )
            snackbarEvent.value = "saved_recipe"
        }
    }

    fun loadRecipe(recipe: WeldRecipeEntity) {
        val backup = recipe.toBackup()
        updateSetup { current ->
            current.copy(
                process = backup.process,
                material = backup.material,
                thickness = backup.thickness,
                jointType = backup.jointType,
                position = backup.position,
                stickRod = backup.stickRod,
                voltageTrimVolts = backup.voltageTrimVolts,
                wireOrAmpTrimPct = backup.wireOrAmpTrimPct,
                travelSpeed = backup.travelSpeed,
            )
        }
        selectedTab.value = BeadCheckTab.MATRIX
    }

    fun deleteRecipe(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteRecipe(id)
        }
    }

    fun addMachine(name: String, brand: MachineBrand, maxAmps: Int) {
        val state = uiState.value
        if (!state.isPro && state.machines.isNotEmpty()) {
            showPaywall.value = true
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val id = "mac_${System.currentTimeMillis()}"
            dao.upsertMachine(
                WelderMachineEntity(
                    id = id,
                    name = name.trim().ifBlank { "${brand.displayName} $maxAmps A" },
                    brandName = brand.name,
                    maxAmps = maxAmps.coerceIn(90, 500),
                    maxVolts = 32.0,
                    supportedProcessesCsv = "GMAW,GTAW,SMAW,FCAW",
                    isActive = false,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
            dao.setActiveMachine(id)
            selectMachineBrand(brand)
        }
    }

    fun setActiveMachine(machine: WelderMachineEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.setActiveMachine(machine.id)
            selectMachineBrand(machine.brandEnum())
        }
    }

    fun deleteMachine(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMachine(id)
        }
    }

    fun runBeadCritique(imageUri: Uri?) {
        val state = uiState.value
        if (!state.isPro) {
            showPaywall.value = true
            return
        }
        viewModelScope.launch {
            isAnalyzing.value = true
            val result = aiRepo.analyzeBeadPhoto(imageUri, state.prefs.setupInput)
            latestCritique.value = result
            withContext(Dispatchers.IO) {
                dao.upsertAudit(
                    BeadAuditEntity(
                        id = result.id,
                        defectTitle = result.defectTitle,
                        severity = result.severity,
                        summary = result.summary,
                        voltageDeltaVolts = result.voltageDeltaVolts,
                        wireSpeedDeltaIpm = result.wireSpeedDeltaIpm,
                        travelSpeedAdvice = result.travelSpeedAdvice,
                        gasFlowCfh = result.gasFlowCfh,
                        techniqueFix = result.techniqueFix,
                        passed = false,
                        isOfflinePreview = result.isOfflinePreview,
                        createdAtMs = result.timestampMs,
                    ),
                )
            }
            isAnalyzing.value = false
        }
    }

    fun applyCritiqueFix(critique: AiBeadCritique) {
        updateSetup { current ->
            val nextVolts = (current.voltageTrimVolts + critique.voltageDeltaVolts).coerceIn(-4f, 4f)
            val wirePctDelta = (critique.wireSpeedDeltaIpm / 12f).coerceIn(-15f, 15f)
            val nextWire = (current.wireOrAmpTrimPct + wirePctDelta).coerceIn(-25f, 25f)
            current.copy(
                voltageTrimVolts = (nextVolts * 10f).toInt() / 10f,
                wireOrAmpTrimPct = nextWire,
            )
        }
        snackbarEvent.value = "fix_applied"
    }

    fun setAuditPassed(id: String, passed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.setAuditPassed(id, passed)
        }
    }

    suspend fun createSetupCsvFile(): File = withContext(Dispatchers.IO) {
        val state = uiState.value
        val dir = File(getApplication<Application>().cacheDir, "wps_exports").apply { mkdirs() }
        val file = File(dir, "beadcheck_setup_${System.currentTimeMillis()}.csv")
        val csv = WeldExportFormatter.formatSetupCsv(
            title = "${state.prefs.setupInput.process.name}_${state.prefs.setupInput.thickness.imperialLabel}",
            input = state.prefs.setupInput,
            params = state.params,
        )
        file.writeText(csv)
        file
    }

    suspend fun createJsonBackupFile(): File = withContext(Dispatchers.IO) {
        val dir = File(getApplication<Application>().cacheDir, "wps_exports").apply { mkdirs() }
        val file = File(dir, "beadcheck_backup_${System.currentTimeMillis()}.json")
        val backups = dao.getRecipesOnce().map { it.toBackup() }
        file.writeText(WeldExportFormatter.exportRecipesJson(backups))
        file
    }

    suspend fun createWpsPdfFile(title: String, notes: String): File = withContext(Dispatchers.IO) {
        val state = uiState.value
        WpsPdfGenerator.generateWpsCard(
            context = getApplication(),
            recipeTitle = title.ifBlank { "${state.prefs.setupInput.process.name} Procedure" },
            input = state.prefs.setupInput,
            params = state.params,
            units = state.prefs.unitSystem,
            inspectionNotes = notes,
        )
    }

    fun importRecipesFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bytes = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                    readBoundedBytes(stream, WeldExportFormatter.MAX_IMPORT_BYTES + 1)
                }
            }.getOrNull()
            if (bytes == null) {
                snackbarEvent.value = "import_error"
                return@launch
            }
            WeldExportFormatter.parseRecipesJson(bytes)
                .onSuccess { list ->
                    val entities = list.map { r ->
                        WeldRecipeEntity(
                            id = r.id,
                            title = r.title,
                            processName = r.process.name,
                            materialName = r.material.name,
                            thicknessName = r.thickness.name,
                            jointName = r.jointType.name,
                            positionName = r.position.name,
                            stickRodName = r.stickRod.name,
                            voltageTrimVolts = r.voltageTrimVolts,
                            wireOrAmpTrimPct = r.wireOrAmpTrimPct,
                            travelSpeedName = r.travelSpeed.name,
                            targetAmps = r.targetAmps,
                            targetVolts = r.targetVolts,
                            wireFeedIpm = r.wireFeedIpm,
                            gasCfh = r.gasCfh,
                            notes = r.notes,
                            createdAtMs = r.createdAtMs,
                        )
                    }
                    dao.upsertRecipes(entities)
                    snackbarEvent.value = "imported:${entities.size}"
                }
                .onFailure {
                    snackbarEvent.value = "import_error"
                }
        }
    }

    fun launchBilling(activity: Activity, productId: String) {
        billingRepo.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepo.refreshPurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            syncRepo.signInWithGoogle(activity)
                .onFailure { snackbarEvent.value = it.message ?: "Sign-in unavailable" }
        }
    }

    fun signOut() {
        syncRepo.signOut()
    }

    fun syncNow() {
        viewModelScope.launch {
            syncRepo.syncAll()
        }
    }

    private fun readBoundedBytes(stream: java.io.InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (out.size() < maxBytes) {
            val read = stream.read(buf, 0, minOf(buf.size, maxBytes - out.size()))
            if (read <= 0) break
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private data class TransientUi(
        val tab: BeadCheckTab,
        val paywall: Boolean,
        val critique: AiBeadCritique?,
        val analyzing: Boolean,
        val snack: String?,
    )

    private data class PersistedUi(
        val prefs: ShopPreferences,
        val billing: BillingUiState,
        val machines: List<WelderMachineEntity>,
        val recipes: List<WeldRecipeEntity>,
        val audits: List<BeadAuditEntity>,
    )
}
