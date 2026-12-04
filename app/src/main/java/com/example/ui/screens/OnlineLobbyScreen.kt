package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.data.localizedTitle
import com.example.model.GameMode
import com.example.model.OnlinePlayer
import com.example.model.OnlineRoom
import com.example.model.RoomChatMessage
import com.example.model.SalfahCategory
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSecondaryButton
import com.example.ui.components.QrCodeBox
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
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnlineLobbyScreen(
    room: OnlineRoom,
    players: List<OnlinePlayer>,
    messages: List<RoomChatMessage>,
    categories: List<SalfahCategory>,
    myUid: String,
    isEn: Boolean,
    isBusy: Boolean,
    errorMessage: String?,
    hasMicPermission: Boolean,
    isRecording: Boolean,
    isLiveMicOpen: Boolean,
    micAmplitude: Float,
    speakerMuted: Boolean,
    activeSpeakerUid: String?,
    activeSpeakerName: String?,
    onStartPushToTalk: () -> Unit,
    onStopPushToTalk: () -> Unit,
    onToggleLiveMic: () -> Unit,
    onToggleSpeakerMute: () -> Unit,
    onOpenVipPerks: () -> Unit,
    onUpdateSettings: (
        mode: GameMode,
        totalRounds: Int,
        selectedCategories: List<String>,
        multipleOutsiders: Boolean,
        tvDisplay: Boolean,
        chatEnabled: Boolean,
        micEnabled: Boolean,
    ) -> Unit,
    onStartRound: () -> Unit,
    onSendChat: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onDismissError: () -> Unit,
) {
    val context = LocalContext.current
    val isHost = room.hostUid == myUid
    val hostName = players.firstOrNull { it.uid == room.hostUid }?.name
        ?: if (isEn) "Host" else "المضيف"
    var settingsExpanded by remember { mutableStateOf(true) }
    var showInviteQrModal by remember { mutableStateOf(false) }
    var showChatModal by remember { mutableStateOf(false) }
    var infoPopupText by remember { mutableStateOf<Pair<String, String>?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }
    val uiSound = LocalUiSound.current

    LaunchedEffect(copiedNotice) {
        if (copiedNotice) {
            delay(2500L)
            copiedNotice = false
        }
    }

    BackHandler { onLeaveRoom() }

    infoPopupText?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoPopupText = null },
            containerColor = MidnightOcean,
            title = { Text(title, color = PureWhite) },
            text = { Text(body, color = SoftIce) },
            confirmButton = {
                TextButton(onClick = { infoPopupText = null }) {
                    Text(if (isEn) "OK" else "حسناً", color = ElectricCyan)
                }
            },
        )
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Notice" else "تنبيه", color = RoseImposter) },
            text = { Text(errorMessage, color = SoftIce) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(if (isEn) "OK" else "موافق", color = ElectricCyan)
                }
            },
        )
    }

    fun copyRoomCode() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Room Code", room.roomCode))
        copiedNotice = true
    }

    fun shareInviteLink() {
        val shareText = if (isEn) {
            "Join my Barra Al-Salfah room!\nRoom Code: ${room.roomCode}\n${GameViewModel.REPO_BASE}/?room=${room.roomCode}\nDirect App Link: barra://room/${room.roomCode}"
        } else {
            "تعال العب معنا برا السالفة!\nرمز الغرفة: ${room.roomCode}\n${GameViewModel.REPO_BASE}/?room=${room.roomCode}\nفتح مباشر بالتطبيق: barra://room/${room.roomCode}"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(
                Intent.createChooser(intent, if (isEn) "Share Room Link" else "مشاركة رابط الغرفة")
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Room Code Header (Leave, Share, Room Code + Copy)
            item(key = "room_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidGlassCard(
                        onClick = onLeaveRoom,
                        contentPadding = PaddingValues(12.dp),
                        accentColor = RoseImposter,
                        modifier = Modifier.testTag("leave_room_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = if (isEn) "Leave room" else "خروج من الغرفة",
                            tint = RoseImposter,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    LiquidGlassCard(
                        onClick = { shareInviteLink() },
                        contentPadding = PaddingValues(12.dp),
                        accentColor = ElectricCyan,
                        modifier = Modifier.testTag("share_room_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = if (isEn) "Share room" else "مشاركة الغرفة",
                            tint = ElectricCyan,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    LiquidGlassCard(
                        elevated = true,
                        accentColor = AmberGold,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = if (isEn) "Room Code" else "رمز الغرفة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                )
                                Text(
                                    text = room.roomCode.toCharArray().joinToString(" "),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                    ),
                                    color = AmberGold,
                                )
                            }
                            LiquidGlassChip(
                                text = if (copiedNotice) (if (isEn) "Copied" else "تم النسخ") else (if (isEn) "Copy" else "انسخ"),
                                icon = Icons.Rounded.ContentCopy,
                                color = if (copiedNotice) EmeraldSuccess else ElectricCyan,
                                onClick = ::copyRoomCode,
                                modifier = Modifier.testTag("copy_room_code_chip"),
                            )
                        }
                    }
                }
            }

            // Host-Sponsored Free VIP Room Badge
            item(key = "host_vip_sponsor_banner") {
                LiquidGlassCard(
                    onClick = onOpenVipPerks,
                    accentColor = AmberGold,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("host_vip_sponsor_badge"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) {
                                    "Sponsored by $hostName • All VIP Perks Free"
                                } else {
                                    "الغرفة برعاية $hostName • كل مزايا VIP مجانية"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold,
                            )
                        }
                        Text(
                            text = if (isEn) "Details" else "التفاصيل",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }
            }

            // Collapsible Room Settings Card
            item(key = "room_settings") {
                LiquidGlassCard(
                    elevated = true,
                    accentColor = ElectricCyan,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                uiSound.play(UiSoundType.TOGGLE)
                                settingsExpanded = !settingsExpanded
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = ElectricCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Settings" else "الإعدادات",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        Icon(
                            imageVector = if (settingsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isEn) "Toggle settings" else "طي أو توسيع الإعدادات",
                            tint = SoftIce,
                        )
                    }

                    AnimatedVisibility(visible = settingsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            if (!isHost) {
                                Text(
                                    text = if (isEn) {
                                        "View only — the room host controls these settings"
                                    } else {
                                        "للمشاهدة فقط — يتحكم بإعدادات الغرفة المضيف"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSlate,
                                )
                            }
                            // TV Display Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Tv, contentDescription = null, tint = NeonTeal)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isEn) "Show game on TV screen" else "اعرض اللعبة على شاشة",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                    )
                                    IconButton(
                                        onClick = {
                                            infoPopupText = if (isEn) {
                                                "TV Display Mode" to "Keeps secret words hidden on your screen until tapped so you can safely mirror to a shared TV!"
                                            } else {
                                                "العرض على شاشة" to "يخفي الكلمات السرية الحساسة عن الشاشة المشتركة حتى يشاهد الجميع النتائج والرسمات بدون حرق!"
                                            }
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Switch(
                                    checked = room.tvDisplayMode,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        uiSound.play(UiSoundType.TOGGLE)
                                        onUpdateSettings(
                                            room.mode,
                                            room.totalRounds,
                                            room.selectedCategoryIds,
                                            room.multipleOutsiders,
                                            checked,
                                            room.chatEnabled,
                                            room.micEnabled,
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = AmberGold),
                                )
                            }

                            // Mode Selector (Classic, Answers, Drawing)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isEn) "Mode" else "النمط",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MutedSlate,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    GameMode.entries.forEach { m ->
                                        val selected = room.mode == m
                                        LiquidGlassChip(
                                            text = if (isEn) m.titleEn else m.shortTitleAr,
                                            selected = selected,
                                            color = if (selected) AmberGold else ElectricCyan,
                                            onClick = if (isHost) {
                                                {
                                                    onUpdateSettings(
                                                        m,
                                                        room.totalRounds,
                                                        room.selectedCategoryIds,
                                                        room.multipleOutsiders,
                                                        room.tvDisplayMode,
                                                        room.chatEnabled,
                                                        room.micEnabled,
                                                    )
                                                }
                                            } else null,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }

                            // Total Rounds Stepper (- 3 +)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isEn) "Rounds" else "عدد الجولات",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    IconButton(
                                        enabled = isHost && room.totalRounds > 1,
                                        onClick = {
                                            uiSound.play(UiSoundType.TAP)
                                            onUpdateSettings(
                                                room.mode,
                                                (room.totalRounds - 1).coerceAtLeast(1),
                                                room.selectedCategoryIds,
                                                room.multipleOutsiders,
                                                room.tvDisplayMode,
                                                room.chatEnabled,
                                                room.micEnabled,
                                            )
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite.copy(alpha = 0.12f)),
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = if (isEn) "Decrease rounds" else "نقص جولة", tint = PureWhite)
                                    }
                                    Text(
                                        text = "${room.totalRounds}",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = AmberGold,
                                    )
                                    IconButton(
                                        enabled = isHost && room.totalRounds < 10,
                                        onClick = {
                                            uiSound.play(UiSoundType.TAP)
                                            onUpdateSettings(
                                                room.mode,
                                                (room.totalRounds + 1).coerceAtMost(10),
                                                room.selectedCategoryIds,
                                                room.multipleOutsiders,
                                                room.tvDisplayMode,
                                                room.chatEnabled,
                                                room.micEnabled,
                                            )
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite.copy(alpha = 0.12f)),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = if (isEn) "Increase rounds" else "زد جولة", tint = PureWhite)
                                    }
                                }
                            }

                            // Multi-select Packs (الباقات)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isEn) {
                                        "Packs (${room.selectedCategoryIds.size} selected)"
                                    } else {
                                        "الباقات (${room.selectedCategoryIds.size} مختارة)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MutedSlate,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    categories.forEach { cat ->
                                        val isPicked = cat.id in room.selectedCategoryIds
                                        LiquidGlassChip(
                                            text = cat.localizedTitle(isEn),
                                            selected = isPicked,
                                            color = if (isPicked) AmberGold else cat.accentColor,
                                            onClick = if (isHost) {
                                                {
                                                    val next = if (isPicked && room.selectedCategoryIds.size > 1) {
                                                        room.selectedCategoryIds - cat.id
                                                    } else if (!isPicked) {
                                                        room.selectedCategoryIds + cat.id
                                                    } else {
                                                        room.selectedCategoryIds
                                                    }
                                                    onUpdateSettings(
                                                        room.mode,
                                                        room.totalRounds,
                                                        next,
                                                        room.multipleOutsiders,
                                                        room.tvDisplayMode,
                                                        room.chatEnabled,
                                                        room.micEnabled,
                                                    )
                                                }
                                            } else null,
                                        )
                                    }
                                }
                            }

                            // Multiple Outsiders Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEn) "Multiple Outsiders" else "أكثر من شخص برا السالفة",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                    )
                                    IconButton(
                                        onClick = {
                                            infoPopupText = if (isEn) {
                                                "Multiple Outsiders" to "When 5 or more players are in the room, 2 players are chosen as outsiders!"
                                            } else {
                                                "أكثر من مخادع" to "عند وجود 5 لاعبين فأكثر، يتم اختيار لاعبين اثنين برا السالفة لمضاعفة التحدي والحماس!"
                                            }
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Switch(
                                    checked = room.multipleOutsiders,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        uiSound.play(UiSoundType.TOGGLE)
                                        onUpdateSettings(
                                            room.mode,
                                            room.totalRounds,
                                            room.selectedCategoryIds,
                                            checked,
                                            room.tvDisplayMode,
                                            room.chatEnabled,
                                            room.micEnabled,
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = AmberGold),
                                )
                            }

                            // Live Voice Mic Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = EmeraldSuccess)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (isEn) "Voice Mic" else "المايك (الدردشة الصوتية)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                        )
                                        Text(
                                            text = if (room.micEnabled) {
                                                if (isEn) "Enabled" else "مفعّل"
                                            } else {
                                                if (isEn) "Disabled" else "معطّل"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (room.micEnabled) EmeraldSuccess else MutedSlate,
                                        )
                                    }
                                }
                                Switch(
                                    checked = room.micEnabled,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        uiSound.play(UiSoundType.TOGGLE)
                                        onUpdateSettings(
                                            room.mode,
                                            room.totalRounds,
                                            room.selectedCategoryIds,
                                            room.multipleOutsiders,
                                            room.tvDisplayMode,
                                            room.chatEnabled,
                                            checked,
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = EmeraldSuccess),
                                )
                            }

                            // Chat Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isEn) "Text Chat" else "الدردشة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                                Switch(
                                    checked = room.chatEnabled,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        uiSound.play(UiSoundType.TOGGLE)
                                        onUpdateSettings(
                                            room.mode,
                                            room.totalRounds,
                                            room.selectedCategoryIds,
                                            room.multipleOutsiders,
                                            room.tvDisplayMode,
                                            checked,
                                            room.micEnabled,
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = AmberGold),
                                )
                            }
                        }
                    }
                }
            }

            // Players Roster (Up to 20, Host Crown, Speaking Indicator)
            item(key = "online_players_list") {
                LiquidGlassCard(accentColor = VioletAura, contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isEn) "Players in Room (${players.size}/20)" else "اللاعبون في الغرفة (${players.size}/20)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        if (players.size < 3) {
                            Text(
                                text = if (isEn) "Need at least 3 players" else "تحتاجون 3 لاعبين على الأقل",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        players.forEach { p ->
                            val isPlayerHost = p.uid == room.hostUid
                            val isSpeaking = activeSpeakerUid == p.uid || (p.uid == myUid && isRecording)
                            val color = playerAvatarColors[p.colorIndex % playerAvatarColors.size]
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSpeaking) EmeraldSuccess.copy(alpha = 0.24f) else color.copy(alpha = 0.16f))
                                    .border(
                                        width = if (isSpeaking) 1.5.dp else 1.dp,
                                        color = when {
                                            isSpeaking -> EmeraldSuccess
                                            isPlayerHost -> AmberGold.copy(alpha = 0.7f)
                                            else -> color.copy(alpha = 0.45f)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (isPlayerHost) "👑 ${p.name}" else p.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                )
                                if (isSpeaking) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Voice Chat Mic Bar
            if (room.micEnabled) {
                item(key = "lobby_voice_mic") {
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
            }

            // Invite Friends + Start Round Buttons
            item(key = "lobby_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassPrimaryButton(
                        text = if (isEn) "Invite Friends (QR & Link)" else "اعزم أصحابك",
                        icon = Icons.Rounded.Share,
                        accentStart = AmberGold,
                        accentEnd = Color(0xFFF59E0B),
                        onClick = { showInviteQrModal = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("invite_friends_button"),
                    )

                    if (isHost) {
                        LiquidGlassPrimaryButton(
                            text = if (isBusy) {
                                if (isEn) "Preparing..." else "جاري التحضير..."
                            } else {
                                if (isEn) "Start Game Now" else "ابدأ اللعبة الآن"
                            },
                            icon = Icons.Rounded.PlayArrow,
                            enabled = players.size >= 3 && !isBusy,
                            onClick = onStartRound,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_online_game_button"),
                        )
                    } else {
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Waiting for host to start..." else "في انتظار المضيف لبدء الجولة...",
                            enabled = false,
                            onClick = {},
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // Floating Chat FAB
        if (room.chatEnabled) {
            FloatingActionButton(
                onClick = {
                    uiSound.play(UiSoundType.TAP)
                    showChatModal = true
                },
                containerColor = ElectricCyan,
                contentColor = DeepNavy,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("room_chat_fab"),
            ) {
                Icon(Icons.Rounded.ChatBubble, contentDescription = if (isEn) "Room chat" else "دردشة الغرفة")
            }
        }

        if (showInviteQrModal) {
            InviteFriendsQrModal(
                roomCode = room.roomCode,
                isEn = isEn,
                onShareLink = ::shareInviteLink,
                onDismiss = { showInviteQrModal = false },
            )
        }

        if (showChatModal) {
            RoomChatOverlay(
                messages = messages,
                myUid = myUid,
                isEn = isEn,
                onSend = onSendChat,
                onDismiss = { showChatModal = false },
            )
        }
    }
}

@Composable
fun InviteFriendsQrModal(
    roomCode: String,
    isEn: Boolean = false,
    onShareLink: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF1F2B56), MidnightOcean)))
                .border(1.2.dp, PureWhite.copy(alpha = 0.25f), shape)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isEn) "Invite Your Friends" else "اعزم أصحابك",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            Text(
                text = if (isEn) "You need at least 3 players" else "تحتاجون 3 لاعبين على الأقل",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftIce.copy(alpha = 0.85f),
            )
            QrCodeBox(
                content = "${GameViewModel.REPO_BASE}/?room=$roomCode",
                modifier = Modifier.size(210.dp),
            )
            Text(
                text = roomCode.toCharArray().joinToString(" "),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                ),
                color = AmberGold,
            )
            Text(
                text = if (isEn) {
                    "Nearby friends can scan the QR code; send the invite link to remote friends!"
                } else {
                    "اللي جنبك يمسح الباركود، والبعيد ارسل له الرابط"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SoftIce,
                textAlign = TextAlign.Center,
            )
            LiquidGlassPrimaryButton(
                text = if (isEn) "Send Link" else "ارسل الرابط",
                icon = Icons.Rounded.Share,
                accentStart = AmberGold,
                accentEnd = Color(0xFFF59E0B),
                onClick = onShareLink,
                modifier = Modifier.fillMaxWidth(),
            )
            LiquidGlassSecondaryButton(
                text = if (isEn) "Back" else "رجوع",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun RoomChatOverlay(
    messages: List<RoomChatMessage>,
    myUid: String,
    isEn: Boolean = false,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    val uiSound = LocalUiSound.current
    val listState = rememberLazyListState()

    BackHandler { onDismiss() }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun submitChat() {
        if (draft.isNotBlank()) {
            uiSound.play(UiSoundType.PRIMARY)
            onSend(draft)
            draft = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        LiquidGlassCard(
            elevated = true,
            accentColor = ElectricCyan,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 460.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isEn) "Room Chat" else "دردشة الغرفة",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                )
                IconButton(onClick = {
                    uiSound.play(UiSoundType.BACK)
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isEn) "Close chat" else "إغلاق الدردشة", tint = SoftIce)
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .height(260.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.messageId }) { msg ->
                    val mine = msg.senderUid == myUid
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (mine) ElectricCyan.copy(alpha = 0.16f) else PureWhite.copy(alpha = 0.08f))
                            .padding(10.dp),
                    ) {
                        Text(
                            text = msg.senderName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mine) ElectricCyan else AmberGold,
                        )
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 240) draft = it },
                    placeholder = { Text(if (isEn) "Type a message..." else "اكتب رسالة...", color = MutedSlate) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitChat() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = PureWhite.copy(alpha = 0.25f),
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { submitChat() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElectricCyan),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = if (isEn) "Send" else "إرسال", tint = DeepNavy)
                }
            }
        }
    }
}
