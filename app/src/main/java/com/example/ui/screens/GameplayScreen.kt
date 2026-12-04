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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.data.localizedTitle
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
import java.util.Locale

@Composable
fun GameplayScreen(
    round: ActiveRoundState,
    players: List<Player>,
    hapticsEnabled: Boolean,
    isEn: Boolean,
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
    val uiSound = LocalUiSound.current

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
            title = { Text(if (isEn) "End current round?" else "إنهاء الجولة الحالية؟", color = PureWhite) },
            text = {
                Text(
                    text = if (isEn) {
                        "If you exit now, this round will be canceled without scoring."
                    } else {
                        "إذا خرجت الآن ستلغى الجولة الحالية دون احتساب نقاطها."
                    },
                    color = SoftIce,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExitRound()
                }) {
                    Text(if (isEn) "Exit" else "خروج", color = RoseImposter)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(if (isEn) "Keep Playing" else "متابعة اللعب", color = ElectricCyan)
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
                    uiSound.play(UiSoundType.BACK)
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
                    contentDescription = if (isEn) "End round" else "إنهاء الجولة",
                    tint = PureWhite,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isEn) round.mode.titleEn else round.mode.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                Text(
                    text = if (isEn) {
                        "Pack: ${round.category.localizedTitle(true)}"
                    } else {
                        "القسم: ${round.category.localizedTitle(false)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = round.category.accentColor,
                )
            }

            LiquidGlassChip(
                text = if (isEn) "${players.size} Players" else "${players.size} لاعبين",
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
                    isEn = isEn,
                    onTogglePeek = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePeek()
                    },
                    onConfirmNext = onConfirmRoleSeen,
                )

                GamePhase.CLASSIC_DISCUSSION -> ClassicDiscussionPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onToggleTimer = onToggleTimer,
                    onNextPair = onNextQuestionPair,
                    onRefreshQuestion = onRefreshQuestion,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.ANSWERS_INPUT -> AnswersInputPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onSubmitAnswer = onSubmitSecretAnswer,
                )

                GamePhase.ANSWERS_BOARD -> AnswersBoardPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.DRAWING_TURN -> DrawingTurnPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onAddStroke = onAddStroke,
                    onUndoStroke = onUndoStroke,
                    onStartTurn = onStartDrawingTurn,
                    onFinishTurn = onAdvanceDrawingTurn,
                )

                GamePhase.DRAWING_REVIEW -> DrawingReviewPhase(
                    round = round,
                    isEn = isEn,
                    onGoToVoting = onGoToVoting,
                )

                GamePhase.VOTING -> VotingPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onCastVote = { suspectId ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCastVote(suspectId)
                    },
                )

                GamePhase.REVEAL_OUTSIDER -> RevealOutsiderPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onProceed = onProceedFromReveal,
                )

                GamePhase.OUTSIDER_GUESS -> OutsiderGuessPhase(
                    round = round,
                    players = players,
                    isEn = isEn,
                    onSubmitGuess = onSubmitOutsiderGuess,
                )

                GamePhase.ROUND_SUMMARY -> RoundSummaryPhase(
                    round = round,
                    isEn = isEn,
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
    isEn: Boolean,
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
                text = if (isEn) "Pass phone to: ${player.name}" else "مرّر الجوال إلى: ${player.name}",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (isEn) {
                    "Player ${round.currentRevealIndex + 1} of ${players.size}"
                } else {
                    "اللاعب ${round.currentRevealIndex + 1} من ${players.size}"
                },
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
                                contentDescription = if (isEn) "Reveal role" else "اكشف دورك",
                                tint = ElectricCyan,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = if (isEn) "Tap here to reveal your secret role" else "اضغط هنا لكشف دورك سراً",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isEn) "Make sure nobody else is peeking!" else "تأكد أن لا أحد ينظر للشاشة!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                        )
                    }
                } else if (isOutsider) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = if (isEn) "Stealth & Bluff" else "تسلل وتمويه",
                            icon = Icons.Rounded.VisibilityOff,
                            color = RoseImposter,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isEn) "You are the Outsider!" else "أنت برا السالفة!",
                            style = MaterialTheme.typography.displayLarge,
                            color = RoseImposter,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isEn) {
                                "Pack: (${round.category.localizedTitle(true)}). Listen closely and try to blend in!"
                            } else {
                                "التصنيف هو (${round.category.localizedTitle(false)}). اسمع كلامهم وحاول تلقط الموضوع بدون ما يكتشفونك!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassChip(
                            text = if (isEn) "Insider" else "أنت داخل السالفة",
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
                            text = if (isEn) {
                                "Drop clever hints without giving the word away!"
                            } else {
                                "لمّح بدون ما تفضح الكلمة، وركز على اللي يحاول يصرفها!"
                            },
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
                        if (isEn) "Got it — Pass to Next Player" else "فهمت، مرّر للاعب التالي"
                    } else {
                        if (isEn) "Everyone Ready! Start Round" else "الكل جاهز! ابدأ الجولة"
                    },
                    onClick = onConfirmNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_role_next_button"),
                )
            } else {
                LiquidGlassSecondaryButton(
                    text = if (isEn) "Tap the card above first" else "اضغط على البطاقة أعلاه أولاً",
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
    isEn: Boolean,
    onToggleTimer: () -> Unit,
    onNextPair: () -> Unit,
    onRefreshQuestion: () -> Unit,
    onGoToVoting: () -> Unit,
) {
    val asker = players.getOrNull(round.currentAskerIndex)
    val target = players.getOrNull(round.currentTargetIndex)
    val mins = round.timerRemainingSec / 60
    val secs = round.timerRemainingSec % 60
    val timeFormatted = String.format(Locale.US, "%02d:%02d", mins, secs)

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
                            text = if (isEn) "Timer: $timeFormatted" else "مؤقت النقاش: $timeFormatted",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (round.timerRemainingSec <= 15) RoseImposter else PureWhite,
                        )
                    }
                    val uiSound = LocalUiSound.current
                    IconButton(onClick = {
                        uiSound.play(UiSoundType.TOGGLE)
                        onToggleTimer()
                    }) {
                        Icon(
                            imageVector = if (round.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isEn) "Toggle timer" else "تشغيل أو إيقاف المؤقت",
                            tint = ElectricCyan,
                        )
                    }
                }
            }
        }

        item {
            LiquidGlassCard(elevated = true, accentColor = VioletAura) {
                Text(
                    text = if (isEn) "Current Question Pair" else "دور التحجير الحالي",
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
                        Text(if (isEn) "Asker" else "السائل", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = asker?.name ?: "-",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ElectricCyan,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isEn) "Target" else "المُجيب", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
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
                    text = if (isEn) "Next Turn (Switch Pair)" else "الدور التالي (تغيير الثنائي)",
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
                            text = if (isEn) "Smart Question Idea" else "اقتراح سؤال ذكي",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGold,
                        )
                    }
                    LiquidGlassChip(
                        text = if (isEn) "Swap" else "غير السؤال",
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
                text = if (isEn) "Done Discussing — Vote Now!" else "خلصنا النقاش — وقت التصويت!",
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
    isEn: Boolean,
    onSubmitAnswer: (String) -> Unit,
) {
    val player = players.getOrNull(round.currentAnswerPlayerIndex) ?: return
    val isOutsider = player.id in round.outsiderIds
    var answerText by remember(player.id, round.currentAnswerPlayerIndex) { mutableStateOf("") }
    var showPrompt by remember(player.id, round.currentAnswerPlayerIndex) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            LiquidGlassChip(
                text = if (isEn) {
                    "Secret Answers (${round.currentAnswerPlayerIndex + 1}/${players.size})"
                } else {
                    "نمط الأجوبة السرية (${round.currentAnswerPlayerIndex + 1}/${players.size})"
                },
                icon = Icons.Rounded.QuestionAnswer,
                color = VioletAura,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isEn) "Turn: ${player.name}" else "دور: ${player.name}",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            Text(
                text = if (isEn) {
                    "Reveal your question and write your answer secretly"
                } else {
                    "اكشف السؤال واكتب جوابك سراً بدون ما يشوفك أحد"
                },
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
                        text = if (isEn) "Are you ${player.name}?" else "هل أنت ${player.name}؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Spacer(Modifier.height(12.dp))
                    LiquidGlassPrimaryButton(
                        text = if (isEn) "Reveal My Question" else "إظهار سؤالي السري",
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
                    placeholder = { Text(if (isEn) "Type your answer..." else "اكتب إجابتك هنا...", color = MutedSlate) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (answerText.isNotBlank()) onSubmitAnswer(answerText)
                        }
                    ),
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
                    text = if (isEn) "Submit & Hide Screen" else "إرسال الجواب وإخفاء الشاشة",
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
    isEn: Boolean,
    onGoToVoting: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = if (isEn) "Secret Answers Board" else "لوحة الأجوبة السرية",
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )
        Text(
            text = if (isEn) {
                "Read everyone's answers and spot who looks suspicious!"
            } else {
                "اقرأوا إجابات الجميع وناقشوا أي جواب تحسون إنه «تصريفة»!"
            },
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
            text = if (isEn) "Ready to Vote!" else "كشفناهم! روح للتصويت",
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
    isEn: Boolean,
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
                        text = if (isEn) "Drawing Turn: ${drawer.name}" else "دور الرسم: ${drawer.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    Text(
                        text = if (round.isTimerRunning) {
                            if (isEn) "Time left: ${round.timerRemainingSec}s" else "الوقت المتبقي: ${round.timerRemainingSec} ث"
                        } else {
                            if (isEn) "Tap Start to draw (${round.timerRemainingSec}s)" else "اضغط ابدأ للرسم (${round.timerRemainingSec} ثانية)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (round.timerRemainingSec <= 5) RoseImposter else NeonTeal,
                    )
                }

                val uiSound = LocalUiSound.current
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = {
                        uiSound.play(UiSoundType.BACK)
                        onUndoStroke(drawer.id)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = if (isEn) "Undo" else "تراجع",
                            tint = SoftIce,
                        )
                    }
                    if (!round.isTimerRunning) {
                        LiquidGlassChip(
                            text = if (isEn) "Start" else "ابدأ",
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
            val latestIsTimerRunning by rememberUpdatedState(round.isTimerRunning)
            val latestOnStartTurn by rememberUpdatedState(onStartTurn)
            val latestOnAddStroke by rememberUpdatedState(onAddStroke)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepNavy.copy(alpha = 0.72f))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(drawer.id, selectedColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    if (!latestIsTimerRunning) latestOnStartTurn()
                                    currentPoints.clear()
                                    currentPoints.add((offset.x / w).coerceIn(0f, 1f) to (offset.y / h).coerceIn(0f, 1f))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    currentPoints.add(
                                        (change.position.x / w).coerceIn(0f, 1f) to
                                            (change.position.y / h).coerceIn(0f, 1f)
                                    )
                                },
                                onDragEnd = {
                                    if (currentPoints.size >= 2) {
                                        latestOnAddStroke(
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
            val uiSound = LocalUiSound.current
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
                            .clickable {
                                uiSound.play(UiSoundType.TOGGLE)
                                selectedColor = raw
                            }
                    )
                }
            }

            LiquidGlassPrimaryButton(
                text = if (round.currentDrawerIndex + 1 < players.size) {
                    if (isEn) "Done, Next" else "تم، التالي"
                } else {
                    if (isEn) "View Board" else "عرض اللوحة"
                },
                onClick = onFinishTurn,
            )
        }
    }
}

@Composable
private fun DrawingReviewPhase(
    round: ActiveRoundState,
    isEn: Boolean,
    onGoToVoting: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (isEn) "Final Shared Artwork" else "اللوحة الجماعية النهائية",
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )
        Text(
            text = if (isEn) {
                "Inspect the drawing: whose stroke feels completely off?"
            } else {
                "تأملوا الرسمة: من اللي شطح ورسم شيء غريب؟"
            },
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
            text = if (isEn) "Proceed to Voting!" else "انتقل للتصويت الآن!",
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
    isEn: Boolean,
    onCastVote: (String) -> Unit,
) {
    val voter = players.getOrNull(round.currentVoterIndex) ?: return
    val suspects = players.filter { it.id != voter.id }

    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassCard(accentColor = RoseImposter) {
            Text(
                text = if (isEn) {
                    "Secret Vote (${round.currentVoterIndex + 1}/${players.size})"
                } else {
                    "التصويت السري (${round.currentVoterIndex + 1}/${players.size})"
                },
                style = MaterialTheme.typography.labelLarge,
                color = RoseImposter,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isEn) "${voter.name}, who do you think is the outsider?" else "${voter.name}، من تشك إنه برا السالفة؟",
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
                            contentDescription = if (isEn) "Vote ${suspect.name}" else "صوت ضد ${suspect.name}",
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
    isEn: Boolean,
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
                        if (isEn) "Surprise! Chaos Round" else "مفاجأة! جولة الفوضى"
                    } else if (outsiders.size > 1) {
                        if (isEn) "The Outsiders are:" else "اللي برا السالفة هم:"
                    } else {
                        if (isEn) "The Outsider is:" else "اللي برا السالفة هو:"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftIce,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (round.isChaosAllOut) {
                        if (isEn) "Everyone was an outsider!" else "الكل كان برا السالفة!"
                    } else {
                        outsiders.joinToString(if (isEn) " & " else " و ") { it.name }
                    },
                    style = MaterialTheme.typography.displayLarge,
                    color = RoseImposter,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                if (!round.isChaosAllOut) {
                    LiquidGlassChip(
                        text = if (caught) {
                            if (isEn) "Caught by the group!" else "المجموعة صادته بالتصويت!"
                        } else {
                            if (isEn) "Escaped the vote!" else "المخادع قدر يهرب من التصويت!"
                        },
                        color = if (caught) EmeraldSuccess else AmberGold,
                    )
                }
            }
        }

        LiquidGlassPrimaryButton(
            text = if (round.isChaosAllOut) {
                if (isEn) "Show Results" else "عرض النتائج"
            } else {
                if (isEn) "Outsider's Last Chance: Guess the Word!" else "فرصة المخادع: تخمين السالفة!"
            },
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
    isEn: Boolean,
    onSubmitGuess: (String) -> Unit,
) {
    val outsiderNames = players.filter { it.id in round.outsiderIds }.joinToString(if (isEn) " & " else " و ") { it.name }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LiquidGlassCard(elevated = true, accentColor = AmberGold) {
            Text(
                text = if (isEn) "Last Chance for $outsiderNames!" else "الفرصة الأخيرة لـ $outsiderNames!",
                style = MaterialTheme.typography.headlineMedium,
                color = AmberGold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (round.outsiderIds.size > 1) {
                    if (isEn) {
                        "Agree on one secret word from these options to steal +100 bonus points:"
                    } else {
                        "اتفقوا على تخمين السالفة من الخيارات التالية لخطف 100 نقطة إضافية:"
                    }
                } else {
                    if (isEn) {
                        "Can you guess the secret word from these options to steal +100 bonus points?"
                    } else {
                        "تقدر تخمّن وش كانت السالفة من الخيارات التالية وتخطف 100 نقطة إضافية؟"
                    }
                },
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
    isEn: Boolean,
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
                        text = if (isEn) "The secret word was:" else "السالفة كانت:",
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
                        text = if (correct) {
                            if (isEn) "Guessed it right!" else "خمّنها صح!"
                        } else {
                            if (isEn) "Guessed: ${round.outsiderGuessWord}" else "خمّن: ${round.outsiderGuessWord}"
                        },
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
                                    LiquidGlassChip(
                                        text = if (isEn) "Outsider" else "برا السالفة",
                                        color = RoseImposter,
                                    )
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
                text = if (isEn) "Home" else "الرئيسية",
                onClick = onExit,
                modifier = Modifier.weight(1f),
            )
            LiquidGlassPrimaryButton(
                text = if (isEn) "New Round" else "جولة جديدة",
                icon = Icons.Rounded.Replay,
                onClick = onPlayAgain,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("play_again_button"),
            )
        }
    }
}
