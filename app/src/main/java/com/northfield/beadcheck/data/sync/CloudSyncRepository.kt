package com.northfield.beadcheck.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.beadcheck.BuildConfig
import com.northfield.beadcheck.data.local.BeadAuditEntity
import com.northfield.beadcheck.data.local.BeadCheckDao
import com.northfield.beadcheck.data.local.WeldRecipeEntity
import com.northfield.beadcheck.data.local.WelderMachineEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncStatus: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val dao: BeadCheckDao,
) {
    private val appContext = context.applicationContext
    private val state = MutableStateFlow(CloudSyncState())
    val syncState: StateFlow<CloudSyncState> = state.asStateFlow()

    fun refreshAuthState() {
        val configured = FirebaseApp.getApps(appContext).isNotEmpty()
        if (!configured) {
            state.value = CloudSyncState(isFirebaseConfigured = false)
            return
        }
        runCatching {
            val auth = getTenantAuth()
            val user = auth.currentUser
            state.value = state.value.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }.onFailure {
            state.value = CloudSyncState(isFirebaseConfigured = false)
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Firebase not provisioned in this build"))
        }
        val resId = appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        val serverClientId = if (resId != 0) appContext.getString(resId) else ""
        if (serverClientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing OAuth web client ID"))
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)

            val auth = getTenantAuth()
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in returned null user")
            state.value = state.value.copy(
                isFirebaseConfigured = true,
                signedInEmail = user.email ?: user.uid,
                signedInUid = user.uid,
                lastSyncStatus = "Signed in",
            )
            user.email ?: user.uid
        }
    }

    fun signOut() {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            runCatching { getTenantAuth().signOut() }
        }
        state.value = state.value.copy(
            signedInEmail = null,
            signedInUid = null,
            lastSyncStatus = null,
        )
    }

    suspend fun syncAll(): Result<Int> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Offline preview mode"))
        }
        val auth = runCatching { getTenantAuth() }.getOrNull()
        val uid = auth?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))

        state.value = state.value.copy(isSyncing = true)
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
            val machines = dao.getMachinesOnce()
            val recipes = dao.getRecipesOnce()
            val audits = dao.getAuditsOnce()

            machines.forEach { m ->
                db.collection("users").document(uid)
                    .collection("records").document("welder_machines")
                    .collection("items").document(m.id)
                    .set(m.toFirestoreMap())
                    .await()
            }
            recipes.forEach { r ->
                db.collection("users").document(uid)
                    .collection("records").document("weld_recipes")
                    .collection("items").document(r.id)
                    .set(r.toFirestoreMap())
                    .await()
            }
            audits.forEach { a ->
                db.collection("users").document(uid)
                    .collection("records").document("bead_audits")
                    .collection("items").document(a.id)
                    .set(a.toFirestoreMap())
                    .await()
            }

            val total = machines.size + recipes.size + audits.size
            state.value = state.value.copy(
                isSyncing = false,
                lastSyncStatus = "Synced $total items",
            )
            total
        }.onFailure { err ->
            state.value = state.value.copy(
                isSyncing = false,
                lastSyncStatus = err.message ?: "Sync failed",
            )
        }
    }

    private fun getTenantAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun WelderMachineEntity.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "brandName" to brandName,
        "maxAmps" to maxAmps,
        "maxVolts" to maxVolts,
        "supportedProcessesCsv" to supportedProcessesCsv,
        "isActive" to isActive,
        "updatedAtMs" to updatedAtMs,
    )

    private fun WeldRecipeEntity.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "processName" to processName,
        "materialName" to materialName,
        "thicknessName" to thicknessName,
        "jointName" to jointName,
        "positionName" to positionName,
        "stickRodName" to stickRodName,
        "voltageTrimVolts" to voltageTrimVolts,
        "wireOrAmpTrimPct" to wireOrAmpTrimPct,
        "travelSpeedName" to travelSpeedName,
        "targetAmps" to targetAmps,
        "targetVolts" to targetVolts,
        "wireFeedIpm" to wireFeedIpm,
        "gasCfh" to gasCfh,
        "notes" to notes,
        "createdAtMs" to createdAtMs,
    )

    private fun BeadAuditEntity.toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "defectTitle" to defectTitle,
        "severity" to severity,
        "summary" to summary,
        "voltageDeltaVolts" to voltageDeltaVolts,
        "wireSpeedDeltaIpm" to wireSpeedDeltaIpm,
        "travelSpeedAdvice" to travelSpeedAdvice,
        "gasFlowCfh" to gasFlowCfh,
        "techniqueFix" to techniqueFix,
        "passed" to passed,
        "isOfflinePreview" to isOfflinePreview,
        "createdAtMs" to createdAtMs,
    )
}
