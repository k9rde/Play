package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ActiveRoundState
import com.example.model.DrawStroke
import com.example.model.GamePhase
import com.example.model.Player
import com.example.ui.components.GlassDivider
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSecondaryButton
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
fun GameplayScreen(
    round: ActiveRoundState,
    players: List<Player>,
    hapticsEnabled: Boolean,
    onTogglePeek: () -> Unit,
    onConfirmRoleSeen: () -> Unit,
    onToggleTimer: () -> Unit,
    onNextQuestionPair: () -> Unit,
    onRefreshQuestion: () -> Unit,
    onSubmitSecretAnswer: (String) -> Unit,
    onAddStroke: (DrawStroke) -> Unit,
    onUndoStroke: (String) -> Unit,
    onStartDrawingTurn: () -> Unit,
    onAdvanceDrawingTurn: () -> Unit,
    onGoToVoting: () -> Unit,
    onCastVote: (String) -> Unit,
    onProceedFromReveal: () -> Unit,
    onSubmitOutsiderGuess: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onExitRound: () -> Unit,
) {
    var showExitDialog by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    BackHandler {
        if (round.phase == GamePhase.ROUND_SUMMARY) {
            onExitRound()
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = MidnightOcean,
            title = { Text("إنهاء الجولة الحالية؟", color = PureWhite) },
            text = {
                Text(
                    "إذا خرجت الآن ستلغى الجولة الحالية دون احتساب نقاطها.",
                    color = SoftIce,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExitRound()
                }) {
                    Text("خروج", color = RoseImposter)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("متابعة اللعب", color = ElectricCyan)
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    if (round.phase == GamePhase.ROUND_SUMMARY) onExitRound() else showExitDialog = true
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.08f))
                    .testTag("exit_round_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "إنهاء الجولة",
                    tint = PureWhite,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = round.mode.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                Text(
                    text = "القسم: ${round.category.titleAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = round.category.accentColor,
                )
            }

            LiquidGlassChip(
                text = "${players.size} لاعبين",
                color = ElectricCyan,
            )
        }

        Spacer(Modifier.height(12.dp))

        // Phase Content with 120Hz smooth scale + fade transition
        AnimatedContent(
            targetState = round.phase,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                    .togetherWith(fadeOut(tween(180)))
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            label = "game_phase_anim",
        ) { phase ->
            when (phase) {
                GamePhase.ROLE_REVEAL -> RoleRevealPhase(
                    round = round,
                    players = players,
                    onTogglePeek = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePeek()
                    },
                    onConfirmNext = onConfirmRoleSeen,
                )

                GamePhase.CLASSIC_DISCUSSION -> ClassicDiscussionPhase(
                    round = round,
                    players = players,
                    onToggleTimer = onToggleTimer,
                    onNextPair = onNextQuestionPair,
                    onRefreshQuestion = onRefreshQuestion,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.ANSWERS_INPUT -> AnswersInputPhase(
                    round = round,
                    players = players,
                    onSubmitAnswer = onSubmitSecretAnswer,
                )

                GamePhase.ANSWERS_BOARD -> AnswersBoardPhase(
                    round = round,
                    players = players,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.DRAWING_TURN -> DrawingTurnPhase(
                    round = round,
                    players = players,
                    onAddStroke = onAddStroke,
                    onUndoStroke = onUndoStroke,
                    onStartTurn = onStartDrawingTurn,
                    onFinishTurn = onAdvanceDrawingTurn,
                )

                GamePhase.DRAWING_REVIEW -> DrawingReviewPhase(
                    round = round,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.VOTING -> VotingPhase(
                    round = round,
                    players = players,
                    onCastVote = { suspectId ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCastVote(suspectId)
                    },
                )

                GamePhase.REVEAL_OUTSIDER -> RevealOutsiderPhase(
                    round = round,
                    players = players,
                    onProceed = onProceedFromReveal,
                )

                GamePhase.OUTSIDER_GUESS -> OutsiderGuessPhase(
                    round = round,
                    players = players,
                    onSubmitGuess = onSubmitOutsiderGuess,
                )

                GamePhase.ROUND_SUMMARY -> RoundSummaryPhase(
                    round = round,
                    onPlayAgain = onPlayAgain,
                    onExit = onExitRound,
                )
            }
        }
    }
}

@Composable
private fun RoleRevealPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onTogglePeek: () -> Unit,
    onConfirmNext: () -> Unit,
) {
    val player = players.getOrNull(round.currentRevealIndex) ?: return
    val isOutsider = player.id in round.outsiderIds
    val progress = (round.currentRevealIndex + 1).toFloat() / players.size.toFloat()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress },
                color = ElectricCyan,
                trackColor = PureWhite.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "مرّر الجوال إلى: ${player.name}",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "اللاعب ${round.currentRevealIndex + 1} من ${players.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
            )
        }

        LiquidGlassCard(
            elevated = true,
            accentColor = if (round.isRolePeeked) {
                if (isOutsider) RoseImposter else EmeraldSuccess
            } else {
                ElectricCyan
            },
            onClick = onTogglePeek,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .testTag("peek_role_card"),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!round.isRolePeeked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.18f))
                                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "اكشف دورك",
                                tint = ElectricCyan,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "اضغط هنا لكشف دورك سراً",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "تأكد أن لا أحد ينظر للشاشة!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                        )
                    }
                } else if (isOutsider) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = "تسلل وتمويه",
                            icon = Icons.Rounded.VisibilityOff,
                            color = RoseImposter,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "أنت برا السالفة!",
                            style = MaterialTheme.typography.displayLarge,
                            color = RoseImposter,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "التصنيف هو (${round.category.titleAr}). اسمع كلامهم وحاول تلقط الموضوع بدون ما يكتشفونك!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = "أنت داخل السالفة",
                            icon = Icons.Rounded.CheckCircle,
                            color = EmeraldSuccess,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = round.secretWord,
                            style = MaterialTheme.typography.displayLarge,
                            color = EmeraldSuccess,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "لمّح بدون ما تفضح الكلمة، وركز على اللي يحاول يصرفها!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            if (round.isRolePeeked) {
                LiquidGlassPrimaryButton(
                    text = if (round.currentRevealIndex + 1 < players.size) {
                        "فهمت، مرّر للاعب التالي"
                    } else {
                        "الكل جاهز! ابدأ الجولة"
                    },
                    onClick = onConfirmNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_role_next_button"),
                )
            } else {
                LiquidGlassSecondaryButton(
                    text = "اضغط على البطاقة أعلاه أولاً",
                    onClick = onTogglePeek,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ClassicDiscussionPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onToggleTimer: () -> Unit,
    onNextPair: () -> Unit,
    onRefreshQuestion: () -> Unit,
    onGoToVoting: () -> Unit,
) {
    val asker = players.getOrNull(round.currentAskerIndex)
    val target = players.getOrNull(round.currentTargetIndex)
    val mins = round.timerRemainingSec / 60
    val secs = round.timerRemainingSec % 60
    val timeFormatted = String.format("%02d:%02d", mins, secs)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            LiquidGlassCard(elevated = true, accentColor = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "مؤقت النقاش: $timeFormatted",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (round.timerRemainingSec <= 15) RoseImposter else PureWhite,
                        )
                    }
                    IconButton(onClick = onToggleTimer) {
                        Icon(
                            imageVector = if (round.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "تشغيل أو إيقاف المؤقت",
                            tint = ElectricCyan,
                        )
                    }
                }
            }
        }

        item {
            LiquidGlassCard(elevated = true, accentColor = VioletAura) {
                Text(
                    text = "دور التحجير الحالي",
                    style = MaterialTheme.typography.labelLarge,
                    color = VioletAura,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("السائل", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = asker?.name ?: "-",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ElectricCyan,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("المسؤول", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = target?.name ?: "-",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NeonTeal,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                LiquidGlassSecondaryButton(
                    text = "الدور التالي (تغيير الثنائي)",
                    icon = Icons.Rounded.SkipNext,
                    onClick = onNextPair,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = AmberGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "اقتراح سؤال ذكي",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGold,
                        )
                    }
                    LiquidGlassChip(
                        text = "غير السؤال",
                        color = AmberGold,
                        onClick = onRefreshQuestion,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "«${round.suggestedQuestion}»",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                )
            }
        }

        item {
            LiquidGlassPrimaryButton(
                text = "خلصنا النقاش — وقت التصويت!",
                icon = Icons.Rounded.HowToVote,
                onClick = onGoToVoting,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("go_to_voting_button"),
            )
        }
    }
}

@Composable
private fun AnswersInputPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onSubmitAnswer: (String) -> Unit,
) {
    val player = players.getOrNull(round.currentAnswerPlayerIndex) ?: return
    val isOutsider = player.id in round.outsiderIds
    var answerText by remember(player.id) { mutableStateOf("") }
    var showPrompt by remember(player.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassChip(
                text = "نمط الأجوبة السرية (${round.currentAnswerPlayerIndex + 1}/${players.size})",
                icon = Icons.Rounded.QuestionAnswer,
                color = VioletAura,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "دور: ${player.name}",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            Text(
                text = "اكشف السؤال واكتب جوابك سراً بدون ما يشوفك أحد",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
                textAlign = TextAlign.Center,
            )
        }

        LiquidGlassCard(elevated = true, accentColor = VioletAura) {
            if (!showPrompt) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = VioletAura,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "هل أنت ${player.name}؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Spacer(Modifier.height(12.dp))
                    LiquidGlassPrimaryButton(
                        text = "إظهار سؤالي السري",
                        onClick = { showPrompt = true },
                        accentStart = VioletAura,
                        accentEnd = ElectricCyan,
                    )
                }
            } else {
                Text(
                    text = if (isOutsider) round.outsiderPromptText else round.insiderPromptText,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = answerText,
                    onValueChange = { if (it.length <= 60) answerText = it },
                    placeholder = { Text("اكتب إجابتك هنا...", color = MutedSlate) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletAura,
                        unfocusedBorderColor = PureWhite.copy(alpha = 0.25f),
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                LiquidGlassPrimaryButton(
                    text = "إرسال الجواب وإخفاء الشاشة",
                    onClick = { onSubmitAnswer(answerText) },
                    enabled = answerText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AnswersBoardPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onGoToVoting: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "لوحة الأجوبة السرية",
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )
        Text(
            text = "اقرأوا إجابات الجميع وناقشوا أي جواب تحسون إنه «تصريفة»!",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftIce,
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(players, key = { it.id }) { player ->
                val ans = round.playerAnswers[player.id] ?: "-"
                val color = playerAvatarColors[player.colorIndex % playerAvatarColors.size]
                LiquidGlassCard(accentColor = color, contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = color,
                        )
                        Text(
                            text = "«$ans»",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        LiquidGlassPrimaryButton(
            text = "كشفناهم! روح للتصويت",
            icon = Icons.Rounded.HowToVote,
            onClick = onGoToVoting,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DrawingTurnPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onAddStroke: (DrawStroke) -> Unit,
    onUndoStroke: (String) -> Unit,
    onStartTurn: () -> Unit,
    onFinishTurn: () -> Unit,
) {
    val drawer = players.getOrNull(round.currentDrawerIndex) ?: return
    val inkColors = listOf(ElectricCyan, RoseImposter, NeonTeal, AmberGold, PureWhite, VioletAura)
    var selectedColor by remember { mutableLongStateOf(inkColors.first().value.toLong()) }
    val currentPoints = remember { mutableStateListOf<Pair<Float, Float>>() }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LiquidGlassCard(accentColor = NeonTeal, contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "دور الرسم: ${drawer.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Text(
                        text = if (round.isTimerRunning) {
                            "الوقت المتبقي: ${round.timerRemainingSec} ث"
                        } else {
                            "اضغط ابدأ للرسم (${round.timerRemainingSec} ثانية)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (round.timerRemainingSec <= 5) RoseImposter else NeonTeal,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { onUndoStroke(drawer.id) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "تراجع",
                            tint = SoftIce,
                        )
                    }
                    if (!round.isTimerRunning) {
                        LiquidGlassChip(
                            text = "ابدأ",
                            icon = Icons.Rounded.PlayArrow,
                            color = NeonTeal,
                            onClick = onStartTurn,
                        )
                    }
                }
            }
        }

        // Shared Drawing Canvas
        LiquidGlassCard(
            elevated = true,
            accentColor = ElectricCyan,
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepNavy.copy(alpha = 0.72f))
            ) {
                val w = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val h = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(drawer.id, selectedColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    if (!round.isTimerRunning) onStartTurn()
                                    currentPoints.clear()
                                    currentPoints.add((offset.x / w).coerceIn(0f, 1f) to (offset.y / h).coerceIn(0f, 1f))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentPoints.add(
                                        (change.position.x / w).coerceIn(0f, 1f) to
                                            (change.position.y / h).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (currentPoints.size >= 2) {
                                        onAddStroke(
                                            DrawStroke(
                                                points = currentPoints.toList(),
                                                colorArgb = selectedColor,
                                                playerId = drawer.id,
                                            )
                                        )
                                    }
                                    currentPoints.clear()
                                },
                                onDragCancel = { currentPoints.clear() },
                            )
                        }
                ) {
                    val drawAllStrokes = round.strokes + if (currentPoints.size >= 2) {
                        listOf(DrawStroke(currentPoints.toList(), selectedColor, playerId = drawer.id))
                    } else {
                        emptyList()
                    }

                    drawAllStrokes.forEach { stroke ->
                        if (stroke.points.size >= 2) {
                            val path = Path().apply {
                                val first = stroke.points.first()
                                moveTo(first.first * size.width, first.second * size.height)
                                for (i in 1 until stroke.points.size) {
                                    val pt = stroke.points[i]
                                    lineTo(pt.first * size.width, pt.second * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = Color(stroke.colorArgb.toULong()),
                                style = Stroke(
                                    width = stroke.strokeWidth,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Ink Color Picker + Finish Turn
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                inkColors.forEach { color ->
                    val raw = color.value.toLong()
                    val selected = raw == selectedColor
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) PureWhite else PureWhite.copy(alpha = 0.3f),
                                shape = CircleShape,
                            )
                            .clickable { selectedColor = raw }
                    )
                }
            }

            LiquidGlassPrimaryButton(
                text = if (round.currentDrawerIndex + 1 < players.size) "تم، التالي" else "عرض اللوحة",
                onClick = onFinishTurn,
            )
        }
    }
}

@Composable
private fun DrawingReviewPhase(
    round: ActiveRoundState,
    onGoToVoting: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "اللوحة الجماعية النهائية",
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )
        Text(
            text = "تأملوا الرسمة: من اللي شطح ورسم شيء غريب؟",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftIce,
        )

        LiquidGlassCard(
            elevated = true,
            accentColor = NeonTeal,
            contentPadding = PaddingValues(6.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepNavy.copy(alpha = 0.78f))
            ) {
                round.strokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path().apply {
                            val first = stroke.points.first()
                            moveTo(first.first * size.width, first.second * size.height)
                            for (i in 1 until stroke.points.size) {
                                val pt = stroke.points[i]
                                lineTo(pt.first * size.width, pt.second * size.height)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(stroke.colorArgb.toULong()),
                            style = Stroke(width = stroke.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }
        }

        LiquidGlassPrimaryButton(
            text = "انتقل للتصويت الآن!",
            icon = Icons.Rounded.HowToVote,
            onClick = onGoToVoting,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun VotingPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onCastVote: (String) -> Unit,
) {
    val voter = players.getOrNull(round.currentVoterIndex) ?: return
    val suspects = players.filter { it.id != voter.id }

    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassCard(accentColor = RoseImposter) {
            Text(
                text = "التصويت السري (${round.currentVoterIndex + 1}/${players.size})",
                style = MaterialTheme.typography.labelLarge,
                color = RoseImposter,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${voter.name}، من تشك إنه برا السالفة؟",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(suspects, key = { it.id }) { suspect ->
                val color = playerAvatarColors[suspect.colorIndex % playerAvatarColors.size]
                LiquidGlassCard(
                    accentColor = color,
                    onClick = { onCastVote(suspect.id) },
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.testTag("vote_for_${suspect.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(suspect.name.take(1), color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = suspect.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.HowToVote,
                            contentDescription = "صوت ضد ${suspect.name}",
                            tint = color,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RevealOutsiderPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onProceed: () -> Unit,
) {
    val outsiders = players.filter { it.id in round.outsiderIds }
    val caught = round.mostVotedSuspectIds.any { it in round.outsiderIds }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        LiquidGlassCard(
            elevated = true,
            accentColor = if (round.isChaosAllOut) AmberGold else RoseImposter,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (round.isChaosAllOut) AmberGold else RoseImposter,
                    modifier = Modifier.size(54.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (round.isChaosAllOut) {
                        "مفاجأة! جولة الفوضى"
                    } else if (outsiders.size > 1) {
                        "اللي برا السالفة هم:"
                    } else {
                        "اللي برا السالفة هو:"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftIce,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (round.isChaosAllOut) {
                        "الكل كان برا السالفة!"
                    } else {
                        outsiders.joinToString(" و ") { it.name }
                    },
                    style = MaterialTheme.typography.displayLarge,
                    color = RoseImposter,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                if (!round.isChaosAllOut) {
                    LiquidGlassChip(
                        text = if (caught) "المجموعة صادته بالتصويت!" else "المخادع قدر يهرب من التصويت!",
                        color = if (caught) EmeraldSuccess else AmberGold,
                    )
                }
            }
        }

        LiquidGlassPrimaryButton(
            text = if (round.isChaosAllOut) "عرض النتائج" else "فرصة المخادع: تخمين السالفة!",
            onClick = onProceed,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("proceed_to_guess_button"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutsiderGuessPhase(
    round: ActiveRoundState,
    players: List<Player>,
    onSubmitGuess: (String) -> Unit,
) {
    val outsiderNames = players.filter { it.id in round.outsiderIds }.joinToString(" و ") { it.name }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LiquidGlassCard(elevated = true, accentColor = AmberGold) {
            Text(
                text = "الفرصة الأخيرة لـ $outsiderNames!",
                style = MaterialTheme.typography.headlineMedium,
                color = AmberGold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "تقدر تخمّن وش كانت السالفة من الخيارات التالية وتخطف 100 نقطة إضافية؟",
                style = MaterialTheme.typography.bodyLarge,
                color = SoftIce,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            round.guessOptions.forEach { option ->
                LiquidGlassCard(
                    accentColor = ElectricCyan,
                    onClick = { onSubmitGuess(option) },
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("guess_option_$option"),
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundSummaryPhase(
    round: ActiveRoundState,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassCard(elevated = true, accentColor = EmeraldSuccess) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "السالفة كانت:",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftIce,
                    )
                    Text(
                        text = round.secretWord,
                        style = MaterialTheme.typography.headlineLarge,
                        color = EmeraldSuccess,
                    )
                }
                if (round.outsiderGuessWord != null) {
                    val correct = round.outsiderGuessWord == round.secretWord
                    LiquidGlassChip(
                        text = if (correct) "خمّنها صح!" else "خمّن: ${round.outsiderGuessWord}",
                        color = if (correct) AmberGold else RoseImposter,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(round.scoreDeltas, key = { it.playerId }) { entry ->
                LiquidGlassCard(
                    accentColor = if (entry.wasOutsider) RoseImposter else ElectricCyan,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = entry.playerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                                if (entry.wasOutsider) {
                                    Spacer(Modifier.width(8.dp))
                                    LiquidGlassChip(text = "برا السالفة", color = RoseImposter)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = entry.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (entry.delta > 0) AmberGold else MutedSlate,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "+${entry.delta}",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (entry.delta > 0) AmberGold else MutedSlate,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LiquidGlassSecondaryButton(
                text = "الرئيسية",
                onClick = onExit,
                modifier = Modifier.weight(1f),
            )
            LiquidGlassPrimaryButton(
                text = "جولة جديدة",
                icon = Icons.Rounded.Replay,
                onClick = onPlayAgain,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("play_again_button"),
            )
        }
    }
}
