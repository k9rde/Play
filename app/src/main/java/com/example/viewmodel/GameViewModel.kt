package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = SettingsDataStore(application)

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

    private var timerJob: Job? = null

    companion object {
        const val REPO_BASE = "https://k9rde.github.io/Play"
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

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { dataStore.updateSettings { it.copy(autoCheckUpdates = enabled) } }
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

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
