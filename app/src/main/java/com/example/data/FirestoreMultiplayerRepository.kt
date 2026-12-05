package com.example.data

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.GameMode
import com.example.model.OnlinePlayer
import com.example.model.OnlineRoom
import com.example.model.OnlineSecretRole
import com.example.model.OnlineStroke
import com.example.model.OnlineVoiceClip
import com.example.model.RoomChatMessage
import com.example.model.RoomStatus
import com.example.model.SalfahCategory
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.random.Random

sealed class AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult()
    data object Cancelled : AuthResult()
    data object NoCredentials : AuthResult()
    data class Error(val message: String, val exception: Throwable? = null) : AuthResult()
}

class FirestoreMultiplayerRepository(context: Context) {

    private val appContext = context.applicationContext
    private val credentialManager: CredentialManager = CredentialManager.create(appContext)
    private val authMutex = Mutex()
    private val hostSecretPrefs by lazy {
        appContext.getSharedPreferences("salfah_host_round_secrets", Context.MODE_PRIVATE)
    }

    private fun isFirebaseReady(): Boolean = runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private val authOrNull: FirebaseAuth?
        get() = if (isFirebaseReady()) runCatching { FirebaseAuth.getInstance() }.getOrNull() else null

    private val firestoreOrNull: FirebaseFirestore?
        get() = if (isFirebaseReady()) {
            runCatching {
                FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
            }.getOrNull()
        } else null

    private val firestore: FirebaseFirestore
        get() = firestoreOrNull ?: throw IllegalStateException(
            "ميزة الغرف الأونلاين غير مفعّلة في هذه النسخة."
        )

    private fun resolveWebClientId(): String? =
        runCatching { appContext.getString(R.string.default_web_client_id) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }

    companion object {
        private const val TAG = "SalfahFirestoreRepo"
        private const val ROOM_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }

    fun saveHostRoundSecret(roomCode: String, roundNumber: Int, secret: HostRoundSecret) {
        runCatching {
            val payload = JSONObject().apply {
                put("roomCode", roomCode)
                put("roundNumber", roundNumber)
                put("secretWord", secret.secretWord)
                put("outsiderUids", JSONArray(secret.outsiderUids))
            }
            hostSecretPrefs.edit().putString("host_secret_json", payload.toString()).apply()
        }
    }

    fun getSavedHostRoundSecret(roomCode: String, roundNumber: Int): HostRoundSecret? {
        return runCatching {
            val raw = hostSecretPrefs.getString("host_secret_json", null) ?: return null
            val obj = JSONObject(raw)
            if (obj.optString("roomCode") != roomCode || obj.optInt("roundNumber") != roundNumber) {
                return null
            }
            val arr = obj.optJSONArray("outsiderUids")
            val outsiders = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
            }
            val word = obj.optString("secretWord")
            if (word.isBlank()) null else HostRoundSecret(secretWord = word, outsiderUids = outsiders, roundNumber = roundNumber)
        }.getOrNull()
    }

    fun clearSavedHostRoundSecret() {
        runCatching {
            hostSecretPrefs.edit().remove("host_secret_json").apply()
        }
    }

    suspend fun clearLastRoomCode(uid: String) {
        runCatching {
            firestoreOrNull?.collection("users")?.document(uid)
                ?.update(mapOf("lastRoomCode" to "", "updatedAt" to FieldValue.serverTimestamp()))
                ?.await()
        }
    }

    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = authOrNull
        if (firebaseAuth == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { fa ->
            trySend(fa.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    fun currentUser(): FirebaseUser? = authOrNull?.currentUser

    suspend fun attemptAutoSignIn(activityContext: Context): AuthResult = authMutex.withLock {
        val firebaseAuth = authOrNull ?: return AuthResult.NoCredentials
        firebaseAuth.currentUser?.let { return AuthResult.Success(it) }
        val serverClientId = resolveWebClientId() ?: return AuthResult.NoCredentials
        return try {
            val activityCredManager = CredentialManager.create(activityContext)
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = withTimeoutOrNull(4_000L) {
                activityCredManager.getCredential(activityContext, request)
            } ?: return AuthResult.NoCredentials
            handleCredentialResponse(firebaseAuth, response.credential, isEn = false)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (_: NoCredentialException) {
            AuthResult.NoCredentials
        } catch (e: GetCredentialException) {
            AuthResult.Error(e.localizedMessage ?: "تعذر تسجيل الدخول التلقائي", e)
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "خطأ غير متوقع في المصادقة", e)
        }
    }

    suspend fun signInWithGoogle(activityContext: Context, isEn: Boolean = false): AuthResult = authMutex.withLock {
        val firebaseAuth = authOrNull ?: return AuthResult.Error(
            if (isEn) {
                "Online rooms are disabled in this build (missing Firebase config). You can still play locally!"
            } else {
                "ميزة الغرف الأونلاين غير مفعّلة في هذه النسخة. تأكد من إعدادات Firebase، ويمكنك اللعب محلياً الآن."
            }
        )
        firebaseAuth.currentUser?.let { return AuthResult.Success(it) }

        val serverClientId = resolveWebClientId() ?: return AuthResult.Error(
            if (isEn) {
                "Google Sign-In client ID is missing in this build."
            } else {
                "إعدادات تسجيل الدخول بحساب Google غير مفعّلة في هذه النسخة."
            }
        )

        val activityCredManager = CredentialManager.create(activityContext)
        val primaryStartMs = System.currentTimeMillis()
        var primaryError: Throwable? = null
        try {
            val option = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = activityCredManager.getCredential(activityContext, request)
            return handleCredentialResponse(firebaseAuth, response.credential, isEn)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In primary sheet cancelled: ${e.message}", e)
            val elapsed = System.currentTimeMillis() - primaryStartMs
            if (elapsed >= 450L) {
                return AuthResult.Cancelled
            }
            primaryError = e
        } catch (e: NoCredentialException) {
            Log.w(TAG, "Primary Sign-In had no credentials, trying GoogleIdOption picker", e)
            primaryError = e
        } catch (e: GetCredentialUnsupportedException) {
            Log.w(TAG, "Primary Sign-In unsupported on device, trying GoogleIdOption picker", e)
            primaryError = e
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Primary Sign-In failed (${e.type}), trying GoogleIdOption picker", e)
            primaryError = e
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error in primary Google Sign-In", e)
            primaryError = e
        }

        // Secondary single-option fallback for devices/ROMs where GetSignInWithGoogleOption aborts immediately
        val fallbackStartMs = System.currentTimeMillis()
        return try {
            val fallbackOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(fallbackOption)
                .build()
            val response = activityCredManager.getCredential(activityContext, fallbackRequest)
            handleCredentialResponse(firebaseAuth, response.credential, isEn)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In fallback cancelled: ${e.message}", e)
            val fallbackElapsed = System.currentTimeMillis() - fallbackStartMs
            val detail = (e.localizedMessage ?: primaryError?.let { it.localizedMessage }).orEmpty()
            if (primaryError != null && (detail.isNotBlank() || fallbackElapsed < 450L)) {
                val reasonSuffix = if (detail.isNotBlank()) " ($detail)" else ""
                AuthResult.Error(
                    if (isEn) {
                        "Google Sign-In could not start$reasonSuffix. Ensure this APK is signed with the registered debug keystore (DEBUG_KEYSTORE_BASE64) and Google Play Services is enabled."
                    } else {
                        "تعذر فتح نافذة تسجيل الدخول بـ Google$reasonSuffix. تأكد من توقيع التطبيق بنفس شهادة SHA-1 المسجلة (سر DEBUG_KEYSTORE_BASE64 على GitHub) وتفعيل خدمات Google Play على الجهاز."
                    },
                    e,
                )
            } else {
                AuthResult.Cancelled
            }
        } catch (_: NoCredentialException) {
            AuthResult.NoCredentials
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google Sign-In fallback GetCredentialException: ${e.type}", e)
            AuthResult.Error(
                if (isEn) {
                    "Google Sign-In failed: ${e.localizedMessage ?: e.type}. Check Google Play Services & internet connection."
                } else {
                    "فشل تسجيل الدخول بـ Google: ${e.localizedMessage ?: e.type}. تحقق من اتصال الإنترنت وخدمات Google Play."
                },
                e,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In fallback unexpected failure", e)
            AuthResult.Error(
                e.localizedMessage ?: primaryError?.let { it.localizedMessage } ?: if (isEn) "Unexpected sign-in error" else "خطأ غير متوقع أثناء تسجيل الدخول",
                e,
            )
        }
    }

    private suspend fun handleCredentialResponse(
        firebaseAuth: FirebaseAuth,
        credential: androidx.credentials.Credential,
        isEn: Boolean,
    ): AuthResult {
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return AuthResult.Error(
                if (isEn) "Unsupported credential type returned." else "نوع بيانات اعتماد غير مدعوم."
            )
        }
        return try {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val result = firebaseAuth.signInWithCredential(firebaseCred).await()
            val user = result.user
            if (user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error(
                    if (isEn) "Firebase Auth returned no user profile." else "لم يتم إرجاع بيانات المستخدم من Firebase Auth."
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "FirebaseAuthException during Google sign-in: ${e.errorCode}", e)
            AuthResult.Error(
                if (isEn) {
                    "Firebase Sign-In error (${e.errorCode}): ${e.localizedMessage ?: "Please try again"}"
                } else {
                    "خطأ من Firebase أثناء تسجيل الدخول (${e.errorCode}): ${e.localizedMessage ?: "حاول مرة أخرى"}"
                },
                e,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to exchange Google token with Firebase Auth", e)
            AuthResult.Error(
                e.localizedMessage ?: if (isEn) "Failed to complete Google sign-in." else "تعذر إكمال تسجيل الدخول بـ Google.",
                e,
            )
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            authOrNull?.signOut()
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }

    private fun handleFirestoreError(e: Exception, operation: String): String {
        Log.e(TAG, "Firestore operation failed: $operation", e)
        if (e is FirebaseFirestoreException) {
            return when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    if (authOrNull?.currentUser == null) {
                        "يرجى تسجيل الدخول بحساب Google أولاً."
                    } else {
                        "لا تملك صلاحية تنفيذ هذه العملية أو أن الغرفة مغلقة."
                    }
                FirebaseFirestoreException.Code.NOT_FOUND ->
                    "الغرفة غير موجودة أو تم إغلاقها."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "تعذر الاتصال بالخادم، تحقق من الإنترنت."
                else -> e.localizedMessage ?: "حدث خطأ في الاتصال بقاعدة البيانات."
            }
        }
        return e.localizedMessage ?: "حدث خطأ غير متوقع."
    }

    // --- User Profile ---
    fun observeUserProfile(uid: String): Flow<UiState<UserProfile?>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(null))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeUserProfile"), err))
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    trySend(UiState.Success(null))
                } else {
                    trySend(
                        UiState.Success(
                            UserProfile(
                                userId = snap.getString("userId") ?: uid,
                                displayName = snap.getString("displayName") ?: "عبدالكريم",
                                lastRoomCode = snap.getString("lastRoomCode") ?: "",
                                soundEnabled = snap.getBoolean("soundEnabled") ?: true,
                                languageCode = snap.getString("languageCode") ?: "ar",
                            )
                        )
                    )
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun upsertUserProfile(
        uid: String,
        displayName: String,
        soundEnabled: Boolean,
        languageCode: String,
    ) {
        val db = firestoreOrNull ?: return
        val cleanName = displayName.trim().ifEmpty { "عبدالكريم" }.take(24)
        val lang = if (languageCode == "en") "en" else "ar"
        val docRef = db.collection("users").document(uid)
        val existing = runCatching { docRef.get().await() }.getOrNull()
        val now = FieldValue.serverTimestamp()
        if (existing != null && existing.exists()) {
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "soundEnabled" to soundEnabled,
                    "languageCode" to lang,
                    "updatedAt" to now,
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "lastRoomCode" to "",
                    "soundEnabled" to soundEnabled,
                    "languageCode" to lang,
                    "createdAt" to now,
                    "updatedAt" to now,
                )
            ).await()
        }
    }

    // --- Room Observers ---
    fun observeRoom(roomCode: String): Flow<UiState<OnlineRoom?>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(null))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeRoom"), err))
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    trySend(UiState.Success(null))
                } else {
                    trySend(UiState.Success(mapRoom(snap)))
                }
            }
        awaitClose { listener.remove() }
    }

    fun observeRoomPlayers(roomCode: String): Flow<UiState<List<OnlinePlayer>>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(emptyList()))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .collection("players")
            .orderBy("joinedAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeRoomPlayers"), err))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    OnlinePlayer(
                        uid = d.getString("uid") ?: d.id,
                        roomCode = d.getString("roomCode") ?: roomCode,
                        name = d.getString("name") ?: "لاعب",
                        score = (d.getLong("score") ?: 0L).toInt(),
                        lastDelta = (d.getLong("lastDelta") ?: 0L).toInt(),
                        lastReason = d.getString("lastReason") ?: "",
                        colorIndex = (d.getLong("colorIndex") ?: 0L).toInt(),
                        isReady = d.getBoolean("isReady") ?: false,
                        answer = d.getString("answer") ?: "",
                        voteTargetUid = d.getString("voteTargetUid") ?: "",
                    )
                }.orEmpty()
                trySend(UiState.Success(list))
            }
        awaitClose { listener.remove() }
    }

    fun observeMySecretRole(roomCode: String, uid: String): Flow<UiState<OnlineSecretRole?>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(null))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .collection("secrets").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeMySecretRole"), err))
                    return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                    trySend(UiState.Success(null))
                } else {
                    trySend(
                        UiState.Success(
                            OnlineSecretRole(
                                playerUid = snap.getString("playerUid") ?: uid,
                                roomCode = snap.getString("roomCode") ?: roomCode,
                                isOutsider = snap.getBoolean("isOutsider") ?: false,
                                categoryTitle = snap.getString("categoryTitle") ?: "",
                                secretWord = snap.getString("secretWord") ?: "",
                                promptText = snap.getString("promptText") ?: "",
                                roundNumber = (snap.getLong("roundNumber") ?: 1L).toInt(),
                            )
                        )
                    )
                }
            }
        awaitClose { listener.remove() }
    }

    fun observeMessages(roomCode: String): Flow<UiState<List<RoomChatMessage>>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(emptyList()))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(60)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeMessages"), err))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    RoomChatMessage(
                        messageId = d.getString("messageId") ?: d.id,
                        senderUid = d.getString("senderUid") ?: "",
                        senderName = d.getString("senderName") ?: "لاعب",
                        text = d.getString("text") ?: "",
                        createdAtMs = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                    )
                }.orEmpty()
                trySend(UiState.Success(list))
            }
        awaitClose { listener.remove() }
    }

    fun observeStrokes(roomCode: String): Flow<UiState<List<OnlineStroke>>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(emptyList()))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .collection("strokes")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeStrokes"), err))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val xs = (d.get("pointsX") as? List<Number>)?.map { it.toFloat() }.orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val ys = (d.get("pointsY") as? List<Number>)?.map { it.toFloat() }.orEmpty()
                    val pts = xs.zip(ys)
                    OnlineStroke(
                        strokeId = d.getString("strokeId") ?: d.id,
                        playerUid = d.getString("playerUid") ?: "",
                        playerName = d.getString("playerName") ?: "",
                        colorArgb = d.getLong("colorArgb") ?: 0xFF38BDF8L,
                        points = pts,
                        roundNumber = (d.getLong("roundNumber") ?: 1L).toInt(),
                    )
                }.orEmpty()
                trySend(UiState.Success(list))
            }
        awaitClose { listener.remove() }
    }

    fun observeVoiceClips(roomCode: String): Flow<UiState<List<OnlineVoiceClip>>> = callbackFlow {
        val db = firestoreOrNull ?: run {
            trySend(UiState.Success(emptyList()))
            awaitClose { }
            return@callbackFlow
        }
        trySend(UiState.Loading)
        val listener = db.collection("rooms").document(roomCode)
            .collection("voiceClips")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(20)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(UiState.Error(handleFirestoreError(err, "observeVoiceClips"), err))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    OnlineVoiceClip(
                        clipId = d.getString("clipId") ?: d.id,
                        senderUid = d.getString("senderUid") ?: "",
                        senderName = d.getString("senderName") ?: "لاعب",
                        audioB64 = d.getString("audioB64") ?: "",
                        sampleRate = (d.getLong("sampleRate") ?: 16000L).toInt(),
                        durationMs = (d.getLong("durationMs") ?: 0L).toInt(),
                        createdAtMs = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                    )
                }.orEmpty()
                trySend(UiState.Success(list))
            }
        awaitClose { listener.remove() }
    }

    // --- Room Lifecycle ---
    suspend fun createRoom(
        hostUid: String,
        hostName: String,
        mode: GameMode,
        totalRounds: Int = 3,
        selectedCategoryIds: List<String> = listOf("objects", "food", "animals", "adventure", "countries"),
    ): Result<String> {
        if (authOrNull?.currentUser == null) {
            return Result.failure(Exception("يرجى تسجيل الدخول بحساب Google أولاً لإنشاء غرفة أونلاين."))
        }
        return try {
            val cleanName = hostName.trim().ifEmpty { "عبدالكريم" }.take(24)
            var code = generateRoomCode()
            repeat(4) {
                val exists = firestore.collection("rooms").document(code).get().await().exists()
                if (!exists) return@repeat
                code = generateRoomCode()
            }
            val cats = selectedCategoryIds.ifEmpty { listOf("food") }.take(20)
            val now = FieldValue.serverTimestamp()

            val batch = firestore.batch()
            val roomRef = firestore.collection("rooms").document(code)
            batch.set(
                roomRef,
                mapOf(
                    "roomCode" to code,
                    "hostUid" to hostUid,
                    "memberUids" to listOf(hostUid),
                    "mode" to mode.name,
                    "totalRounds" to totalRounds.coerceIn(1, 10),
                    "currentRound" to 1,
                    "selectedCategoryIds" to cats,
                    "multipleOutsiders" to false,
                    "tvDisplayMode" to false,
                    "chatEnabled" to true,
                    "micEnabled" to true,
                    "status" to RoomStatus.LOBBY.name,
                    "currentCategoryId" to cats.first(),
                    "questionText" to "",
                    "insiderPrompt" to "",
                    "outsiderPrompt" to "",
                    "currentTurnUid" to "",
                    "revealedSecretWord" to "",
                    "outsiderUids" to emptyList<String>(),
                    "guessOptions" to emptyList<String>(),
                    "outsiderGuess" to "",
                    "mostVotedUids" to emptyList<String>(),
                    "createdAt" to now,
                    "updatedAt" to now,
                ),
            )
            batch.set(
                roomRef.collection("players").document(hostUid),
                mapOf(
                    "uid" to hostUid,
                    "roomCode" to code,
                    "name" to cleanName,
                    "score" to 0,
                    "lastDelta" to 0,
                    "lastReason" to "",
                    "colorIndex" to 0,
                    "isReady" to false,
                    "answer" to "",
                    "voteTargetUid" to "",
                    "joinedAt" to now,
                    "updatedAt" to now,
                ),
            )
            batch.commit().await()
            saveLastRoomCode(hostUid, cleanName, code)
            Result.success(code)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, "createRoom"), e))
        }
    }

    suspend fun joinRoom(roomCodeInput: String, uid: String, playerName: String): Result<String> {
        if (authOrNull?.currentUser == null) {
            return Result.failure(Exception("يرجى تسجيل الدخول بحساب Google أولاً للانضمام لغرفة أونلاين."))
        }
        return try {
            val code = roomCodeInput.trim().uppercase()
            if (!Regex("^[A-Z0-9]{4}$").matches(code)) {
                return Result.failure(Exception("رمز الغرفة يجب أن يكون 4 أحرف أو أرقام."))
            }
            val cleanName = playerName.trim().ifEmpty { "لاعب" }.take(24)
            val roomRef = firestore.collection("rooms").document(code)
            val snap = roomRef.get().await()
            if (!snap.exists()) {
                clearLastRoomCode(uid)
                return Result.failure(Exception("ما لقينا غرفة بهالرمز ($code)."))
            }
            val room = mapRoom(snap)
            val alreadyMember = uid in room.memberUids
            if (!alreadyMember) {
                if (room.status != RoomStatus.LOBBY) {
                    return Result.failure(Exception("الجولة بدأت بالغرفة، تقدر تنضم لما يرجعون للّوبي."))
                }
                if (room.memberUids.size >= 20) {
                    return Result.failure(Exception("الغرفة ممتلئة (الحد الأقصى 20 لاعب)."))
                }
                val newMembers = room.memberUids + uid
                roomRef.update(
                    mapOf(
                        "memberUids" to newMembers,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val playerRef = roomRef.collection("players").document(uid)
            val playerSnap = playerRef.get().await()
            val now = FieldValue.serverTimestamp()
            if (!playerSnap.exists()) {
                playerRef.set(
                    mapOf(
                        "uid" to uid,
                        "roomCode" to code,
                        "name" to cleanName,
                        "score" to 0,
                        "lastDelta" to 0,
                        "lastReason" to "",
                        "colorIndex" to (room.memberUids.size % 8),
                        "isReady" to false,
                        "answer" to "",
                        "voteTargetUid" to "",
                        "joinedAt" to now,
                        "updatedAt" to now,
                    )
                ).await()
            } else {
                playerRef.update(
                    mapOf(
                        "name" to cleanName,
                        "updatedAt" to now,
                    )
                ).await()
            }
            saveLastRoomCode(uid, cleanName, code)
            Result.success(code)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, "joinRoom"), e))
        }
    }

    suspend fun leaveRoom(room: OnlineRoom, uid: String) {
        runCatching {
            val roomRef = firestore.collection("rooms").document(room.roomCode)
            if (room.hostUid == uid) {
                roomRef.delete().await()
            } else {
                val batch = firestore.batch()
                batch.delete(roomRef.collection("players").document(uid))
                batch.update(
                    roomRef,
                    mapOf(
                        "memberUids" to room.memberUids.filter { it != uid },
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.commit().await()
            }
        }
    }

    suspend fun updateLobbySettings(
        roomCode: String,
        mode: GameMode,
        totalRounds: Int,
        selectedCategoryIds: List<String>,
        multipleOutsiders: Boolean,
        tvDisplayMode: Boolean,
        chatEnabled: Boolean,
        micEnabled: Boolean,
    ) {
        val cats = selectedCategoryIds.ifEmpty { listOf("food") }.take(20)
        runCatching {
            firestore.collection("rooms").document(roomCode).update(
                mapOf(
                    "mode" to mode.name,
                    "totalRounds" to totalRounds.coerceIn(1, 10),
                    "selectedCategoryIds" to cats,
                    "multipleOutsiders" to multipleOutsiders,
                    "tvDisplayMode" to tvDisplayMode,
                    "chatEnabled" to chatEnabled,
                    "micEnabled" to micEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    data class HostRoundSecret(
        val secretWord: String,
        val outsiderUids: List<String>,
        val roundNumber: Int = 1,
    )

    // --- Online Round Progression (Host Controlled + Zero-Leak Private Roles) ---
    suspend fun startOnlineRound(
        room: OnlineRoom,
        players: List<OnlinePlayer>,
        categories: List<SalfahCategory>,
        nextRoundNumber: Int = room.currentRound,
        isEn: Boolean = false,
    ): Result<HostRoundSecret> {
        return try {
            if (players.size < 3) {
                return Result.failure(
                    Exception(if (isEn) "You need at least 3 players to start." else "تحتاجون 3 لاعبين على الأقل لبدء اللعب.")
                )
            }
            val pool = categories.filter { it.id in room.selectedCategoryIds }.ifEmpty { categories }
            val chosenCat = pool.random()
            val wordPool = chosenCat.localizedWords(isEn).ifEmpty { chosenCat.words }
            val secretWord = wordPool.random()
            val outsiderCount = if (room.multipleOutsiders && players.size >= 5) 2 else 1
            val outsiders = players.shuffled().take(outsiderCount).map { it.uid }
            val outsiderSet = outsiders.toSet()
            val guessOptions = (listOf(secretWord) + wordPool.filter { it != secretWord }.shuffled().take(7)).shuffled()
            val questionPool = chosenCat.localizedQuestionStarters(isEn).ifEmpty { chosenCat.questionStarters }
            val question = questionPool.random().take(180)
            val insiderPromptText = chosenCat.localizedInsiderPrompt(isEn).take(180)
            val outsiderPromptText = chosenCat.localizedOutsiderPrompt(isEn).take(180)
            val normalizedRound = nextRoundNumber.coerceIn(1, 10)
            val now = FieldValue.serverTimestamp()
            val roomRef = firestore.collection("rooms").document(room.roomCode)

            // Clear old strokes first (capped well under Firestore 500-op batch ceiling)
            val oldStrokes = roomRef.collection("strokes").get().await()
            val batch = firestore.batch()
            oldStrokes.documents.take(350).forEach { batch.delete(it.reference) }

            players.forEach { p ->
                val isOut = p.uid in outsiderSet
                batch.update(
                    roomRef.collection("players").document(p.uid),
                    mapOf(
                        "isReady" to false,
                        "answer" to "",
                        "voteTargetUid" to "",
                        "lastDelta" to 0,
                        "lastReason" to "",
                        "updatedAt" to now,
                    ),
                )
                batch.set(
                    roomRef.collection("secrets").document(p.uid),
                    mapOf(
                        "playerUid" to p.uid,
                        "roomCode" to room.roomCode,
                        "isOutsider" to isOut,
                        "categoryTitle" to chosenCat.localizedTitle(isEn).take(60),
                        "secretWord" to if (isOut) "" else secretWord.take(60),
                        "promptText" to if (isOut) outsiderPromptText else insiderPromptText,
                        "roundNumber" to normalizedRound,
                        "updatedAt" to now,
                    ),
                )
            }

            batch.update(
                roomRef,
                mapOf(
                    "currentRound" to normalizedRound,
                    "status" to RoomStatus.ROLE_REVEAL.name,
                    "currentCategoryId" to chosenCat.id,
                    "questionText" to question,
                    "insiderPrompt" to insiderPromptText,
                    "outsiderPrompt" to outsiderPromptText,
                    "currentTurnUid" to players.first().uid,
                    "revealedSecretWord" to "",
                    "outsiderUids" to emptyList<String>(),
                    "guessOptions" to guessOptions,
                    "outsiderGuess" to "",
                    "mostVotedUids" to emptyList<String>(),
                    "updatedAt" to now,
                ),
            )
            batch.commit().await()
            val hostSecret = HostRoundSecret(
                secretWord = secretWord,
                outsiderUids = outsiders,
                roundNumber = normalizedRound,
            )
            saveHostRoundSecret(room.roomCode, normalizedRound, hostSecret)
            Result.success(hostSecret)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, "startOnlineRound"), e))
        }
    }

    suspend fun setPlayerReady(roomCode: String, uid: String, ready: Boolean) {
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(mapOf("isReady" to ready, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
    }

    suspend fun advanceRoomStatus(
        roomCode: String,
        newStatus: RoomStatus,
        currentTurnUid: String = "",
        questionText: String? = null,
    ) {
        val updates = mutableMapOf<String, Any>(
            "status" to newStatus.name,
            "currentTurnUid" to currentTurnUid,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (questionText != null) updates["questionText"] = questionText.take(180)
        runCatching {
            firestore.collection("rooms").document(roomCode).update(updates).await()
        }
    }

    suspend fun submitPlayerAnswer(roomCode: String, uid: String, answer: String, isEn: Boolean = false) {
        val clean = answer.trim().ifEmpty { if (isEn) "No idea!" else "ما أدري!" }.take(100)
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(mapOf("answer" to clean, "isReady" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
    }

    suspend fun submitPlayerVote(roomCode: String, uid: String, suspectUid: String) {
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(mapOf("voteTargetUid" to suspectUid, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
    }

    suspend fun addOnlineStroke(
        roomCode: String,
        playerUid: String,
        playerName: String,
        colorArgb: Long,
        points: List<Pair<Float, Float>>,
        roundNumber: Int,
    ) {
        if (points.size < 2) return
        val limited = if (points.size > 240) {
            val step = (points.size / 240.0).coerceAtLeast(1.0)
            buildList {
                var idx = 0.0
                while (idx.toInt() < points.size && size < 240) {
                    add(points[idx.toInt()])
                    idx += step
                }
            }
        } else {
            points
        }
        val strokeId = "st_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("strokes").document(strokeId)
                .set(
                    mapOf(
                        "strokeId" to strokeId,
                        "playerUid" to playerUid,
                        "playerName" to playerName.take(24).ifEmpty { "لاعب" },
                        "colorArgb" to colorArgb,
                        "pointsX" to limited.map { it.first.toDouble() },
                        "pointsY" to limited.map { it.second.toDouble() },
                        "roundNumber" to roundNumber.coerceIn(1, 10),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
        }
    }

    suspend fun undoLastOnlineStroke(roomCode: String, strokeId: String) {
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("strokes").document(strokeId)
                .delete()
                .await()
        }
    }

    suspend fun sendChatMessage(roomCode: String, senderUid: String, senderName: String, text: String) {
        val clean = text.trim().take(240)
        if (clean.isEmpty()) return
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("messages").document(msgId)
                .set(
                    mapOf(
                        "messageId" to msgId,
                        "senderUid" to senderUid,
                        "senderName" to senderName.trim().ifEmpty { "لاعب" }.take(24),
                        "text" to clean,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
        }
    }

    suspend fun sendVoiceClip(
        roomCode: String,
        senderUid: String,
        senderName: String,
        audioB64: String,
        sampleRate: Int,
        durationMs: Int,
    ) {
        if (audioB64.length !in 16..160_000) return
        val clipId = "vc_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        runCatching {
            val col = firestore.collection("rooms").document(roomCode).collection("voiceClips")
            col.document(clipId).set(
                mapOf(
                    "clipId" to clipId,
                    "senderUid" to senderUid,
                    "senderName" to senderName.trim().ifEmpty { "لاعب" }.take(24),
                    "audioB64" to audioB64,
                    "sampleRate" to sampleRate,
                    "durationMs" to durationMs.coerceIn(150, 15000),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val old = col.orderBy("createdAt", Query.Direction.ASCENDING).limit(18).get().await()
            if (old.documents.size > 14) {
                val trim = old.documents.take(old.documents.size - 12)
                val b = firestore.batch()
                trim.forEach { b.delete(it.reference) }
                b.commit().await()
            }
        }
    }

    suspend fun revealOutsidersFromHost(
        room: OnlineRoom,
        players: List<OnlinePlayer>,
        outsiderUids: List<String>,
    ) {
        val tally = players.mapNotNull { it.voteTargetUid.takeIf { v -> v.isNotBlank() } }
            .groupingBy { it }.eachCount()
        val maxVotes = tally.values.maxOrNull() ?: 0
        val topSuspects = if (maxVotes > 0) tally.filterValues { it == maxVotes }.keys.toList() else emptyList()

        runCatching {
            firestore.collection("rooms").document(room.roomCode).update(
                mapOf(
                    "outsiderUids" to outsiderUids,
                    "mostVotedUids" to topSuspects,
                    "status" to RoomStatus.REVEAL_OUTSIDER.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun finalizeOnlineRoundFromHost(
        room: OnlineRoom,
        players: List<OnlinePlayer>,
        secretWord: String,
        outsiderUids: List<String>,
        outsiderGuess: String,
        isEn: Boolean = false,
    ) {
        val db = firestoreOrNull ?: return
        val caughtAny = room.mostVotedUids.any { it in outsiderUids }
        val guessedCorrect = outsiderGuess == secretWord
        val outsiderSet = outsiderUids.toSet()
        val now = FieldValue.serverTimestamp()
        val roomRef = db.collection("rooms").document(room.roomCode)
        val batch = db.batch()

        players.forEach { p ->
            val isOut = p.uid in outsiderSet
            var delta = 0
            val reasons = mutableListOf<String>()
            if (isOut) {
                if (!caughtAny) {
                    delta += 100
                    reasons += if (isEn) "Successful bluff (+100)" else "تمويه ناجح (+100)"
                }
                if (guessedCorrect) {
                    delta += 100
                    reasons += if (isEn) "Guessed the word (+100)" else "لقطت السالفة (+100)"
                }
                if (delta == 0) {
                    reasons += if (isEn) "Caught this round" else "انكشفت هالمرة"
                }
            } else {
                if (p.voteTargetUid in outsiderSet) {
                    delta += 100
                    reasons += if (isEn) "Spot-on vote (+100)" else "تصويت صائب (+100)"
                } else {
                    reasons += if (isEn) "Wrong vote" else "تصويت خاطئ"
                }
            }
            batch.update(
                roomRef.collection("players").document(p.uid),
                mapOf(
                    "score" to (p.score + delta),
                    "lastDelta" to delta,
                    "lastReason" to reasons.joinToString(" • ").take(120),
                    "isReady" to false,
                    "updatedAt" to now,
                ),
            )
        }

        val nextStatus = if (room.currentRound >= room.totalRounds) {
            RoomStatus.MATCH_OVER
        } else {
            RoomStatus.ROUND_SUMMARY
        }
        batch.update(
            roomRef,
            mapOf(
                "revealedSecretWord" to secretWord.take(60),
                "outsiderGuess" to outsiderGuess.take(60),
                "status" to nextStatus.name,
                "updatedAt" to now,
            ),
        )
        runCatching { batch.commit().await() }
    }

    suspend fun submitRemoteOutsiderGuess(roomCode: String, uid: String, guess: String) {
        val clean = guess.trim().take(60)
        runCatching {
            firestore.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(
                    mapOf(
                        "answer" to clean,
                        "isReady" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
        }
    }

    suspend fun startOutsiderGuessPhase(roomCode: String, players: List<OnlinePlayer>) {
        val db = firestoreOrNull ?: return
        val now = FieldValue.serverTimestamp()
        val roomRef = db.collection("rooms").document(roomCode)
        val batch = db.batch()
        players.forEach { p ->
            batch.update(
                roomRef.collection("players").document(p.uid),
                mapOf("answer" to "", "updatedAt" to now),
            )
        }
        batch.update(
            roomRef,
            mapOf(
                "status" to RoomStatus.OUTSIDER_GUESS.name,
                "outsiderGuess" to "",
                "updatedAt" to now,
            ),
        )
        runCatching { batch.commit().await() }
    }

    suspend fun returnRoomToLobby(roomCode: String, players: List<OnlinePlayer>) {
        val db = firestoreOrNull ?: return
        val now = FieldValue.serverTimestamp()
        val roomRef = db.collection("rooms").document(roomCode)
        val batch = db.batch()
        players.forEach { p ->
            batch.update(
                roomRef.collection("players").document(p.uid),
                mapOf(
                    "score" to 0,
                    "lastDelta" to 0,
                    "lastReason" to "",
                    "isReady" to false,
                    "answer" to "",
                    "voteTargetUid" to "",
                    "updatedAt" to now,
                ),
            )
        }
        batch.update(
            roomRef,
            mapOf(
                "currentRound" to 1,
                "status" to RoomStatus.LOBBY.name,
                "revealedSecretWord" to "",
                "outsiderUids" to emptyList<String>(),
                "outsiderGuess" to "",
                "mostVotedUids" to emptyList<String>(),
                "updatedAt" to now,
            ),
        )
        runCatching { batch.commit().await() }
    }

    private suspend fun saveLastRoomCode(uid: String, displayName: String, code: String) {
        runCatching {
            val docRef = firestore.collection("users").document(uid)
            val snap = docRef.get().await()
            val now = FieldValue.serverTimestamp()
            if (snap.exists()) {
                docRef.update(mapOf("lastRoomCode" to code, "displayName" to displayName, "updatedAt" to now)).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "lastRoomCode" to code,
                        "soundEnabled" to true,
                        "languageCode" to "ar",
                        "createdAt" to now,
                        "updatedAt" to now,
                    )
                ).await()
            }
        }
    }

    private fun generateRoomCode(): String = buildString {
        repeat(4) { append(ROOM_CHARS[Random.nextInt(ROOM_CHARS.length)]) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapRoom(snap: com.google.firebase.firestore.DocumentSnapshot): OnlineRoom {
        val modeName = snap.getString("mode") ?: GameMode.CLASSIC.name
        val statusName = snap.getString("status") ?: RoomStatus.LOBBY.name
        return OnlineRoom(
            roomCode = snap.getString("roomCode") ?: snap.id,
            hostUid = snap.getString("hostUid") ?: "",
            memberUids = (snap.get("memberUids") as? List<String>).orEmpty(),
            mode = runCatching { GameMode.valueOf(modeName) }.getOrDefault(GameMode.CLASSIC),
            totalRounds = (snap.getLong("totalRounds") ?: 3L).toInt(),
            currentRound = (snap.getLong("currentRound") ?: 1L).toInt(),
            selectedCategoryIds = (snap.get("selectedCategoryIds") as? List<String>)
                ?.takeIf { it.isNotEmpty() } ?: listOf("food"),
            multipleOutsiders = snap.getBoolean("multipleOutsiders") ?: false,
            tvDisplayMode = snap.getBoolean("tvDisplayMode") ?: false,
            chatEnabled = snap.getBoolean("chatEnabled") ?: true,
            micEnabled = snap.getBoolean("micEnabled") ?: true,
            status = runCatching { RoomStatus.valueOf(statusName) }.getOrDefault(RoomStatus.LOBBY),
            currentCategoryId = snap.getString("currentCategoryId") ?: "food",
            questionText = snap.getString("questionText") ?: "",
            insiderPrompt = snap.getString("insiderPrompt") ?: "",
            outsiderPrompt = snap.getString("outsiderPrompt") ?: "",
            currentTurnUid = snap.getString("currentTurnUid") ?: "",
            revealedSecretWord = snap.getString("revealedSecretWord") ?: "",
            outsiderUids = (snap.get("outsiderUids") as? List<String>).orEmpty(),
            guessOptions = (snap.get("guessOptions") as? List<String>).orEmpty(),
            outsiderGuess = snap.getString("outsiderGuess") ?: "",
            mostVotedUids = (snap.get("mostVotedUids") as? List<String>).orEmpty(),
        )
    }
}
