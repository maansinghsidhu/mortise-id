package com.northfield.mortiseid.data.sync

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
import com.northfield.mortiseid.BuildConfig
import com.northfield.mortiseid.data.local.AiInspectionLogEntity
import com.northfield.mortiseid.data.local.EstateWalkthroughEntity
import com.northfield.mortiseid.data.local.FurniturePieceEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseReady: Boolean = false,
    val userUid: String? = null,
    val userEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncSummary: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val _state = MutableStateFlow(CloudAccountState())
    val state: StateFlow<CloudAccountState> = _state.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val apps = FirebaseApp.getApps(context)
        if (apps.isEmpty()) {
            _state.value = CloudAccountState(
                isFirebaseReady = false,
                lastSyncSummary = "Local-first mode (cloud config offline).",
            )
            return
        }
        runCatching {
            val auth = tenantAuth()
            val user = auth.currentUser
            _state.value = CloudAccountState(
                isFirebaseReady = true,
                userUid = user?.uid,
                userEmail = user?.email,
                lastSyncSummary = if (user != null) "Connected (${BuildConfig.FIRESTORE_DATABASE_ID})" else null,
            )
        }.onFailure {
            _state.value = CloudAccountState(isFirebaseReady = false)
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Cloud services unavailable in offline build."))
        }
        val clientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        val webClientId = if (clientIdRes != 0) context.getString(clientIdRes) else ""
        if (webClientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("OAuth client not configured in google-services.json; local ledger active."),
            )
        }

        runCatching {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            require(
                credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            ) {
                "Unsupported Google credential response."
            }
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
            val uid = authResult.user?.uid ?: error("Missing authenticated user ID")
            refreshAuthSnapshot()
            uid
        }
    }

    fun signOut() {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { tenantAuth().signOut() }
        }
        refreshAuthSnapshot()
    }

    suspend fun syncRecordsToCloud(
        walkthroughs: List<EstateWalkthroughEntity>,
        pieces: List<FurniturePieceEntity>,
        aiLogs: List<AiInspectionLogEntity>,
        hourlyRateUsd: Double,
    ): Result<String> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Cloud sync disabled in offline build."))
        }
        val user = tenantAuth().currentUser
            ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync Pro cloud booth data."))

        _state.value = _state.value.copy(isSyncing = true)
        val result = runCatching {
            val db = namedFirestore()
            val userRoot = db.collection("users").document(user.uid)

            walkthroughs.forEach { wt ->
                userRoot.collection("records").document("estate_walkthroughs")
                    .collection("items").document(wt.id)
                    .set(
                        mapOf(
                            "id" to wt.id,
                            "name" to wt.name,
                            "locationLabel" to wt.locationLabel,
                            "createdAtEpochMs" to wt.createdAtEpochMs,
                        ),
                    ).await()
            }

            pieces.forEach { piece ->
                userRoot.collection("records").document("furniture_pieces")
                    .collection("items").document(piece.id)
                    .set(
                        mapOf(
                            "id" to piece.id,
                            "walkthroughId" to piece.walkthroughId,
                            "title" to piece.title,
                            "speciesId" to piece.speciesId,
                            "eraStartYear" to piece.eraStartYear,
                            "eraEndYear" to piece.eraEndYear,
                            "eraLabel" to piece.eraLabel,
                            "confidencePercent" to piece.confidencePercent,
                            "askPriceUsd" to piece.askPriceUsd,
                            "estimatedRetailUsd" to piece.estimatedRetailUsd,
                            "projectedNetProfitUsd" to piece.projectedNetProfitUsd,
                            "createdAtEpochMs" to piece.createdAtEpochMs,
                        ),
                    ).await()
            }

            aiLogs.take(10).forEach { log ->
                userRoot.collection("ai_history").document(log.id)
                    .set(
                        mapOf(
                            "id" to log.id,
                            "pieceTitle" to log.pieceTitle,
                            "suspectedEra" to log.suspectedEra,
                            "woodSpeciesGuess" to log.woodSpeciesGuess,
                            "workshopOrigin" to log.workshopOrigin,
                            "createdAtEpochMs" to log.createdAtEpochMs,
                        ),
                    ).await()
            }

            userRoot.collection("preferences").document("settings")
                .set(mapOf("defaultHourlyRateUsd" to hourlyRateUsd, "updatedAt" to System.currentTimeMillis()))
                .await()

            "Synced ${pieces.size} pieces & ${walkthroughs.size} walkthroughs to ${BuildConfig.FIRESTORE_DATABASE_ID}."
        }
        _state.value = _state.value.copy(
            isSyncing = false,
            lastSyncSummary = result.getOrElse { it.message },
        )
        result
    }

    private fun tenantAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }

    private fun namedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
}
