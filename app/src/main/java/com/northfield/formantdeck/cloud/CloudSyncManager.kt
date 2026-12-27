package com.northfield.formantdeck.cloud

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
import com.google.firebase.firestore.SetOptions
import com.northfield.formantdeck.BuildConfig
import com.northfield.formantdeck.data.FormantDao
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
    val lastSyncedAtMs: Long? = null,
    val statusMessage: String? = null,
)

class CloudSyncManager(
    private val context: Context,
    private val dao: FormantDao,
) {
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val configured = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!configured) {
            _state.value = CloudSyncState(isFirebaseConfigured = false)
            return
        }
        val auth = runCatching {
            FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
        }.getOrNull()
        val user = auth?.currentUser
        _state.value = _state.value.copy(
            isFirebaseConfigured = true,
            signedInEmail = user?.email,
            signedInUid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activity: Activity) = withContext(Dispatchers.IO) {
        val configured = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!configured) {
            _state.value = _state.value.copy(
                statusMessage = "Cloud sync operates in Local Preview mode when Firebase config is absent.",
            )
            return@withContext
        }
        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            _state.value = _state.value.copy(
                statusMessage = "Google OAuth web client ID not provisioned yet; offline mode remains active.",
            )
            return@withContext
        }
        val webClientId = context.getString(webClientIdRes)
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth = FirebaseAuth.getInstance().apply {
                    tenantId = BuildConfig.FIREBASE_TENANT_ID
                }
                val authResult = auth.signInWithCredential(firebaseCred).await()
                _state.value = _state.value.copy(
                    signedInEmail = authResult.user?.email,
                    signedInUid = authResult.user?.uid,
                    statusMessage = "Signed in for Pro cloud sync.",
                )
            }
        }.onFailure { err ->
            _state.value = _state.value.copy(
                statusMessage = err.localizedMessage ?: "Google sign-in canceled.",
            )
        }
    }

    fun signOut() {
        runCatching {
            FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }.signOut()
        }
        _state.value = _state.value.copy(
            signedInEmail = null,
            signedInUid = null,
            statusMessage = "Signed out. All local decks remain stored offline.",
        )
    }

    suspend fun syncNow() = withContext(Dispatchers.IO) {
        val configured = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        val auth = if (configured) {
            runCatching { FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID } }.getOrNull()
        } else {
            null
        }
        val uid = auth?.currentUser?.uid
        if (!configured || uid.isNullOrBlank()) {
            _state.value = _state.value.copy(
                statusMessage = "Sign in with Google in Pro Sync to push decks to Firestore.",
            )
            return@withContext
        }

        _state.value = _state.value.copy(isSyncing = true, statusMessage = "Syncing with Firestore...")
        runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val progressCount = pushDrillProgress(db, uid)
            val takesCount = pushShadowingTakes(db, uid)
            pushCustomPairs(db, uid)

            _state.value = _state.value.copy(
                isSyncing = false,
                lastSyncedAtMs = System.currentTimeMillis(),
                statusMessage = "Synced $progressCount drills & $takesCount shadowing takes.",
            )
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = "Sync skipped: ${err.localizedMessage ?: "network unavailable"}",
            )
        }
    }

    private suspend fun pushDrillProgress(db: FirebaseFirestore, uid: String): Int {
        val progressList = dao.getAllDrillProgress()
        progressList.forEach { item ->
            db.collection("users").document(uid)
                .collection("records").document("ipa_drill_progress")
                .collection("items").document(item.pairId)
                .set(
                    mapOf(
                        "pairId" to item.pairId,
                        "attempts" to item.attempts,
                        "correct" to item.correct,
                        "streak" to item.streak,
                        "lastReviewedAtMs" to item.lastReviewedAtMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
        return progressList.size
    }

    private suspend fun pushShadowingTakes(db: FirebaseFirestore, uid: String): Int {
        val takesList = dao.getAllShadowingTakes()
        takesList.forEach { take ->
            db.collection("users").document(uid)
                .collection("records").document("shadowing_decks")
                .collection("items").document(take.id)
                .set(
                    mapOf(
                        "id" to take.id,
                        "deckTitle" to take.deckTitle,
                        "targetIpa" to take.targetIpa,
                        "targetWord" to take.targetWord,
                        "loopStartFraction" to take.loopStartFraction,
                        "loopEndFraction" to take.loopEndFraction,
                        "playbackSpeed" to take.playbackSpeed,
                        "estimatedF1Hz" to take.estimatedF1Hz,
                        "estimatedF2Hz" to take.estimatedF2Hz,
                        "aiEvaluationSummary" to take.aiEvaluationSummary,
                        "createdAtMs" to take.createdAtMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
        return takesList.size
    }

    private suspend fun pushCustomPairs(db: FirebaseFirestore, uid: String) {
        dao.getAllCustomMinimalPairs().forEach { pair ->
            db.collection("users").document(uid)
                .collection("records").document("custom_minimal_pairs")
                .collection("items").document(pair.id)
                .set(
                    mapOf(
                        "id" to pair.id,
                        "languageFamily" to pair.languageFamily,
                        "contrastLabel" to pair.contrastLabel,
                        "wordA" to pair.wordA,
                        "ipaA" to pair.ipaA,
                        "wordB" to pair.wordB,
                        "ipaB" to pair.ipaB,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }
}
