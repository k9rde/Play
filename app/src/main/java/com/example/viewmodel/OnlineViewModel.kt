package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreMultiplayerRepository
import com.example.data.localizedQuestionStarters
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineViewModel(
    private val repository: FirestoreMultiplayerRepository,
    val uid: String,
) : ViewModel() {

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy

    // Host retains current round secret in memory and private SharedPreferences so Firestore room docs remain zero-leak
    private var hostRoundSecret: FirestoreMultiplayerRepository.HostRoundSecret? = null
    private var currentIsEn: Boolean = false
    private var lastObservedRoomCode: String? = null
    private var manualLeaveInProgress: Boolean = false

    val userProfile: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val roomState: StateFlow<UiState<OnlineRoom?>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(null))
            else repository.observeRoom(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(null))

    init {
        viewModelScope.launch {
            roomState.collect { state ->
                when (state) {
                    is UiState.Success -> {
                        val room = state.data
                        if (room != null) {
                            lastObservedRoomCode = room.roomCode
                        } else if (_activeRoomCode.value != null && lastObservedRoomCode != null) {
                            val wasManual = manualLeaveInProgress
                            manualLeaveInProgress = false
                            lastObservedRoomCode = null
                            hostRoundSecret = null
                            repository.clearSavedHostRoundSecret()
                            _activeRoomCode.value = null
                            repository.clearLastRoomCode(uid)
                            if (!wasManual) {
                                _actionError.value = if (currentIsEn) {
                                    "The host closed the room."
                                } else {
                                    "أغلق المضيف الغرفة."
                                }
                            }
                        }
                    }
                    is UiState.Error -> Unit
                    UiState.Loading -> Unit
                }
            }
        }
    }

    private fun resolveHostRoundSecret(room: OnlineRoom): FirestoreMultiplayerRepository.HostRoundSecret? {
        val inMemory = hostRoundSecret?.takeIf { it.roundNumber == room.currentRound }
        if (inMemory != null) return inMemory
        val saved = repository.getSavedHostRoundSecret(room.roomCode, room.currentRound)
        if (saved != null) {
            hostRoundSecret = saved
            return saved
        }
        return null
    }

    val playersState: StateFlow<UiState<List<OnlinePlayer>>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(emptyList()))
            else repository.observeRoomPlayers(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    val secretRoleState: StateFlow<UiState<OnlineSecretRole?>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(null))
            else repository.observeMySecretRole(code, uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(null))

    val messagesState: StateFlow<UiState<List<RoomChatMessage>>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(emptyList()))
            else repository.observeMessages(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    val strokesState: StateFlow<UiState<List<OnlineStroke>>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(emptyList()))
            else repository.observeStrokes(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    val voiceClipsState: StateFlow<UiState<List<OnlineVoiceClip>>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null) flowOf(UiState.Success(emptyList()))
            else repository.observeVoiceClips(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    fun clearError() {
        _actionError.value = null
    }

    fun syncUserProfile(displayName: String, soundEnabled: Boolean, languageCode: String) {
        currentIsEn = languageCode == "en"
        viewModelScope.launch {
            runCatching {
                repository.upsertUserProfile(uid, displayName, soundEnabled, languageCode)
            }
        }
    }

    fun createRoom(
        hostName: String,
        mode: GameMode,
        totalRounds: Int = 3,
        selectedCategoryIds: List<String> = listOf("objects", "food", "animals", "adventure", "countries"),
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            lastObservedRoomCode = null
            manualLeaveInProgress = false
            val res = repository.createRoom(uid, hostName, mode, totalRounds, selectedCategoryIds)
            _isBusy.value = false
            res.onSuccess { code ->
                _activeRoomCode.value = code
            }.onFailure { err ->
                _actionError.value = err.message ?: if (currentIsEn) "Could not create room" else "تعذر إنشاء الغرفة"
            }
        }
    }

    fun joinRoom(roomCode: String, playerName: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            lastObservedRoomCode = null
            manualLeaveInProgress = false
            val res = repository.joinRoom(roomCode, uid, playerName)
            _isBusy.value = false
            res.onSuccess { code ->
                _activeRoomCode.value = code
            }.onFailure { err ->
                _actionError.value = err.message ?: if (currentIsEn) "Could not join room" else "تعذر الانضمام للغرفة"
            }
        }
    }

    fun leaveCurrentRoom(room: OnlineRoom?) {
        manualLeaveInProgress = true
        viewModelScope.launch {
            if (room != null) {
                repository.leaveRoom(room, uid)
            }
            hostRoundSecret = null
            lastObservedRoomCode = null
            repository.clearSavedHostRoundSecret()
            _activeRoomCode.value = null
            manualLeaveInProgress = false
        }
    }

    fun updateLobbySettings(
        room: OnlineRoom,
        mode: GameMode = room.mode,
        totalRounds: Int = room.totalRounds,
        selectedCategoryIds: List<String> = room.selectedCategoryIds,
        multipleOutsiders: Boolean = room.multipleOutsiders,
        tvDisplayMode: Boolean = room.tvDisplayMode,
        chatEnabled: Boolean = room.chatEnabled,
        micEnabled: Boolean = room.micEnabled,
    ) {
        if (room.hostUid != uid) return
        viewModelScope.launch {
            repository.updateLobbySettings(
                roomCode = room.roomCode,
                mode = mode,
                totalRounds = totalRounds,
                selectedCategoryIds = selectedCategoryIds,
                multipleOutsiders = multipleOutsiders,
                tvDisplayMode = tvDisplayMode,
                chatEnabled = chatEnabled,
                micEnabled = micEnabled,
            )
        }
    }

    fun startRound(
        room: OnlineRoom,
        players: List<OnlinePlayer>,
        categories: List<SalfahCategory>,
        nextRoundNumber: Int = room.currentRound,
        isEn: Boolean = currentIsEn,
    ) {
        if (room.hostUid != uid || _isBusy.value) return
        currentIsEn = isEn
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val res = repository.startOnlineRound(room, players, categories, nextRoundNumber, isEn)
            _isBusy.value = false
            res.onSuccess { secret ->
                hostRoundSecret = secret
            }.onFailure { err ->
                _actionError.value = err.message ?: if (isEn) "Failed to start round" else "تعذر بدء الجولة"
            }
        }
    }

    fun markReady(roomCode: String, ready: Boolean) {
        viewModelScope.launch {
            repository.setPlayerReady(roomCode, uid, ready)
        }
    }

    fun advanceFromRoleReveal(room: OnlineRoom, players: List<OnlinePlayer>) {
        if (room.hostUid != uid) return
        val firstTurn = players.firstOrNull()?.uid.orEmpty()
        viewModelScope.launch {
            repository.advanceRoomStatus(
                roomCode = room.roomCode,
                newStatus = RoomStatus.IN_GAME,
                currentTurnUid = firstTurn,
            )
        }
    }

    fun nextClassicQuestionPair(
        room: OnlineRoom,
        players: List<OnlinePlayer>,
        categories: List<SalfahCategory>,
        isEn: Boolean = currentIsEn,
    ) {
        if (room.hostUid != uid || players.isEmpty()) return
        val idx = players.indexOfFirst { it.uid == room.currentTurnUid }.coerceAtLeast(0)
        val nextUid = players[(idx + 1) % players.size].uid
        val cat = categories.firstOrNull { it.id == room.currentCategoryId } ?: categories.first()
        val starters = cat.localizedQuestionStarters(isEn).ifEmpty { cat.questionStarters }
        viewModelScope.launch {
            repository.advanceRoomStatus(
                roomCode = room.roomCode,
                newStatus = RoomStatus.IN_GAME,
                currentTurnUid = nextUid,
                questionText = starters.random(),
            )
        }
    }

    fun submitSecretAnswer(roomCode: String, answer: String, isEn: Boolean = currentIsEn) {
        viewModelScope.launch {
            repository.submitPlayerAnswer(roomCode, uid, answer, isEn)
        }
    }

    fun advanceToBoardReview(room: OnlineRoom) {
        if (room.hostUid != uid) return
        viewModelScope.launch {
            repository.advanceRoomStatus(room.roomCode, RoomStatus.BOARD_REVIEW)
        }
    }

    fun addStroke(room: OnlineRoom, playerName: String, colorArgb: Long, points: List<Pair<Float, Float>>) {
        viewModelScope.launch {
            repository.addOnlineStroke(
                roomCode = room.roomCode,
                playerUid = uid,
                playerName = playerName,
                colorArgb = colorArgb,
                points = points,
                roundNumber = room.currentRound,
            )
        }
    }

    fun undoMyStroke(roomCode: String, strokes: List<OnlineStroke>) {
        val lastMine = strokes.lastOrNull { it.playerUid == uid } ?: return
        viewModelScope.launch {
            repository.undoLastOnlineStroke(roomCode, lastMine.strokeId)
        }
    }

    fun advanceDrawingTurn(room: OnlineRoom, players: List<OnlinePlayer>) {
        if (room.hostUid != uid || players.isEmpty()) return
        val idx = players.indexOfFirst { it.uid == room.currentTurnUid }
        if (idx in 0 until players.lastIndex) {
            viewModelScope.launch {
                repository.advanceRoomStatus(
                    roomCode = room.roomCode,
                    newStatus = RoomStatus.IN_GAME,
                    currentTurnUid = players[idx + 1].uid,
                )
            }
        } else {
            viewModelScope.launch {
                repository.advanceRoomStatus(room.roomCode, RoomStatus.BOARD_REVIEW)
            }
        }
    }

    fun advanceToVoting(room: OnlineRoom) {
        if (room.hostUid != uid) return
        viewModelScope.launch {
            repository.advanceRoomStatus(room.roomCode, RoomStatus.VOTING)
        }
    }

    fun castVote(roomCode: String, suspectUid: String) {
        viewModelScope.launch {
            repository.submitPlayerVote(roomCode, uid, suspectUid)
        }
    }

    fun revealOutsiders(room: OnlineRoom, players: List<OnlinePlayer>) {
        if (room.hostUid != uid) return
        val resolved = resolveHostRoundSecret(room)
        val outsiders = resolved?.outsiderUids ?: room.outsiderUids
        viewModelScope.launch {
            repository.revealOutsidersFromHost(room, players, outsiders)
        }
    }

    fun proceedToOutsiderGuess(room: OnlineRoom, players: List<OnlinePlayer>) {
        if (room.hostUid != uid) return
        viewModelScope.launch {
            repository.startOutsiderGuessPhase(room.roomCode, players)
        }
    }

    fun submitOutsiderGuess(room: OnlineRoom, players: List<OnlinePlayer>, guess: String, isEn: Boolean = currentIsEn) {
        viewModelScope.launch {
            repository.submitRemoteOutsiderGuess(room.roomCode, uid, guess)
            if (room.hostUid == uid) {
                finalizeRound(room, players, guess, isEn)
            }
        }
    }

    fun finalizeRound(room: OnlineRoom, players: List<OnlinePlayer>, guess: String, isEn: Boolean = currentIsEn) {
        if (room.hostUid != uid) return
        val secret = resolveHostRoundSecret(room)
        val fallbackWord = room.revealedSecretWord.ifBlank { room.guessOptions.firstOrNull().orEmpty() }
        val secretWord = secret?.secretWord ?: fallbackWord
        val outsiderUids = secret?.outsiderUids ?: room.outsiderUids
        viewModelScope.launch {
            repository.finalizeOnlineRoundFromHost(
                room = room,
                players = players,
                secretWord = secretWord,
                outsiderUids = outsiderUids,
                outsiderGuess = guess,
                isEn = isEn,
            )
        }
    }

    fun returnToLobby(room: OnlineRoom, players: List<OnlinePlayer>) {
        if (room.hostUid != uid) return
        hostRoundSecret = null
        repository.clearSavedHostRoundSecret()
        viewModelScope.launch {
            repository.returnRoomToLobby(room.roomCode, players)
        }
    }

    fun sendChat(roomCode: String, senderName: String, text: String) {
        viewModelScope.launch {
            repository.sendChatMessage(roomCode, uid, senderName, text)
        }
    }

    fun sendVoiceClip(
        roomCode: String,
        senderName: String,
        audioB64: String,
        sampleRate: Int,
        durationMs: Int,
    ) {
        viewModelScope.launch {
            repository.sendVoiceClip(roomCode, uid, senderName, audioB64, sampleRate, durationMs)
        }
    }

    class Factory(
        private val repository: FirestoreMultiplayerRepository,
        private val uid: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnlineViewModel(repository, uid) as T
        }
    }
}
