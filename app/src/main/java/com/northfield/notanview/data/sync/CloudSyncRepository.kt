package com.northfield.notanview.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.notanview.BuildConfig
import com.northfield.notanview.data.local.PigmentCardEntity
import com.northfield.notanview.data.local.StudioPreferences
import com.northfield.notanview.data.local.ValueStudyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val userUid: String? = null,
    val userEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncSummary: String? = null,
    val lastError: String? = null,
)

class CloudSyncRepository(private val context: Context) {
    private val mutableAuthState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = mutableAuthState.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val hasFirebase = FirebaseApp.getApps(context).isNotEmpty()
        if (!hasFirebase) {
            mutableAuthState.value = CloudAuthState(isFirebaseConfigured = false)
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        mutableAuthState.value = mutableAuthState.value.copy(
            isFirebaseConfigured = true,
            userUid = user?.uid,
            userEmail = user?.email,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Cloud services unavailable in offline build"))
        }
        val webClientIdRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
        if (webClientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Google OAuth client not configured yet"))
        }

        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val authCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth = getTenantAuth() ?: error("FirebaseAuth unavailable")
                val authResult = auth.signInWithCredential(authCred).await()
                val email = authResult.user?.email ?: authResult.user?.uid ?: "Signed in"
                refreshAuthSnapshot()
                email
            } else {
                error("Unsupported credential type")
            }
        }.onFailure { err ->
            mutableAuthState.value = mutableAuthState.value.copy(lastError = err.message)
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthSnapshot()
    }

    suspend fun syncAll(
        studies: List<ValueStudyEntity>,
        pigments: List<PigmentCardEntity>,
        preferences: StudioPreferences,
    ): Result<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Cloud sync unavailable offline"))
        }
        val uid = getTenantAuth()?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in to sync sketchbook"))

        mutableAuthState.value = mutableAuthState.value.copy(isSyncing = true, lastError = null)
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
            val userRoot = db.collection("users").document(uid)

            for (study in studies) {
                val payload = mapOf(
                    "id" to study.id,
                    "title" to study.title,
                    "modeName" to study.modeName,
                    "thresholdPercent" to study.thresholdPercent,
                    "stepCount" to study.stepCount,
                    "reticleName" to study.reticleName,
                    "cropName" to study.cropName,
                    "lightPercent" to study.lightPercent,
                    "midtonePercent" to study.midtonePercent,
                    "shadowPercent" to study.shadowPercent,
                    "contrastScore" to study.contrastScore,
                    "createdAtEpochMs" to study.createdAtEpochMs,
                )
                userRoot.collection("records").document("sketch_studies")
                    .collection("items").document(study.id)
                    .set(payload)
                    .await()
                if (!study.critiqueJson.isNullOrBlank()) {
                    userRoot.collection("ai_history").document(study.id)
                        .set(mapOf("studyId" to study.id, "critiqueJson" to study.critiqueJson))
                        .await()
                }
            }

            for (card in pigments) {
                val payload = mapOf(
                    "id" to card.id,
                    "spotTitle" to card.spotTitle,
                    "medium" to card.medium,
                    "mixFormula" to card.mixFormula,
                    "paperNotes" to card.paperNotes,
                    "valueRangeTag" to card.valueRangeTag,
                    "createdAtEpochMs" to card.createdAtEpochMs,
                )
                userRoot.collection("records").document("pigment_palettes")
                    .collection("items").document(card.id)
                    .set(payload)
                    .await()
            }

            userRoot.collection("preferences").document("studio").set(
                mapOf(
                    "sunlightBoost" to preferences.sunlightBoost,
                    "dynamicColor" to preferences.dynamicColor,
                    "volumeShutterEnabled" to preferences.volumeShutterEnabled,
                    "customSteps" to preferences.customSteps,
                ),
            ).await()

            userRoot.collection("backups").document("latest").set(
                mapOf(
                    "studyCount" to studies.size,
                    "pigmentCount" to pigments.size,
                    "updatedAtEpochMs" to System.currentTimeMillis(),
                ),
            ).await()

            studies.size to pigments.size
        }.onSuccess { (sCount, pCount) ->
            mutableAuthState.value = mutableAuthState.value.copy(
                isSyncing = false,
                lastSyncSummary = "$sCount studies / $pCount pigments",
            )
        }.onFailure { err ->
            mutableAuthState.value = mutableAuthState.value.copy(
                isSyncing = false,
                lastError = err.message,
            )
        }
    }

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()
}
