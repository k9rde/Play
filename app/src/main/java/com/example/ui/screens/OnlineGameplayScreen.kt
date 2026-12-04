package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.model.GameMode
import com.example.model.OnlinePlayer
import com.example.model.OnlineRoom
import com.example.model.OnlineSecretRole
import com.example.model.OnlineStroke
import com.example.model.RoomChatMessage
import com.example.model.RoomStatus
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSecondaryButton
import com.example.ui.components.VoiceMicBar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura

@Composable
fun OnlineGameplayScreen(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    secretRole: OnlineSecretRole?,
    messages: List<RoomChatMessage>,
    strokes: List<OnlineStroke>,
    myUid: String,
    isEn: Boolean,
    hasMicPermission: Boolean,
    isRecording: Boolean,
    isLiveMicOpen: Boolean,
    micAmplitude: Float,
    speakerMuted: Boolean,
    activeSpeakerName: String?,
    onStartPushToTalk: () -> Unit,
    onStopPushToTalk: () -> Unit,
    onToggleLiveMic: () -> Unit,
    onToggleSpeakerMute: () -> Unit,
    onToggleReady: (Boolean) -> Unit,
    onStartPlayingFromRole: () -> Unit,
    onNextClassicTurn: () -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onAdvanceToBoardReview: () -> Unit,
    onAddStroke: (Long, List<Pair<Float, Float>>) -> Unit,
    onUndoStroke: () -> Unit,
    onAdvanceDrawingTurn: () -> Unit,
    onAdvanceToVoting: () -> Unit,
    onCastVote: (String) -> Unit,
    onRevealOutsiders: () -> Unit,
    onProceedToGuess: () -> Unit,
    onSubmitGuess: (String) -> Unit,
    onFinalizeRound: (String) -> Unit,
    onNextRound: () -> Unit,
    onReturnToLobby: () -> Unit,
    onSendChat: (String) -> Unit,
    onLeaveRoom: () -> Unit,
) {
    val isHost = room.hostUid == myUid
    val me = players.firstOrNull { it.uid == myUid }
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showChat by remember { mutableStateOf(false) }
    val uiSound = LocalUiSound.current

    BackHandler { showLeaveDialog = true }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Leave Room?" else "مغادرة الغرفة؟", color = PureWhite) },
            text = { Text(if (isEn) "Do you want to exit this room?" else "هل تريد الخروج من الغرفة الحالية؟", color = SoftIce) },
            confirmButton = {
                TextButton(onClick = { showLeaveDialog = false; onLeaveRoom() }) {
                    Text(if (isEn) "Leave" else "مغادرة", color = RoseImposter)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text(if (isEn) "Stay" else "متابعة", color = ElectricCyan)
                }
            },
        )
    }

    // Host automatically finalizes round when an outsider submits a guess
    if (isHost && room.status == RoomStatus.OUTSIDER_GUESS) {
        val guessed = players.firstOrNull { it.uid in room.outsiderUids && it.answer.isNotBlank() }?.answer
        LaunchedEffect(guessed) {
            if (!guessed.isNullOrBlank()) {
                onFinalizeRound(guessed)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        uiSound.play(UiSoundType.BACK)
                        showLeaveDialog = true
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.08f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isEn) "Leave" else "خروج", tint = PureWhite)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isEn) room.mode.titleEn else room.mode.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = if (isEn) {
                            "Round ${room.currentRound} of ${room.totalRounds} • ${secretRole?.categoryTitle ?: ""}"
                        } else {
                            "الجولة ${room.currentRound} من ${room.totalRounds} • ${secretRole?.categoryTitle ?: ""}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberGold,
                    )
                }
                LiquidGlassChip(text = room.roomCode, color = ElectricCyan)
            }

            if (room.micEnabled) {
                VoiceMicBar(
                    isEn = isEn,
                    micEnabledInRoom = room.micEnabled,
                    hasPermission = hasMicPermission,
                    isRecording = isRecording,
                    isLiveMicOpen = isLiveMicOpen,
                    micAmplitude = micAmplitude,
                    speakerMuted = speakerMuted,
                    activeSpeakerName = activeSpeakerName,
                    onStartPushToTalk = onStartPushToTalk,
                    onStopPushToTalk = onStopPushToTalk,
                    onToggleLiveMic = onToggleLiveMic,
                    onToggleSpeakerMute = onToggleSpeakerMute,
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (room.status) {
                    RoomStatus.ROLE_REVEAL -> OnlineRoleReveal(
                        room = room,
                        players = players,
                        me = me,
                        secret = secretRole,
                        isHost = isHost,
                        isEn = isEn,
                        onToggleReady = onToggleReady,
                        onStartPlaying = onStartPlayingFromRole,
                    )

                    RoomStatus.IN_GAME -> when (room.mode) {
                        GameMode.CLASSIC -> OnlineClassicPhase(
                            room = room,
                            players = players,
                            isHost = isHost,
                            isEn = isEn,
                            onNextTurn = onNextClassicTurn,
                            onGoToVoting = onAdvanceToVoting,
                        )

                        GameMode.ANSWERS -> OnlineAnswersInputPhase(
                            players = players,
                            me = me,
                            secret = secretRole,
                            isHost = isHost,
                            isEn = isEn,
                            onSubmitAnswer = onSubmitAnswer,
                            onShowBoard = onAdvanceToBoardReview,
                        )

                        GameMode.DRAWING -> OnlineDrawingPhase(
                            room = room,
                            players = players,
                            strokes = strokes,
                            myUid = myUid,
                            myName = me?.name ?: if (isEn) "Player" else "لاعب",
                            isHost = isHost,
                            isEn = isEn,
                            onAddStroke = onAddStroke,
                            onUndoStroke = onUndoStroke,
                            onNextTurn = onAdvanceDrawingTurn,
                        )
                    }

                    RoomStatus.BOARD_REVIEW -> OnlineBoardReviewPhase(
                        room = room,
                        players = players,
                        strokes = strokes,
                        isHost = isHost,
                        isEn = isEn,
                        onGoToVoting = onAdvanceToVoting,
                    )

                    RoomStatus.VOTING -> OnlineVotingPhase(
                        players = players,
                        me = me,
                        myUid = myUid,
                        isHost = isHost,
                        isEn = isEn,
                        onCastVote = onCastVote,
                        onRevealOutsiders = onRevealOutsiders,
                    )

                    RoomStatus.REVEAL_OUTSIDER -> OnlineRevealPhase(
                        room = room,
                        players = players,
                        isHost = isHost,
                        isEn = isEn,
                        onProceed = onProceedToGuess,
                    )

                    RoomStatus.OUTSIDER_GUESS -> OnlineGuessPhase(
                        room = room,
                        myUid = myUid,
                        isHost = isHost,
                        isEn = isEn,
                        onSubmitGuess = onSubmitGuess,
                        onForceFinalize = { onFinalizeRound("") },
                    )

                    RoomStatus.ROUND_SUMMARY, RoomStatus.MATCH_OVER -> OnlineSummaryPhase(
                        room = room,
                        players = players,
                        isHost = isHost,
                        isEn = isEn,
                        onNextRound = onNextRound,
                        onReturnToLobby = onReturnToLobby,
                    )

                    RoomStatus.LOBBY -> Unit
                }
            }
        }

        if (room.chatEnabled) {
            FloatingActionButton(
                onClick = {
                    uiSound.play(UiSoundType.TAP)
                    showChat = true
                },
                containerColor = ElectricCyan,
                contentColor = DeepNavy,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp),
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = if (isEn) "Room chat" else "دردشة الغرفة")
            }
        }

        if (showChat) {
            RoomChatOverlay(
                messages = messages,
                myUid = myUid,
                isEn = isEn,
                onSend = onSendChat,
                onDismiss = { showChat = false },
            )
        }
    }
}

@Composable
private fun OnlineRoleReveal(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    me: OnlinePlayer?,
    secret: OnlineSecretRole?,
    isHost: Boolean,
    isEn: Boolean,
    onToggleReady: (Boolean) -> Unit,
    onStartPlaying: () -> Unit,
) {
    var peeked by remember(room.currentRound) { mutableStateOf(!room.tvDisplayMode) }
    val readyCount = players.count { it.isReady }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = if (isEn) {
                "Your Secret Card ($readyCount/${players.size} ready)"
            } else {
                "بطاقتك السرية ($readyCount/${players.size} جاهزين)"
            },
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        LiquidGlassCard(
            elevated = true,
            accentColor = if (!peeked) ElectricCyan else if (secret?.isOutsider == true) RoseImposter else EmeraldSuccess,
            onClick = { peeked = !peeked },
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!peeked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isEn) "Tap to show or hide your role" else "اضغط لإظهار أو إخفاء دورك",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                        )
                    }
                } else if (secret == null || secret.roundNumber != room.currentRound) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isEn) "Preparing your secret card..." else "جاري تجهيز بطاقتك السرية...",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftIce,
                        )
                    }
                } else if (secret.isOutsider) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = if (isEn) "Stealth & Bluff" else "تمويه",
                            icon = Icons.Rounded.VisibilityOff,
                            color = RoseImposter,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isEn) "You are the Outsider!" else "أنت برا السالفة!",
                            style = MaterialTheme.typography.displayLarge,
                            color = RoseImposter,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isEn) {
                                "Pack: ${secret.categoryTitle}\nListen closely and figure out the word!"
                            } else {
                                "القسم: ${secret.categoryTitle}\nحاول تفهم السالفة من كلامهم!"
                            },
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = if (isEn) "Insider" else "داخل السالفة",
                            icon = Icons.Rounded.CheckCircle,
                            color = EmeraldSuccess,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(secret.secretWord, style = MaterialTheme.typography.displayLarge, color = EmeraldSuccess, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isEn) "Drop subtle hints without revealing the word!" else "لمّح بدون ما تكشف الكلمة!",
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidGlassSecondaryButton(
                text = if (me?.isReady == true) {
                    if (isEn) "Ready ✓ (Tap to cancel)" else "جاهز ✓ (اضغط للإلغاء)"
                } else {
                    if (isEn) "I'm Ready!" else "أنا جاهز!"
                },
                tint = if (me?.isReady == true) EmeraldSuccess else ElectricCyan,
                onClick = { onToggleReady(!(me?.isReady ?: false)) },
                modifier = Modifier.fillMaxWidth(),
            )
            if (isHost) {
                LiquidGlassPrimaryButton(
                    text = if (isEn) "Start Discussion / Play Now" else "ابدأ النقاش / اللعب الآن",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onStartPlaying,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OnlineClassicPhase(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    isHost: Boolean,
    isEn: Boolean,
    onNextTurn: () -> Unit,
    onGoToVoting: () -> Unit,
) {
    val asker = players.firstOrNull { it.uid == room.currentTurnUid } ?: players.firstOrNull()
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LiquidGlassCard(elevated = true, accentColor = ElectricCyan) {
            Text(
                text = if (isEn) "Current Question Turn" else "الدور الحالي في الأسئلة",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isEn) {
                    "It's ${asker?.name ?: "-"}'s turn to ask anyone!"
                } else {
                    "دور ${asker?.name ?: "-"} يسأل أي لاعب يختاره!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
        }

        LiquidGlassCard(accentColor = AmberGold) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberGold)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Suggested Question" else "سؤال مقترح",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("«${room.questionText}»", style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }

        Spacer(Modifier.weight(1f))
        if (isHost) {
            LiquidGlassSecondaryButton(
                text = if (isEn) "Next Player + New Question" else "اللاعب التالي + سؤال جديد",
                icon = Icons.Rounded.SkipNext,
                onClick = onNextTurn,
                modifier = Modifier.fillMaxWidth(),
            )
            LiquidGlassPrimaryButton(
                text = if (isEn) "Done Discussing — Vote Now!" else "خلصنا النقاش — وقت التصويت!",
                icon = Icons.Rounded.HowToVote,
                onClick = onGoToVoting,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to advance turn or start voting..." else "بانتظار المضيف لنقل الدور أو فتح التصويت...",
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun OnlineAnswersInputPhase(
    players: List<OnlinePlayer>,
    me: OnlinePlayer?,
    secret: OnlineSecretRole?,
    isHost: Boolean,
    isEn: Boolean,
    onSubmitAnswer: (String) -> Unit,
    onShowBoard: () -> Unit,
) {
    var answerDraft by remember(me?.uid, secret?.roundNumber) { mutableStateOf(me?.answer ?: "") }
    val submittedCount = players.count { it.answer.isNotBlank() }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LiquidGlassChip(
            text = if (isEn) "$submittedCount of ${players.size} answered" else "تم إرسال $submittedCount من ${players.size}",
            color = VioletAura,
        )
        LiquidGlassCard(elevated = true, accentColor = VioletAura) {
            Text(
                text = secret?.promptText ?: if (isEn) "Write your secret answer:" else "اكتب جوابك السري:",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = answerDraft,
                onValueChange = { if (it.length <= 100) answerDraft = it },
                placeholder = { Text(if (isEn) "Type your answer..." else "اكتب إجابتك هنا...", color = MutedSlate) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { if (answerDraft.isNotBlank()) onSubmitAnswer(answerDraft) }
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = PureWhite.copy(alpha = 0.25f),
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            LiquidGlassPrimaryButton(
                text = if (me?.answer?.isNotBlank() == true) {
                    if (isEn) "Update My Answer ✓" else "تحديث جوابي ✓"
                } else {
                    if (isEn) "Submit Answer" else "إرسال جوابي"
                },
                enabled = answerDraft.isNotBlank(),
                onClick = { onSubmitAnswer(answerDraft) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.weight(1f))
        if (isHost) {
            LiquidGlassPrimaryButton(
                text = if (isEn) "Reveal Answers Board ($submittedCount/${players.size})" else "عرض لوحة الأجوبة للجميع ($submittedCount/${players.size})",
                onClick = onShowBoard,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to reveal everyone's answers..." else "بانتظار المضيف لعرض لوحة الأجوبة...",
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun OnlineDrawingPhase(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    strokes: List<OnlineStroke>,
    myUid: String,
    myName: String,
    isHost: Boolean,
    isEn: Boolean,
    onAddStroke: (Long, List<Pair<Float, Float>>) -> Unit,
    onUndoStroke: () -> Unit,
    onNextTurn: () -> Unit,
) {
    val activeDrawer = players.firstOrNull { it.uid == room.currentTurnUid }
    val isMyTurn = room.currentTurnUid == myUid
    val inkColors = listOf(ElectricCyan, RoseImposter, NeonTeal, AmberGold, PureWhite, VioletAura)
    var selectedColor by remember { mutableLongStateOf(inkColors.first().value.toLong()) }
    val currentPoints = remember { mutableStateListOf<Pair<Float, Float>>() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LiquidGlassCard(accentColor = NeonTeal, contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isMyTurn) {
                        if (isEn) "Your turn to draw ($myName)!" else "دورك الآن بالرسم ($myName)!"
                    } else {
                        if (isEn) "Drawing now: ${activeDrawer?.name ?: "-"}" else "يرسم الآن: ${activeDrawer?.name ?: "-"}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isMyTurn) NeonTeal else PureWhite,
                )
                val uiSound = LocalUiSound.current
                if (isMyTurn) {
                    IconButton(onClick = {
                        uiSound.play(UiSoundType.BACK)
                        onUndoStroke()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = if (isEn) "Undo" else "تراجع", tint = SoftIce)
                    }
                }
            }
        }

        LiquidGlassCard(
            elevated = true,
            accentColor = ElectricCyan,
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            val latestOnAddStroke by rememberUpdatedState(onAddStroke)
            val roundStrokes = remember(strokes, room.currentRound) {
                strokes.filter { it.roundNumber == room.currentRound }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepNavy.copy(alpha = 0.78f))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isMyTurn) {
                                Modifier.pointerInput(myUid, selectedColor) {
                                    detectDragGestures(
                                        onDragStart = { off ->
                                            val w = size.width.toFloat().coerceAtLeast(1f)
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            currentPoints.clear()
                                            currentPoints.add((off.x / w).coerceIn(0f, 1f) to (off.y / h).coerceIn(0f, 1f))
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val w = size.width.toFloat().coerceAtLeast(1f)
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            currentPoints.add((change.position.x / w).coerceIn(0f, 1f) to (change.position.y / h).coerceIn(0f, 1f))
                                        },
                                        onDragEnd = {
                                            if (currentPoints.size >= 2) {
                                                latestOnAddStroke(selectedColor, currentPoints.toList())
                                            }
                                            currentPoints.clear()
                                        },
                                        onDragCancel = { currentPoints.clear() },
                                    )
                                }
                            } else Modifier
                        )
                ) {
                    roundStrokes.forEach { st ->
                        if (st.points.size >= 2) {
                            val path = Path().apply {
                                val first = st.points.first()
                                moveTo(first.first * size.width, first.second * size.height)
                                for (i in 1 until st.points.size) {
                                    lineTo(st.points[i].first * size.width, st.points[i].second * size.height)
                                }
                            }
                            drawPath(path, Color(st.colorArgb.toULong()), style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                    if (currentPoints.size >= 2) {
                        val path = Path().apply {
                            moveTo(currentPoints[0].first * size.width, currentPoints[0].second * size.height)
                            for (i in 1 until currentPoints.size) {
                                lineTo(currentPoints[i].first * size.width, currentPoints[i].second * size.height)
                            }
                        }
                        drawPath(path, Color(selectedColor.toULong()), style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }

        if (isMyTurn) {
            val uiSound = LocalUiSound.current
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                inkColors.forEach { color ->
                    val raw = color.value.toLong()
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (raw == selectedColor) 3.dp else 1.dp, PureWhite, CircleShape)
                            .clickable {
                                uiSound.play(UiSoundType.TOGGLE)
                                selectedColor = raw
                            }
                    )
                }
            }
        }
        if (isHost) {
            LiquidGlassPrimaryButton(
                text = if (isEn) "Next Drawer / Finish Drawing" else "الرسام التالي / إنهاء الرسم",
                onClick = onNextTurn,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to switch drawing turn..." else "بانتظار المضيف لنقل دور الرسم...",
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun OnlineBoardReviewPhase(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    strokes: List<OnlineStroke>,
    isHost: Boolean,
    isEn: Boolean,
    onGoToVoting: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (room.mode == GameMode.DRAWING) {
                if (isEn) "Shared Drawing Board" else "اللوحة الجماعية"
            } else {
                if (isEn) "Secret Answers Board" else "لوحة الأجوبة السرية"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )
        if (room.mode == GameMode.DRAWING) {
            val roundStrokes = remember(strokes, room.currentRound) {
                strokes.filter { it.roundNumber == room.currentRound }
            }
            LiquidGlassCard(elevated = true, accentColor = NeonTeal, contentPadding = PaddingValues(6.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                Canvas(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(DeepNavy.copy(alpha = 0.8f))) {
                    roundStrokes.forEach { st ->
                        if (st.points.size >= 2) {
                            val path = Path().apply {
                                moveTo(st.points[0].first * size.width, st.points[0].second * size.height)
                                for (i in 1 until st.points.size) {
                                    lineTo(st.points[i].first * size.width, st.points[i].second * size.height)
                                }
                            }
                            drawPath(path, Color(st.colorArgb.toULong()), style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(players, key = { it.uid }) { p ->
                    LiquidGlassCard(accentColor = ElectricCyan, contentPadding = PaddingValues(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium, color = AmberGold)
                            Text("«${p.answer.ifBlank { "-" }}»", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        }
                    }
                }
            }
        }
        if (isHost) {
            LiquidGlassPrimaryButton(
                text = if (isEn) "Start Voting Now" else "ابدأ التصويت الآن",
                icon = Icons.Rounded.HowToVote,
                onClick = onGoToVoting,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to open voting..." else "بانتظار المضيف لفتح التصويت...",
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun OnlineVotingPhase(
    players: List<OnlinePlayer>,
    me: OnlinePlayer?,
    myUid: String,
    isHost: Boolean,
    isEn: Boolean,
    onCastVote: (String) -> Unit,
    onRevealOutsiders: () -> Unit,
) {
    val votedCount = players.count { it.voteTargetUid.isNotBlank() }
    val suspects = players.filter { it.uid != myUid }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassCard(accentColor = RoseImposter) {
            Text(
                text = if (isEn) "Secret Vote ($votedCount/${players.size} voted)" else "التصويت السري ($votedCount/${players.size} صوّتوا)",
                style = MaterialTheme.typography.labelLarge,
                color = RoseImposter,
            )
            Text(
                text = if (isEn) "Who do you suspect is the outsider?" else "من تشك إنه برا السالفة؟",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suspects, key = { it.uid }) { suspect ->
                val selected = me?.voteTargetUid == suspect.uid
                LiquidGlassCard(
                    elevated = selected,
                    accentColor = if (selected) RoseImposter else ElectricCyan,
                    onClick = { onCastVote(suspect.uid) },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(suspect.name, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(
                            text = if (selected) (if (isEn) "Voted ✓" else "تم التصويت ✓") else (if (isEn) "Vote" else "صوّت"),
                            color = if (selected) RoseImposter else ElectricCyan,
                        )
                    }
                }
            }
        }
        if (isHost) {
            LiquidGlassPrimaryButton(
                text = if (isEn) "Reveal Outsiders ($votedCount/${players.size})" else "كشف اللي برا السالفة ($votedCount/${players.size})",
                onClick = onRevealOutsiders,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to reveal outsiders..." else "بانتظار المضيف لكشف النتيجة...",
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun OnlineRevealPhase(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    isHost: Boolean,
    isEn: Boolean,
    onProceed: () -> Unit,
) {
    val outsiders = players.filter { it.uid in room.outsiderUids }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Spacer(Modifier.height(10.dp))
        LiquidGlassCard(elevated = true, accentColor = RoseImposter) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoseImposter, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isEn) "The Outsiders are:" else "اللي برا السالفة هم:",
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftIce,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = outsiders.joinToString(if (isEn) " & " else " و ") { it.name }.ifBlank { "-" },
                    style = MaterialTheme.typography.displayLarge,
                    color = RoseImposter,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (isHost) {
            LiquidGlassPrimaryButton(
                text = if (isEn) "Outsider's Guess Chance" else "فرصة المخادع يخمن السالفة",
                onClick = onProceed,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = if (isEn) "Waiting for host to continue..." else "بانتظار المضيف للمتابعة...",
                color = MutedSlate,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun OnlineGuessPhase(
    room: OnlineRoom,
    myUid: String,
    isHost: Boolean,
    isEn: Boolean,
    onSubmitGuess: (String) -> Unit,
    onForceFinalize: () -> Unit,
) {
    val amOutsider = myUid in room.outsiderUids
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassCard(accentColor = AmberGold) {
            Text(
                text = if (amOutsider) {
                    if (isEn) "Your last chance! Guess the secret word:" else "فرصتك! خمن إيش كانت السالفة:"
                } else {
                    if (isEn) "Waiting for the outsider to guess the word..." else "بانتظار اللي برا السالفة يخمن الكلمة..."
                },
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }
        if (amOutsider) {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(room.guessOptions) { option ->
                    LiquidGlassCard(
                        accentColor = ElectricCyan,
                        onClick = { onSubmitGuess(option) },
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Text(option, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    }
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
            if (isHost) {
                LiquidGlassSecondaryButton(
                    text = if (isEn) "Skip & Score Round" else "تخطي واحتساب النقاط",
                    onClick = onForceFinalize,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun OnlineSummaryPhase(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    isHost: Boolean,
    isEn: Boolean,
    onNextRound: () -> Unit,
    onReturnToLobby: () -> Unit,
) {
    val ranked = remember(players) { players.sortedByDescending { it.score } }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassCard(elevated = true, accentColor = EmeraldSuccess) {
            Text(
                text = if (isEn) "The secret word was:" else "كلمة السالفة كانت:",
                style = MaterialTheme.typography.labelLarge,
                color = SoftIce,
            )
            Text(room.revealedSecretWord, style = MaterialTheme.typography.displayLarge, color = EmeraldSuccess)
            if (room.outsiderGuess.isNotBlank()) {
                Text(
                    text = if (isEn) "Outsider guessed: ${room.outsiderGuess}" else "تخمين المخادع: ${room.outsiderGuess}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberGold,
                )
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ranked, key = { it.uid }) { p ->
                val isFirst = ranked.firstOrNull()?.uid == p.uid && room.status == RoomStatus.MATCH_OVER
                LiquidGlassCard(
                    accentColor = if (isFirst) AmberGold else ElectricCyan,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFirst) "👑 ${p.name}" else p.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            if (p.lastReason.isNotBlank()) {
                                Text(p.lastReason, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${p.score}", style = MaterialTheme.typography.titleLarge, color = AmberGold)
                        }
                    }
                }
            }
        }

        if (isHost) {
            if (room.status == RoomStatus.MATCH_OVER) {
                LiquidGlassPrimaryButton(
                    text = if (isEn) "Back to Lobby & Play Again" else "العودة للّوبي وتجديد اللعب",
                    onClick = onReturnToLobby,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                LiquidGlassPrimaryButton(
                    text = if (isEn) "Start Round ${room.currentRound + 1} of ${room.totalRounds}" else "ابدأ الجولة ${room.currentRound + 1} من ${room.totalRounds}",
                    onClick = onNextRound,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Text(
                text = if (room.status == RoomStatus.MATCH_OVER) {
                    if (isEn) "Waiting for host to return to lobby..." else "بانتظار المضيف للعودة للّوبي..."
                } else {
                    if (isEn) "Waiting for host to start the next round..." else "بانتظار المضيف لبدء الجولة التالية..."
                },
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}
