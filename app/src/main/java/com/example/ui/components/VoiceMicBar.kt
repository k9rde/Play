package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce

@Composable
fun VoiceMicBar(
    isEn: Boolean,
    micEnabledInRoom: Boolean,
    hasPermission: Boolean,
    isRecording: Boolean,
    isLiveMicOpen: Boolean,
    micAmplitude: Float,
    speakerMuted: Boolean,
    activeSpeakerName: String?,
    onStartPushToTalk: () -> Unit,
    onStopPushToTalk: () -> Unit,
    onToggleLiveMic: () -> Unit,
    onToggleSpeakerMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!micEnabledInRoom) return

    val uiSound = LocalUiSound.current
    var pendingLiveAfterPerm by remember { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            if (pendingLiveAfterPerm) {
                onToggleLiveMic()
            }
        } else {
            permissionDeniedNote = true
        }
        pendingLiveAfterPerm = false
    }

    val pulseTransition = rememberInfiniteTransition(label = "voice_wave")
    val pulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "mic_pulse",
    )

    LiquidGlassCard(
        elevated = isRecording || activeSpeakerName != null,
        accentColor = when {
            isRecording -> EmeraldSuccess
            activeSpeakerName != null -> AmberGold
            else -> ElectricCyan
        },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("voice_mic_bar"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Hold-to-Talk Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        val scale = if (isRecording) (1f + micAmplitude * 0.16f).coerceAtMost(1.22f) else 1f
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (isRecording) listOf(EmeraldSuccess, NeonTeal)
                            else listOf(ElectricCyan.copy(alpha = 0.25f), NeonTeal.copy(alpha = 0.2f))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isRecording) EmeraldSuccess else ElectricCyan.copy(alpha = 0.65f),
                        shape = CircleShape,
                    )
                    .pointerInput(hasPermission) {
                        detectTapGestures(
                            onPress = {
                                if (!hasPermission) {
                                    pendingLiveAfterPerm = false
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    return@detectTapGestures
                                }
                                onStartPushToTalk()
                                tryAwaitRelease()
                                onStopPushToTalk()
                            }
                        )
                    }
                    .testTag("push_to_talk_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = if (isEn) "Hold to speak" else "اضغط مطولاً للتحدث",
                    tint = if (isRecording) DeepNavy else PureWhite,
                    modifier = Modifier.size(24.dp),
                )
            }

            // Live Status & Active Speaker
            Column(modifier = Modifier.weight(1f)) {
                val statusLabel = when {
                    permissionDeniedNote -> if (isEn) "Allow mic permission to speak" else "فعّل إذن المايكروفون للتحدث"
                    isLiveMicOpen -> if (isEn) "Live Mic ON (Speaking...)" else "المايك المباشر مفتوح..."
                    isRecording -> if (isEn) "Recording voice clip..." else "جاري تسجيل صوتك..."
                    activeSpeakerName != null -> if (isEn) "$activeSpeakerName is speaking..." else "$activeSpeakerName يتحدث الآن..."
                    else -> if (isEn) "Hold mic to talk or open Live Mic" else "اضغط مطولاً للتحدث أو افتح المايك الحر"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = when {
                        permissionDeniedNote -> RoseImposter
                        isRecording -> EmeraldSuccess
                        activeSpeakerName != null -> AmberGold
                        else -> PureWhite
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Equalizer Bars
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val activeLevel = when {
                        isRecording -> micAmplitude.coerceAtLeast(0.22f)
                        activeSpeakerName != null -> 0.55f * pulse
                        else -> 0.08f
                    }
                    repeat(12) { idx ->
                        val factor = ((idx % 4) + 1) / 4f
                        val barW = 10.dp
                        val barH = (4f + (activeLevel * factor * 10f)).coerceIn(3f, 14f).dp
                        Box(
                            modifier = Modifier
                                .width(barW)
                                .height(barH)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        isRecording -> EmeraldSuccess
                                        activeSpeakerName != null -> AmberGold
                                        else -> PureWhite.copy(alpha = 0.2f)
                                    }
                                )
                        )
                    }
                }
            }

            // Live Open Mic Toggle Chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isLiveMicOpen) EmeraldSuccess.copy(alpha = 0.24f)
                        else PureWhite.copy(alpha = 0.1f)
                    )
                    .border(
                        1.dp,
                        if (isLiveMicOpen) EmeraldSuccess else PureWhite.copy(alpha = 0.2f),
                        RoundedCornerShape(14.dp),
                    )
                    .clickable {
                        uiSound.play(UiSoundType.TOGGLE)
                        if (!hasPermission) {
                            pendingLiveAfterPerm = true
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onToggleLiveMic()
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("live_mic_toggle"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = if (isLiveMicOpen) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = null,
                        tint = if (isLiveMicOpen) EmeraldSuccess else SoftIce,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isLiveMicOpen) (if (isEn) "ON" else "مفتوح") else (if (isEn) "Open" else "حر"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isLiveMicOpen) EmeraldSuccess else SoftIce,
                    )
                }
            }

            // Speaker Mute Button
            IconButton(
                onClick = {
                    uiSound.play(UiSoundType.TOGGLE)
                    onToggleSpeakerMute()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.1f))
                    .testTag("speaker_mute_button"),
            ) {
                Icon(
                    imageVector = if (speakerMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isEn) "Mute room audio" else "كتم صوت الغرفة",
                    tint = if (speakerMuted) RoseImposter else ElectricCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
