package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.SalfahCatalog
import com.example.data.SettingsDataStore
import com.example.data.localizedInsiderPrompt
import com.example.data.localizedOutsiderPrompt
import com.example.data.localizedQuestionStarters
import com.example.data.localizedWords
import com.example.model.ActiveRoundState
import com.example.model.AppSettings
import com.example.model.CustomCategoryData
import com.example.model.DrawStroke
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.Player
import com.example.model.RoundScoreDelta
import com.example.model.SalfahCategory
import com.example.model.UpdateStatus
import com.example.model.UpdateUiState
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlin.math.min
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = SettingsDataStore(application)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val settings: StateFlow<AppSettings> = dataStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppSettings(),
    )

    val players: StateFlow<List<Player>> = dataStore.playersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsDataStore.defaultPlayers(),
    )

    val customCategories: StateFlow<List<CustomCategoryData>> = dataStore.customCategoriesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val allCategories: StateFlow<List<SalfahCategory>> = combine(
        customCategories
    ) { arr ->
        val custom = arr[0].map { SalfahCatalog.toCategory(it) }
        custom + SalfahCatalog.builtInCategories
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SalfahCatalog.builtInCategories,
    )

    private val _selectedMode = MutableStateFlow(GameMode.CLASSIC)
    val selectedMode: StateFlow<GameMode> = _selectedMode

    private val _selectedCategoryId = MutableStateFlow(SalfahCatalog.builtInCategories.first().id)
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId

    private val _activeRound = MutableStateFlow<ActiveRoundState?>(null)
    val activeRound: StateFlow<ActiveRoundState?> = _activeRound

    private val _updateState = MutableStateFlow(
        UpdateUiState(
            installedVersion = "v${BuildConfig.VERSION_NAME}",
            targetVersion = "v${BuildConfig.VERSION_NAME}",
            targetVersionCode = BuildConfig.VERSION_CODE,
        )
    )
    val updateState: StateFlow<UpdateUiState> = _updateState

    private var timerJob: Job? = null
    private var updateJob: Job? = null

    init {
        viewModelScope.launch {
            val prefs = dataStore.settingsFlow.first()
            if (prefs.autoCheckUpdates) {
                checkUpdatesSilentlyOnLaunch()
            }
        }
    }

    companion object {
        const val REPO_BASE = "https://k9rde.github.io/Play"
        const val VERSION_JSON_URL = "$REPO_BASE/version.json"
        const val OFFICIAL_DOWNLOAD_PAGE = "$REPO_BASE/?v=${BuildConfig.VERSION_NAME}"
        const val DIRECT_APK_URL = "$REPO_BASE/barra-alsalfah.apk"
    }

    fun selectMode(mode: GameMode) {
        _selectedMode.value = mode
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    // --- Players Management ---
    fun addPlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val current = players.value
        if (current.size >= 20) return
        val next = current + Player(
            id = "p_${UUID.randomUUID().toString().take(6)}",
            name = trimmed,
            score = 0,
            colorIndex = current.size % 8,
        )
        viewModelScope.launch { dataStore.savePlayers(next) }
    }

    fun removePlayer(playerId: String) {
        val current = players.value
        if (current.size <= 3) return
        viewModelScope.launch { dataStore.savePlayers(current.filterNot { it.id == playerId }) }
    }

    fun resetScores() {
        val reset = players.value.map { it.copy(score = 0) }
        viewModelScope.launch { dataStore.savePlayers(reset) }
    }

    // --- Custom Categories CRUD ---
    fun saveCustomCategory(title: String, rawWords: String) {
        val cleanTitle = title.trim()
        val wordsList = rawWords
            .split("\n", "،", ",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        if (cleanTitle.isBlank() || wordsList.size < 4) return

        val newCat = CustomCategoryData(
            id = "custom_${UUID.randomUUID().toString().take(6)}",
            title = cleanTitle,
            words = wordsList,
        )
        viewModelScope.launch {
            dataStore.saveCustomCategories(listOf(newCat) + customCategories.value)
            _selectedCategoryId.value = newCat.id
        }
    }

    fun deleteCustomCategory(categoryId: String) {
        viewModelScope.launch {
            val remaining = customCategories.value.filterNot { it.id == categoryId }
            dataStore.saveCustomCategories(remaining)
            if (_selectedCategoryId.value == categoryId) {
                _selectedCategoryId.value = SalfahCatalog.builtInCategories.first().id
            }
        }
    }

    // --- Settings Updates ---
    fun setNickname(name: String) {
        val clean = name.take(24)
        viewModelScope.launch { dataStore.updateSettings { it.copy(nickname = clean) } }
    }

    fun setLanguageCode(code: String) {
        val lang = if (code == "en") "en" else "ar"
        viewModelScope.launch {
            dataStore.updateSettings {
                it.copy(
                    languageCode = lang,
                    forceRtl = lang == "ar",
                )
            }
        }
    }

    fun updateGlassTransparency(value: Float) {
        viewModelScope.launch {
            dataStore.updateSettings { it.copy(glassTransparency = value.coerceIn(0.1f, 0.95f)) }
        }
    }

    fun updateBlurIntensity(value: Float) {
        viewModelScope.launch {
            dataStore.updateSettings { it.copy(blurIntensity = value.coerceIn(0f, 1f)) }
        }
    }

    fun setSmooth120Hz(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(smooth120Hz = enabled) } }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(autoCheckUpdates = enabled) } }
    }

    fun setDiscussionSeconds(seconds: Int) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(discussionSeconds = seconds) } }
    }

    fun setDrawingTurnSeconds(seconds: Int) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(drawingTurnSeconds = seconds) } }
    }

    fun setOutsiderCount(count: Int) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(outsiderCount = count) } }
    }

    fun setChaosMode(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(chaosMode = enabled) } }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(soundEffects = enabled) } }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(hapticsEnabled = enabled) } }
    }

    fun setForceRtl(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(forceRtl = enabled) } }
    }

    fun clearAllData() {
        viewModelScope.launch {
            dataStore.resetAllData()
            _selectedCategoryId.value = SalfahCatalog.builtInCategories.first().id
        }
    }

    // --- Round Lifecycle (Local Pass-and-Play) ---
    fun startRound(categoryId: String = _selectedCategoryId.value, mode: GameMode = _selectedMode.value) {
        timerJob?.cancel()
        val activePlayers = players.value
        if (activePlayers.size < 3) return

        val category = allCategories.value.firstOrNull { it.id == categoryId }
            ?: SalfahCatalog.builtInCategories.first()
        val currentSettings = settings.value
        val isEn = currentSettings.languageCode == "en"
        val wordPool = category.localizedWords(isEn).ifEmpty { category.words }
        val secretWord = wordPool.random()

        val isChaosAllOut = currentSettings.chaosMode && Random.nextFloat() < 0.18f
        val desiredOutsiders = when {
            isChaosAllOut -> activePlayers.size
            currentSettings.outsiderCount == 0 -> if (activePlayers.size >= 7) 2 else 1
            else -> min(currentSettings.outsiderCount, (activePlayers.size - 1).coerceAtLeast(1))
        }

        val outsiderIds = if (isChaosAllOut) {
            activePlayers.map { it.id }.toSet()
        } else {
            activePlayers.shuffled().take(desiredOutsiders).map { it.id }.toSet()
        }

        val guessOptions = (listOf(secretWord) + wordPool.filter { it != secretWord }.shuffled().take(7)).shuffled()
        val questionPool = category.localizedQuestionStarters(isEn).ifEmpty { category.questionStarters }

        _activeRound.value = ActiveRoundState(
            mode = mode,
            category = category,
            secretWord = secretWord,
            outsiderIds = outsiderIds,
            isChaosAllOut = isChaosAllOut,
            phase = GamePhase.ROLE_REVEAL,
            currentRevealIndex = 0,
            isRolePeeked = false,
            currentAskerIndex = 0,
            currentTargetIndex = 1 % activePlayers.size,
            suggestedQuestion = questionPool.random(),
            timerRemainingSec = if (mode == GameMode.DRAWING) currentSettings.drawingTurnSeconds else currentSettings.discussionSeconds,
            insiderPromptText = category.localizedInsiderPrompt(isEn),
            outsiderPromptText = category.localizedOutsiderPrompt(isEn),
            guessOptions = guessOptions,
        )
    }

    fun toggleRolePeek() {
        _activeRound.update { it?.copy(isRolePeeked = !it.isRolePeeked) }
    }

    fun confirmRoleSeenAndNext() {
        val round = _activeRound.value ?: return
        val total = players.value.size
        if (round.currentRevealIndex + 1 < total) {
            _activeRound.value = round.copy(
                currentRevealIndex = round.currentRevealIndex + 1,
                isRolePeeked = false,
            )
        } else {
            val nextPhase = when (round.mode) {
                GameMode.CLASSIC -> GamePhase.CLASSIC_DISCUSSION
                GameMode.ANSWERS -> GamePhase.ANSWERS_INPUT
                GameMode.DRAWING -> GamePhase.DRAWING_TURN
            }
            _activeRound.value = round.copy(
                phase = nextPhase,
                isRolePeeked = false,
                isTimerRunning = round.mode == GameMode.CLASSIC,
                timerRemainingSec = if (round.mode == GameMode.DRAWING) {
                    settings.value.drawingTurnSeconds
                } else {
                    settings.value.discussionSeconds
                },
            )
            if (nextPhase == GamePhase.CLASSIC_DISCUSSION || nextPhase == GamePhase.DRAWING_TURN) {
                startCountdownTimer()
            }
        }
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val round = _activeRound.value ?: break
                if (!round.isTimerRunning) continue
                if (round.timerRemainingSec > 0) {
                    _activeRound.value = round.copy(timerRemainingSec = round.timerRemainingSec - 1)
                } else {
                    if (round.phase == GamePhase.DRAWING_TURN) {
                        advanceDrawingTurn()
                    } else {
                        _activeRound.value = round.copy(isTimerRunning = false)
                    }
                }
            }
        }
    }

    fun toggleTimer() {
        val round = _activeRound.value ?: return
        val updated = round.copy(isTimerRunning = !round.isTimerRunning)
        _activeRound.value = updated
        if (updated.isTimerRunning && (timerJob == null || timerJob?.isActive != true)) {
            startCountdownTimer()
        }
    }

    fun nextQuestionPair() {
        val round = _activeRound.value ?: return
        val count = players.value.size
        val nextAsker = (round.currentAskerIndex + 1) % count
        var nextTarget = (nextAsker + 1 + Random.nextInt(count - 1)) % count
        if (nextTarget == nextAsker) nextTarget = (nextAsker + 1) % count
        val isEn = settings.value.languageCode == "en"
        val starters = round.category.localizedQuestionStarters(isEn).ifEmpty { round.category.questionStarters }
        _activeRound.value = round.copy(
            currentAskerIndex = nextAsker,
            currentTargetIndex = nextTarget,
            suggestedQuestion = starters.random(),
        )
    }

    fun refreshSuggestedQuestion() {
        val round = _activeRound.value ?: return
        val isEn = settings.value.languageCode == "en"
        val starters = round.category.localizedQuestionStarters(isEn).ifEmpty { round.category.questionStarters }
        val other = starters.filter { it != round.suggestedQuestion }
        _activeRound.value = round.copy(
            suggestedQuestion = (other.ifEmpty { starters }).random()
        )
    }

    // --- Answers Mode ---
    fun submitSecretAnswer(answerText: String) {
        val round = _activeRound.value ?: return
        val activePlayers = players.value
        val currentPlayer = activePlayers.getOrNull(round.currentAnswerPlayerIndex) ?: return
        val isEn = settings.value.languageCode == "en"
        val clean = answerText.trim().ifEmpty { if (isEn) "No idea!" else "ما أدري والله!" }
        val updatedAnswers = round.playerAnswers + (currentPlayer.id to clean)
        if (round.currentAnswerPlayerIndex + 1 < activePlayers.size) {
            _activeRound.value = round.copy(
                playerAnswers = updatedAnswers,
                currentAnswerPlayerIndex = round.currentAnswerPlayerIndex + 1,
            )
        } else {
            _activeRound.value = round.copy(
                playerAnswers = updatedAnswers,
                phase = GamePhase.ANSWERS_BOARD,
            )
        }
    }

    // --- Drawing Mode ---
    fun addDrawingStroke(stroke: DrawStroke) {
        _activeRound.update { round ->
            round?.copy(strokes = round.strokes + stroke)
        }
    }

    fun undoLastPlayerStroke(playerId: String) {
        _activeRound.update { round ->
            if (round == null) return@update null
            val idx = round.strokes.indexOfLast { it.playerId == playerId }
            if (idx >= 0) {
                round.copy(strokes = round.strokes.toMutableList().apply { removeAt(idx) })
            } else {
                round
            }
        }
    }

    fun startDrawingTurnTimer() {
        _activeRound.update { it?.copy(isTimerRunning = true) }
        if (timerJob == null || timerJob?.isActive != true) {
            startCountdownTimer()
        }
    }

    fun advanceDrawingTurn() {
        val round = _activeRound.value ?: return
        val total = players.value.size
        if (round.currentDrawerIndex + 1 < total) {
            _activeRound.value = round.copy(
                currentDrawerIndex = round.currentDrawerIndex + 1,
                timerRemainingSec = settings.value.drawingTurnSeconds,
                isTimerRunning = false,
            )
        } else {
            timerJob?.cancel()
            _activeRound.value = round.copy(
                phase = GamePhase.DRAWING_REVIEW,
                isTimerRunning = false,
            )
        }
    }

    // --- Voting & Reveal ---
    fun goToVoting() {
        timerJob?.cancel()
        _activeRound.update {
            it?.copy(
                phase = GamePhase.VOTING,
                currentVoterIndex = 0,
                votes = emptyMap(),
                isTimerRunning = false,
            )
        }
    }

    fun castVote(suspectId: String) {
        val round = _activeRound.value ?: return
        val activePlayers = players.value
        val voter = activePlayers.getOrNull(round.currentVoterIndex) ?: return
        val updatedVotes = round.votes + (voter.id to suspectId)

        if (round.currentVoterIndex + 1 < activePlayers.size) {
            _activeRound.value = round.copy(
                votes = updatedVotes,
                currentVoterIndex = round.currentVoterIndex + 1,
            )
        } else {
            val tally = updatedVotes.values.groupingBy { it }.eachCount()
            val maxVotes = tally.values.maxOrNull() ?: 0
            val topSuspects = tally.filterValues { it == maxVotes }.keys.toList()
            _activeRound.value = round.copy(
                votes = updatedVotes,
                mostVotedSuspectIds = topSuspects,
                phase = GamePhase.REVEAL_OUTSIDER,
            )
        }
    }

    fun proceedFromRevealToGuessOrSummary() {
        val round = _activeRound.value ?: return
        if (round.isChaosAllOut) {
            finalizeRound(outsiderGuess = null)
        } else {
            _activeRound.value = round.copy(phase = GamePhase.OUTSIDER_GUESS)
        }
    }

    fun submitOutsiderGuess(word: String) {
        finalizeRound(outsiderGuess = word)
    }

    private fun finalizeRound(outsiderGuess: String?) {
        val round = _activeRound.value ?: return
        val activePlayers = players.value
        val caughtAnyOutsider = round.mostVotedSuspectIds.any { it in round.outsiderIds }
        val guessedCorrectly = outsiderGuess == round.secretWord
        val isEn = settings.value.languageCode == "en"

        val deltas = activePlayers.map { player ->
            val isOutsider = player.id in round.outsiderIds
            var pts = 0
            val reasons = mutableListOf<String>()

            if (round.isChaosAllOut) {
                pts += 50
                reasons += if (isEn) "Chaos round! Everyone was an outsider (+50)" else "جولة فوضى! الكل كان برا السالفة (+50)"
            } else if (isOutsider) {
                if (!caughtAnyOutsider) {
                    pts += 100
                    reasons += if (isEn) "Successful bluff! Escaped the vote (+100)" else "تمويه ناجح! ما كشفوك (+100)"
                }
                if (guessedCorrectly) {
                    pts += 100
                    reasons += if (isEn) "Guessed the secret word! (+100)" else "لقطت السالفة صح! (+100)"
                }
                if (pts == 0) {
                    reasons += if (isEn) "Caught & missed the word" else "انكشفت وما لقطت السالفة"
                }
            } else {
                val votedForOutsider = round.votes[player.id] in round.outsiderIds
                if (votedForOutsider) {
                    pts += 100
                    reasons += if (isEn) "Spot-on vote (+100)" else "تصويت صائب (+100)"
                } else {
                    reasons += if (isEn) "Missed the outsider" else "تصويتك ما صاد المخادع"
                }
            }

            RoundScoreDelta(
                playerId = player.id,
                playerName = player.name,
                delta = pts,
                reason = reasons.joinToString(" • "),
                wasOutsider = isOutsider,
            )
        }

        val deltaMap = deltas.associateBy { it.playerId }
        val updatedPlayers = activePlayers.map { p ->
            p.copy(score = p.score + (deltaMap[p.id]?.delta ?: 0))
        }
        viewModelScope.launch { dataStore.savePlayers(updatedPlayers) }

        _activeRound.value = round.copy(
            outsiderGuessWord = outsiderGuess,
            scoreDeltas = deltas,
            phase = GamePhase.ROUND_SUMMARY,
        )
    }

    fun exitRound() {
        timerJob?.cancel()
        _activeRound.value = null
    }

    // --- In-App Live Update Engine (GitHub Pages version.json + Real APK Stream) ---
    private suspend fun checkUpdatesSilentlyOnLaunch() {
        val remoteMeta = fetchRemoteVersionMetadata() ?: run {
            delay(1500L)
            fetchRemoteVersionMetadata()
        } ?: return
        if (isNewerRelease(remoteMeta)) {
            _updateState.update {
                it.copy(
                    status = UpdateStatus.AVAILABLE,
                    installedVersion = "v${BuildConfig.VERSION_NAME}",
                    targetVersion = remoteMeta.version,
                    targetVersionCode = remoteMeta.versionCode,
                    releaseDate = remoteMeta.releaseDate,
                    totalSizeMb = remoteMeta.sizeMb,
                    downloadUrl = remoteMeta.apkUrl,
                    pageUrl = remoteMeta.pageUrl,
                    changelog = remoteMeta.changelog,
                    progress = 0f,
                    downloadedMb = 0f,
                    errorMessage = null,
                )
            }
        }
    }

    fun openUpdateModalAndCheck() {
        updateJob?.cancel()
        _updateState.update {
            it.copy(
                status = UpdateStatus.CHECKING,
                installedVersion = "v${BuildConfig.VERSION_NAME}",
                progress = 0f,
                downloadedMb = 0f,
                errorMessage = null,
            )
        }
        updateJob = viewModelScope.launch {
            val isEn = settings.value.languageCode == "en"
            val remoteMeta = fetchRemoteVersionMetadata()
            if (remoteMeta == null) {
                _updateState.update {
                    it.copy(
                        status = UpdateStatus.ERROR,
                        errorMessage = if (isEn) {
                            "Could not reach the update server. Check your internet connection and retry."
                        } else {
                            "تعذر الاتصال بخادم التحديثات. تأكد من اتصالك بالإنترنت ثم أعد المحاولة."
                        },
                        pageUrl = OFFICIAL_DOWNLOAD_PAGE,
                    )
                }
            } else if (isNewerRelease(remoteMeta)) {
                _updateState.update {
                    it.copy(
                        status = UpdateStatus.AVAILABLE,
                        targetVersion = remoteMeta.version,
                        targetVersionCode = remoteMeta.versionCode,
                        releaseDate = remoteMeta.releaseDate,
                        totalSizeMb = remoteMeta.sizeMb,
                        downloadUrl = remoteMeta.apkUrl,
                        pageUrl = remoteMeta.pageUrl,
                        changelog = remoteMeta.changelog,
                    )
                }
            } else {
                _updateState.update {
                    it.copy(
                        status = UpdateStatus.UP_TO_DATE,
                        targetVersion = remoteMeta.version,
                        targetVersionCode = remoteMeta.versionCode,
                        releaseDate = remoteMeta.releaseDate,
                        totalSizeMb = remoteMeta.sizeMb,
                        downloadUrl = remoteMeta.apkUrl,
                        pageUrl = remoteMeta.pageUrl,
                        changelog = remoteMeta.changelog,
                        progress = 1f,
                        downloadedMb = remoteMeta.sizeMb,
                    )
                }
            }
        }
    }

    fun startInAppUpdateDownload() {
        val current = _updateState.value
        if (current.status == UpdateStatus.DOWNLOADING) return
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _updateState.update {
                it.copy(
                    status = UpdateStatus.DOWNLOADING,
                    progress = 0f,
                    downloadedMb = 0f,
                    errorMessage = null,
                )
            }

            val downloadedFile = tryRealDownload(current.downloadUrl, current.totalSizeMb)
            if (downloadedFile != null && downloadedFile.length() > 0L) {
                _updateState.update {
                    it.copy(
                        status = UpdateStatus.READY_TO_INSTALL,
                        progress = 1f,
                        downloadedMb = it.totalSizeMb,
                        downloadedApkPath = downloadedFile.absolutePath,
                    )
                }
            } else {
                val isEn = settings.value.languageCode == "en"
                _updateState.update {
                    it.copy(
                        status = UpdateStatus.ERROR,
                        errorMessage = if (isEn) {
                            "Failed to download update package. Please check your internet connection and try again."
                        } else {
                            "تعذر تنزيل ملف التحديث من الخادم الآن. تأكد من اتصال الإنترنت وحاول مرة أخرى."
                        },
                    )
                }
            }
        }
    }

    fun cancelUpdateDownload() {
        updateJob?.cancel()
        _updateState.update {
            it.copy(
                status = UpdateStatus.HIDDEN,
                progress = 0f,
                downloadedMb = 0f,
                errorMessage = null,
            )
        }
    }

    fun dismissUpdateModal() {
        if (_updateState.value.status == UpdateStatus.DOWNLOADING) {
            cancelUpdateDownload()
        } else {
            _updateState.update { it.copy(status = UpdateStatus.HIDDEN) }
        }
    }

    fun installOrOpenUpdatePage(): Intent? {
        val state = _updateState.value
        val path = state.downloadedApkPath
        if (path != null) {
            val file = File(path)
            if (file.exists() && file.length() > 0L) {
                return try {
                    val uri = FileProvider.getUriForFile(
                        getApplication(),
                        "${BuildConfig.APPLICATION_ID}.fileprovider",
                        file,
                    )
                    Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
        return null
    }

    private fun isNewerRelease(remote: RemoteReleaseMeta): Boolean {
        if (remote.versionCode > BuildConfig.VERSION_CODE) return true
        val remoteParts = remote.version.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val localParts = BuildConfig.VERSION_NAME.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(remoteParts.size, localParts.size)) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private data class RemoteReleaseMeta(
        val version: String,
        val versionCode: Int,
        val releaseDate: String,
        val sizeMb: Float,
        val apkUrl: String,
        val pageUrl: String,
        val changelog: List<String>,
    )

    private suspend fun fetchRemoteVersionMetadata(): RemoteReleaseMeta? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$VERSION_JSON_URL?t=${System.currentTimeMillis()}")
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                val logArr = json.optJSONArray("changelog")
                val notes = buildList {
                    if (logArr != null) {
                        for (i in 0 until logArr.length()) {
                            logArr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                }.ifEmpty { _updateState.value.changelog }

                val ver = json.optString("version", "v${BuildConfig.VERSION_NAME}")
                RemoteReleaseMeta(
                    version = ver,
                    versionCode = json.optInt("versionCode", BuildConfig.VERSION_CODE),
                    releaseDate = json.optString("releaseDate", "2026-12-03"),
                    sizeMb = json.optDouble("sizeMb", 49.1).toFloat(),
                    apkUrl = json.optString("apkUrl", DIRECT_APK_URL),
                    pageUrl = json.optString("pageUrl", "$REPO_BASE/?v=${ver.removePrefix("v")}"),
                    changelog = notes,
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun tryRealDownload(url: String, fallbackSizeMb: Float): File? = withContext(Dispatchers.IO) {
        val partFile = File(getApplication<Application>().cacheDir, "barra-alsalfah-update.apk.part")
        val finalFile = File(getApplication<Application>().cacheDir, "barra-alsalfah-update.apk")
        try {
            val sep = if (url.contains("?")) "&" else "?"
            val req = Request.Builder()
                .url("$url${sep}t=${System.currentTimeMillis()}")
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body ?: return@withContext null
                val contentLength = body.contentLength()
                val totalBytes = if (contentLength > 0) contentLength else (fallbackSizeMb * 1024 * 1024).toLong()

                partFile.delete()
                body.byteStream().use { input ->
                    partFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var bytesRead = 0L
                        var lastEmitMs = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, read)
                            bytesRead += read
                            val nowMs = System.currentTimeMillis()
                            if (nowMs - lastEmitMs >= 75L || bytesRead >= totalBytes) {
                                lastEmitMs = nowMs
                                val p = (bytesRead.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                val mb = ((bytesRead / (1024f * 1024f)) * 10f).toInt() / 10f
                                val totalMb = ((totalBytes / (1024f * 1024f)) * 10f).toInt() / 10f
                                _updateState.update {
                                    it.copy(
                                        progress = p,
                                        downloadedMb = mb,
                                        totalSizeMb = if (totalMb > 0f) totalMb else it.totalSizeMb,
                                    )
                                }
                            }
                        }
                    }
                }
                if (finalFile.exists()) finalFile.delete()
                if (partFile.renameTo(finalFile)) finalFile else partFile
            }
        } catch (e: CancellationException) {
            runCatching { partFile.delete() }
            throw e
        } catch (_: Exception) {
            runCatching { partFile.delete() }
            null
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        updateJob?.cancel()
    }
}
