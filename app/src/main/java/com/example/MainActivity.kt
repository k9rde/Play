package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundEngine
import com.example.audio.UiSoundType
import com.example.audio.VoiceRoomEngine
import com.example.data.AuthResult
import com.example.data.FirestoreMultiplayerRepository
import com.example.model.ActiveRoundState
import com.example.model.Player
import com.example.model.RoomStatus
import com.example.model.UiState
import com.example.ui.components.FreeVipPerksModal
import com.example.ui.components.InAppUpdateModal
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.QrScannerOverlay
import com.example.ui.components.extractRoomCodeFromIntent
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnlineGameplayScreen
import com.example.ui.screens.OnlineLobbyScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BarraAlSalfahTheme
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassVisualConfig
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PureWhite
import com.example.update.AppUpdateManager
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.OnlineViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_CATEGORIES = "categories"
private const val ROUTE_RULES = "rules"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    private val deepLinkRoomCodeState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deepLinkRoomCodeState.value = extractRoomCodeFromIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        requestHighestRefreshRate()

        setContent {
            val viewModel: GameViewModel = viewModel()
            val repository = remember { FirestoreMultiplayerRepository(applicationContext) }
            val scope = rememberCoroutineScope()

            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val players by viewModel.players.collectAsStateWithLifecycle()
            val categories by viewModel.allCategories.collectAsStateWithLifecycle()
            val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
            val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
            val activeRound by viewModel.activeRound.collectAsStateWithLifecycle()
            val signedInUser by repository.authStateFlow.collectAsStateWithLifecycle(initialValue = repository.currentUser())
            val updateManager = remember(applicationContext, scope) { AppUpdateManager(applicationContext, scope) }
            val updateState by updateManager.state.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            val isEn = settings.languageCode == "en"
            var authMessage by remember { mutableStateOf<String?>(null) }
            var isAuthLoading by remember { mutableStateOf(false) }
            var showQrScanner by remember { mutableStateOf(false) }
            var showVipPerksModal by remember { mutableStateOf(false) }
            val pendingDeepLinkRoom by deepLinkRoomCodeState

            LaunchedEffect(Unit) {
                if (repository.currentUser() == null) {
                    repository.attemptAutoSignIn(this@MainActivity)
                }
            }

            LaunchedEffect(settings.autoCheckUpdates) {
                updateManager.checkForUpdatesOnLaunch(settings.autoCheckUpdates, isEn = isEn)
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        updateManager.refreshInstallPermissionState()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            fun triggerGoogleSignIn() {
                if (isAuthLoading) return
                scope.launch {
                    isAuthLoading = true
                    try {
                        when (val res = repository.signInWithGoogle(this@MainActivity, isEn = isEn)) {
                            is AuthResult.Error -> {
                                deepLinkRoomCodeState.value = null
                                authMessage = res.message
                            }
                            is AuthResult.NoCredentials -> {
                                deepLinkRoomCodeState.value = null
                                authMessage = if (isEn) {
                                    "No Google account found on this device. Add one in Android Settings and try again."
                                } else {
                                    "لا يوجد حساب Google مسجل على الجهاز، أضف حساباً ثم حاول مجدداً."
                                }
                            }
                            AuthResult.Cancelled -> {
                                deepLinkRoomCodeState.value = null
                            }
                            is AuthResult.Success -> Unit
                        }
                    } finally {
                        isAuthLoading = false
                    }
                }
            }

            val uiSoundEngine = remember { UiSoundEngine(applicationContext) }
            LaunchedEffect(settings.soundEffects) {
                uiSoundEngine.isEnabled = settings.soundEffects
            }
            DisposableEffect(uiSoundEngine) {
                onDispose { uiSoundEngine.release() }
            }

            BarraAlSalfahTheme(
                glassConfig = GlassVisualConfig(
                    transparency = settings.glassTransparency,
                    blurIntensity = settings.blurIntensity,
                    smooth120Hz = settings.smooth120Hz,
                ),
                forceRtl = if (isEn) false else settings.forceRtl,
            ) {
                CompositionLocalProvider(LocalUiSound provides uiSoundEngine) {
                    LiquidGlassBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (signedInUser != null) {
                            val user = signedInUser!!
                            key(user.uid) {
                                val onlineVm: OnlineViewModel = viewModel(
                                    key = user.uid,
                                    factory = OnlineViewModel.Factory(repository, user.uid),
                                )
                                val userProfileState by onlineVm.userProfile.collectAsStateWithLifecycle()
                                val roomState by onlineVm.roomState.collectAsStateWithLifecycle()
                                val onlinePlayersState by onlineVm.playersState.collectAsStateWithLifecycle()
                                val secretRoleState by onlineVm.secretRoleState.collectAsStateWithLifecycle()
                                val messagesState by onlineVm.messagesState.collectAsStateWithLifecycle()
                                val strokesState by onlineVm.strokesState.collectAsStateWithLifecycle()
                                val voiceClipsState by onlineVm.voiceClipsState.collectAsStateWithLifecycle()
                                val onlineBusy by onlineVm.isBusy.collectAsStateWithLifecycle()
                                val onlineError by onlineVm.actionError.collectAsStateWithLifecycle()

                                val userProfile = (userProfileState as? UiState.Success)?.data
                                val activeRoom = (roomState as? UiState.Success)?.data
                                val onlinePlayers = (onlinePlayersState as? UiState.Success)?.data.orEmpty()
                                val secretRole = (secretRoleState as? UiState.Success)?.data
                                val messages = (messagesState as? UiState.Success)?.data.orEmpty()
                                val strokes = (strokesState as? UiState.Success)?.data.orEmpty()
                                val voiceClips = (voiceClipsState as? UiState.Success)?.data.orEmpty()

                                LaunchedEffect(user.uid, settings.nickname, settings.soundEffects, settings.languageCode) {
                                    delay(350L)
                                    onlineVm.syncUserProfile(settings.nickname, settings.soundEffects, settings.languageCode)
                                }

                                // Auto-join room from QR scan or deep-link (barra://room/XXXX or ?room=XXXX)
                                LaunchedEffect(pendingDeepLinkRoom, user.uid, activeRoom?.roomCode) {
                                    val code = pendingDeepLinkRoom
                                    if (!code.isNullOrBlank() && activeRoom?.roomCode != code) {
                                        deepLinkRoomCodeState.value = null
                                        onlineVm.joinRoom(code, settings.nickname)
                                    }
                                }

                                if (activeRoom != null) {
                                    key(user.uid, activeRoom.roomCode) {
                                        val voiceEngine = remember(user.uid, activeRoom.roomCode) {
                                            VoiceRoomEngine(applicationContext, user.uid) { b64, rate, dur ->
                                                onlineVm.sendVoiceClip(
                                                    roomCode = activeRoom.roomCode,
                                                    senderName = settings.nickname,
                                                    audioB64 = b64,
                                                    sampleRate = rate,
                                                    durationMs = dur,
                                                )
                                            }
                                        }
                                        val isRecording by voiceEngine.isRecording.collectAsStateWithLifecycle()
                                        val isLiveMicOpen by voiceEngine.isLiveMicOpen.collectAsStateWithLifecycle()
                                        val micAmplitude by voiceEngine.micAmplitude.collectAsStateWithLifecycle()
                                        val speakerMuted by voiceEngine.speakerMuted.collectAsStateWithLifecycle()
                                        val activeSpeakerUid by voiceEngine.activeSpeakerUid.collectAsStateWithLifecycle()
                                        val activeSpeakerName by voiceEngine.activeSpeakerName.collectAsStateWithLifecycle()

                                        LaunchedEffect(voiceClips) {
                                            voiceEngine.enqueueIncomingClips(voiceClips)
                                        }
                                        LaunchedEffect(activeRoom.micEnabled) {
                                            if (!activeRoom.micEnabled) {
                                                voiceEngine.stopAllCapture()
                                            }
                                        }
                                        DisposableEffect(voiceEngine) {
                                            onDispose { voiceEngine.release() }
                                        }

                                        if (activeRoom.status == RoomStatus.LOBBY) {
                                            OnlineLobbyScreen(
                                                room = activeRoom,
                                                players = onlinePlayers,
                                                messages = messages,
                                                categories = categories,
                                                myUid = user.uid,
                                                isEn = isEn,
                                                isBusy = onlineBusy,
                                                errorMessage = onlineError,
                                                hasMicPermission = voiceEngine.hasMicPermission(),
                                                isRecording = isRecording,
                                                isLiveMicOpen = isLiveMicOpen,
                                                micAmplitude = micAmplitude,
                                                speakerMuted = speakerMuted,
                                                activeSpeakerUid = activeSpeakerUid,
                                                activeSpeakerName = activeSpeakerName,
                                                onStartPushToTalk = voiceEngine::startPushToTalk,
                                                onStopPushToTalk = voiceEngine::stopPushToTalk,
                                                onToggleLiveMic = voiceEngine::toggleLiveMic,
                                                onToggleSpeakerMute = voiceEngine::toggleSpeakerMuted,
                                                onOpenVipPerks = { showVipPerksModal = true },
                                                onUpdateSettings = { mode, rounds, cats, multi, tv, chat, mic ->
                                                    onlineVm.updateLobbySettings(activeRoom, mode, rounds, cats, multi, tv, chat, mic)
                                                },
                                                onStartRound = {
                                                    onlineVm.startRound(activeRoom, onlinePlayers, categories, 1, isEn = isEn)
                                                },
                                                onSendChat = { msg ->
                                                    onlineVm.sendChat(activeRoom.roomCode, settings.nickname, msg)
                                                },
                                                onLeaveRoom = { onlineVm.leaveCurrentRoom(activeRoom) },
                                                onDismissError = onlineVm::clearError,
                                            )
                                        } else {
                                            OnlineGameplayScreen(
                                                room = activeRoom,
                                                players = onlinePlayers,
                                                secretRole = secretRole,
                                                messages = messages,
                                                strokes = strokes,
                                                myUid = user.uid,
                                                isEn = isEn,
                                                hasMicPermission = voiceEngine.hasMicPermission(),
                                                isRecording = isRecording,
                                                isLiveMicOpen = isLiveMicOpen,
                                                micAmplitude = micAmplitude,
                                                speakerMuted = speakerMuted,
                                                activeSpeakerName = activeSpeakerName,
                                                onStartPushToTalk = voiceEngine::startPushToTalk,
                                                onStopPushToTalk = voiceEngine::stopPushToTalk,
                                                onToggleLiveMic = voiceEngine::toggleLiveMic,
                                                onToggleSpeakerMute = voiceEngine::toggleSpeakerMuted,
                                                onToggleReady = { ready -> onlineVm.markReady(activeRoom.roomCode, ready) },
                                                onStartPlayingFromRole = { onlineVm.advanceFromRoleReveal(activeRoom, onlinePlayers) },
                                                onNextClassicTurn = { onlineVm.nextClassicQuestionPair(activeRoom, onlinePlayers, categories, isEn = isEn) },
                                                onSubmitAnswer = { ans -> onlineVm.submitSecretAnswer(activeRoom.roomCode, ans, isEn = isEn) },
                                                onAdvanceToBoardReview = { onlineVm.advanceToBoardReview(activeRoom) },
                                                onAddStroke = { color, pts -> onlineVm.addStroke(activeRoom, settings.nickname, color, pts) },
                                                onUndoStroke = { onlineVm.undoMyStroke(activeRoom.roomCode, strokes) },
                                                onAdvanceDrawingTurn = { onlineVm.advanceDrawingTurn(activeRoom, onlinePlayers) },
                                                onAdvanceToVoting = { onlineVm.advanceToVoting(activeRoom) },
                                                onCastVote = { suspect -> onlineVm.castVote(activeRoom.roomCode, suspect) },
                                                onRevealOutsiders = { onlineVm.revealOutsiders(activeRoom, onlinePlayers) },
                                                onProceedToGuess = { onlineVm.proceedToOutsiderGuess(activeRoom, onlinePlayers) },
                                                onSubmitGuess = { guess -> onlineVm.submitOutsiderGuess(activeRoom, onlinePlayers, guess, isEn = isEn) },
                                                onFinalizeRound = { guess -> onlineVm.finalizeRound(activeRoom, onlinePlayers, guess, isEn = isEn) },
                                                onNextRound = {
                                                    onlineVm.startRound(activeRoom, onlinePlayers, categories, activeRoom.currentRound + 1, isEn = isEn)
                                                },
                                                onReturnToLobby = { onlineVm.returnToLobby(activeRoom, onlinePlayers) },
                                                onSendChat = { msg -> onlineVm.sendChat(activeRoom.roomCode, settings.nickname, msg) },
                                                onLeaveRoom = { onlineVm.leaveCurrentRoom(activeRoom) },
                                            )
                                        }
                                    }
                                } else {
                                    AppRootContent(
                                        viewModel = viewModel,
                                        activeRound = activeRound,
                                        players = players,
                                        hapticsEnabled = settings.hapticsEnabled,
                                        isEn = isEn,
                                        signedInUser = user,
                                        lastRoomCode = userProfile?.lastRoomCode ?: "",
                                        onlineBusy = onlineBusy,
                                        isAuthLoading = isAuthLoading,
                                        onlineError = onlineError,
                                        authMessage = authMessage,
                                        onSignInGoogle = ::triggerGoogleSignIn,
                                        onSignOutGoogle = { scope.launch { repository.signOut() } },
                                        onCreateOnlineRoom = {
                                            onlineVm.createRoom(
                                                hostName = settings.nickname,
                                                mode = selectedMode,
                                                totalRounds = 3,
                                                selectedCategoryIds = listOf("objects", "food", "animals", "adventure", "countries"),
                                            )
                                        },
                                        onJoinOnlineRoom = { code -> onlineVm.joinRoom(code, settings.nickname) },
                                        onRejoinLastRoom = {
                                            val code = userProfile?.lastRoomCode.orEmpty()
                                            if (code.isNotBlank()) onlineVm.joinRoom(code, settings.nickname)
                                        },
                                        onOpenQrScanner = { showQrScanner = true },
                                        onOpenVipPerks = { showVipPerksModal = true },
                                        onCheckUpdates = { updateManager.checkForUpdates(userInitiated = true, isEn = isEn) },
                                        onDismissMessages = {
                                            authMessage = null
                                            onlineVm.clearError()
                                        },
                                    )
                                }
                            }
                        } else {
                            AppRootContent(
                                viewModel = viewModel,
                                activeRound = activeRound,
                                players = players,
                                hapticsEnabled = settings.hapticsEnabled,
                                isEn = isEn,
                                signedInUser = null,
                                lastRoomCode = "",
                                onlineBusy = false,
                                isAuthLoading = isAuthLoading,
                                onlineError = null,
                                authMessage = authMessage,
                                onSignInGoogle = ::triggerGoogleSignIn,
                                onSignOutGoogle = {},
                                onCreateOnlineRoom = ::triggerGoogleSignIn,
                                onJoinOnlineRoom = { code ->
                                    deepLinkRoomCodeState.value = code
                                    triggerGoogleSignIn()
                                },
                                onRejoinLastRoom = {},
                                onOpenQrScanner = { showQrScanner = true },
                                onOpenVipPerks = { showVipPerksModal = true },
                                onCheckUpdates = { updateManager.checkForUpdates(userInitiated = true, isEn = isEn) },
                                onDismissMessages = { authMessage = null },
                            )
                        }

                        if (showQrScanner) {
                            QrScannerOverlay(
                                isEn = isEn,
                                onRoomCodeScanned = { scannedCode ->
                                    showQrScanner = false
                                    deepLinkRoomCodeState.value = scannedCode
                                    if (signedInUser == null) {
                                        authMessage = if (isEn) {
                                            "Room $scannedCode detected! Sign in with Google to join automatically."
                                        } else {
                                            "تم مسح رمز الغرفة $scannedCode! سجل دخولك بـ Google للانضمام تلقائياً."
                                        }
                                        triggerGoogleSignIn()
                                    }
                                },
                                onDismiss = { showQrScanner = false },
                            )
                        }

                        if (showVipPerksModal) {
                            FreeVipPerksModal(
                                isEn = isEn,
                                onDismiss = { showVipPerksModal = false },
                            )
                        }

                        InAppUpdateModal(
                            state = updateState,
                            isEn = isEn,
                            onStartDownload = { info -> updateManager.startDownload(info, isEn = isEn) },
                            onCancelDownload = updateManager::cancelDownload,
                            onInstallApk = { ready -> updateManager.triggerInstall(ready.apkFile) },
                            onRetryCheck = { updateManager.checkForUpdates(userInitiated = true, isEn = isEn) },
                            onDismiss = updateManager::dismiss,
                        )
                    }
                }
            }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractRoomCodeFromIntent(intent)?.let { code ->
            deepLinkRoomCodeState.value = code
        }
    }

    @Suppress("DEPRECATION")
    private fun requestHighestRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val displayModes = display?.supportedModes ?: return
            val bestMode = displayModes.maxByOrNull { it.refreshRate } ?: return
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
            }
        }
    }
}

@Composable
private fun AppRootContent(
    viewModel: GameViewModel,
    activeRound: ActiveRoundState?,
    players: List<Player>,
    hapticsEnabled: Boolean,
    isEn: Boolean,
    signedInUser: FirebaseUser?,
    lastRoomCode: String,
    onlineBusy: Boolean,
    isAuthLoading: Boolean,
    onlineError: String?,
    authMessage: String?,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onCreateOnlineRoom: () -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onRejoinLastRoom: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenVipPerks: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDismissMessages: () -> Unit,
) {
    AnimatedContent(
        targetState = activeRound != null,
        transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(180))) },
        label = "root_game_or_shell",
    ) { inGame ->
        if (inGame && activeRound != null) {
            GameplayScreen(
                round = activeRound,
                players = players,
                hapticsEnabled = hapticsEnabled,
                isEn = isEn,
                onTogglePeek = viewModel::toggleRolePeek,
                onConfirmRoleSeen = viewModel::confirmRoleSeenAndNext,
                onToggleTimer = viewModel::toggleTimer,
                onNextQuestionPair = viewModel::nextQuestionPair,
                onRefreshQuestion = viewModel::refreshSuggestedQuestion,
                onSubmitSecretAnswer = viewModel::submitSecretAnswer,
                onAddStroke = viewModel::addDrawingStroke,
                onUndoStroke = viewModel::undoLastPlayerStroke,
                onStartDrawingTurn = viewModel::startDrawingTurnTimer,
                onAdvanceDrawingTurn = viewModel::advanceDrawingTurn,
                onGoToVoting = viewModel::goToVoting,
                onCastVote = viewModel::castVote,
                onProceedFromReveal = viewModel::proceedFromRevealToGuessOrSummary,
                onSubmitOutsiderGuess = viewModel::submitOutsiderGuess,
                onPlayAgain = { viewModel.startRound() },
                onExitRound = viewModel::exitRound,
            )
        } else {
            MainNavigationShell(
                viewModel = viewModel,
                isEn = isEn,
                signedInUser = signedInUser,
                lastRoomCode = lastRoomCode,
                onlineBusy = onlineBusy,
                isAuthLoading = isAuthLoading,
                onlineError = onlineError,
                authMessage = authMessage,
                onSignInGoogle = onSignInGoogle,
                onSignOutGoogle = onSignOutGoogle,
                onCreateOnlineRoom = onCreateOnlineRoom,
                onJoinOnlineRoom = onJoinOnlineRoom,
                onRejoinLastRoom = onRejoinLastRoom,
                onOpenQrScanner = onOpenQrScanner,
                onOpenVipPerks = onOpenVipPerks,
                onCheckUpdates = onCheckUpdates,
                onDismissMessages = onDismissMessages,
                onStartGame = { viewModel.startRound() },
            )
        }
    }
}

private enum class NavTab(
    val route: String,
    val labelAr: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(ROUTE_HOME, "العب", "Play", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    CATEGORIES(ROUTE_CATEGORIES, "الأقسام", "Packs", Icons.Rounded.Category, Icons.Outlined.Category),
    RULES(ROUTE_RULES, "القوانين", "Rules", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    SETTINGS(ROUTE_SETTINGS, "الإعدادات", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

@Composable
private fun MainNavigationShell(
    viewModel: GameViewModel,
    isEn: Boolean,
    signedInUser: FirebaseUser?,
    lastRoomCode: String,
    onlineBusy: Boolean,
    isAuthLoading: Boolean,
    onlineError: String?,
    authMessage: String?,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onCreateOnlineRoom: () -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onRejoinLastRoom: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenVipPerks: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDismissMessages: () -> Unit,
    onStartGame: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val activeTab = NavTab.entries.firstOrNull { it.route == currentRoute } ?: NavTab.HOME

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val players by viewModel.players.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()

    fun navigateTo(tab: NavTab) {
        if (currentRoute == tab.route) return
        navController.navigate(tab.route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    players = players,
                    categories = categories,
                    selectedMode = selectedMode,
                    selectedCategoryId = selectedCategoryId,
                    settings = settings,
                    signedInUser = signedInUser,
                    lastRoomCode = lastRoomCode,
                    onlineBusy = onlineBusy,
                    isAuthLoading = isAuthLoading,
                    onlineError = onlineError,
                    authMessage = authMessage,
                    onNicknameChange = viewModel::setNickname,
                    onToggleSound = { viewModel.setSoundEffects(!settings.soundEffects) },
                    onToggleLanguage = {
                        viewModel.setLanguageCode(if (settings.languageCode == "ar") "en" else "ar")
                    },
                    onSignInGoogle = onSignInGoogle,
                    onSignOutGoogle = onSignOutGoogle,
                    onCreateOnlineRoom = onCreateOnlineRoom,
                    onJoinOnlineRoom = onJoinOnlineRoom,
                    onRejoinLastRoom = onRejoinLastRoom,
                    onOpenQrScanner = onOpenQrScanner,
                    onOpenVipPerks = onOpenVipPerks,
                    onDismissMessages = onDismissMessages,
                    onSelectMode = viewModel::selectMode,
                    onSelectCategory = viewModel::selectCategory,
                    onAddPlayer = viewModel::addPlayer,
                    onRemovePlayer = viewModel::removePlayer,
                    onResetScores = viewModel::resetScores,
                    onStartGame = onStartGame,
                    onOpenCategoriesTab = { navigateTo(NavTab.CATEGORIES) },
                )
            }
            composable(ROUTE_CATEGORIES) {
                CategoriesScreen(
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    isEn = isEn,
                    onSelectAndPlay = { catId ->
                        viewModel.selectCategory(catId)
                        viewModel.startRound(categoryId = catId)
                    },
                    onCreateCustomCategory = viewModel::saveCustomCategory,
                    onDeleteCustomCategory = viewModel::deleteCustomCategory,
                )
            }
            composable(ROUTE_RULES) {
                RulesScreen(isEn = isEn)
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onTransparencyChange = viewModel::updateGlassTransparency,
                    onBlurChange = viewModel::updateBlurIntensity,
                    onToggleSmooth120Hz = viewModel::setSmooth120Hz,
                    onSetDiscussionSeconds = viewModel::setDiscussionSeconds,
                    onSetDrawingSeconds = viewModel::setDrawingTurnSeconds,
                    onSetOutsiderCount = viewModel::setOutsiderCount,
                    onToggleChaosMode = viewModel::setChaosMode,
                    onToggleSoundEffects = viewModel::setSoundEffects,
                    onToggleHaptics = viewModel::setHapticsEnabled,
                    onToggleForceRtl = viewModel::setForceRtl,
                    onToggleLanguage = {
                        viewModel.setLanguageCode(if (settings.languageCode == "ar") "en" else "ar")
                    },
                    onToggleAutoCheckUpdates = viewModel::setAutoCheckUpdates,
                    onCheckUpdates = onCheckUpdates,
                    onOpenVipPerks = onOpenVipPerks,
                    onResetScores = viewModel::resetScores,
                    onClearAllData = viewModel::clearAllData,
                )
            }
        }

        FloatingGlassBottomBar(
            activeTab = activeTab,
            isEn = isEn,
            onSelectTab = ::navigateTo,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun FloatingGlassBottomBar(
    activeTab: NavTab,
    isEn: Boolean,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassConfig.current
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MidnightOcean.copy(alpha = (glass.modalAlpha + 0.08f).coerceAtMost(0.92f)),
                        DeepNavy.copy(alpha = (glass.modalAlpha + 0.12f).coerceAtMost(0.94f)),
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        PureWhite.copy(alpha = glass.borderAlpha + 0.14f),
                        ElectricCyan.copy(alpha = 0.22f),
                    )
                ),
                shape = shape,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val label = if (isEn) tab.labelEn else tab.labelAr
            val uiSound = LocalUiSound.current
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) ElectricCyan.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable {
                        uiSound.play(UiSoundType.TOGGLE)
                        onSelectTab(tab)
                    }
                    .padding(vertical = 8.dp)
                    .testTag("nav_tab_${tab.route}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                    tint = if (selected) ElectricCyan else MutedSlate,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PureWhite else MutedSlate,
                )
            }
        }
    }
}
