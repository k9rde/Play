package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.data.localizedTitle
import com.example.model.AppSettings
import com.example.model.GameMode
import com.example.model.Player
import com.example.model.SalfahCategory
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.extractRoomCodeFromLinkOrQr
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura
import com.google.firebase.auth.FirebaseUser

val playerAvatarColors = listOf(
    ElectricCyan,
    VioletAura,
    NeonTeal,
    AmberGold,
    RoseImposter,
    EmeraldSuccess,
    Color(0xFFFB923C),
    Color(0xFF60A5FA),
)

@Composable
fun HomeScreen(
    players: List<Player>,
    categories: List<SalfahCategory>,
    selectedMode: GameMode,
    selectedCategoryId: String,
    settings: AppSettings,
    signedInUser: FirebaseUser?,
    lastRoomCode: String,
    onlineBusy: Boolean,
    isAuthLoading: Boolean = false,
    onlineError: String?,
    authMessage: String?,
    onNicknameChange: (String) -> Unit,
    onToggleSound: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onCreateOnlineRoom: () -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onRejoinLastRoom: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenVipPerks: () -> Unit,
    onDismissMessages: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddPlayer: (String) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onResetScores: () -> Unit,
    onStartGame: () -> Unit,
    onOpenCategoriesTab: () -> Unit,
    onOpenUpdateModal: () -> Unit,
) {
    var newPlayerName by remember { mutableStateOf("") }
    var showJoinDialog by remember { mutableStateOf(false) }
    var joinCodeInput by remember { mutableStateOf("") }
    var modeInfoDialog by remember { mutableStateOf<GameMode?>(null) }

    val isEn = settings.languageCode == "en"
    val uiSound = LocalUiSound.current

    modeInfoDialog?.let { m ->
        AlertDialog(
            onDismissRequest = { modeInfoDialog = null },
            containerColor = MidnightOcean,
            title = { Text(if (isEn) m.titleEn else m.titleAr, color = PureWhite) },
            text = { Text(if (isEn) m.infoDetailsEn else m.infoDetailsAr, color = SoftIce) },
            confirmButton = {
                TextButton(onClick = { modeInfoDialog = null }) {
                    Text(if (isEn) "Got it" else "فهمت", color = ElectricCyan)
                }
            },
        )
    }

    if (showJoinDialog) {
        val cleanJoinCode = joinCodeInput.trim().uppercase()
        val canSubmitJoin = cleanJoinCode.length == 4 && cleanJoinCode.all { it.isLetterOrDigit() }
        fun submitJoin() {
            if (canSubmitJoin) {
                showJoinDialog = false
                onJoinOnlineRoom(cleanJoinCode)
                joinCodeInput = ""
            }
        }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Join Room" else "انضم لغرفة", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEn) "Enter the 4-character room code or paste invite link:" else "اكتب رمز الغرفة (4 حروف أو أرقام) أو الصق رابط الدعوة:",
                        color = SoftIce,
                    )
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { raw ->
                            val extracted = extractRoomCodeFromLinkOrQr(raw)
                            joinCodeInput = when {
                                extracted != null -> extracted
                                raw.length <= 4 -> raw.uppercase()
                                else -> raw.trim().take(4).uppercase()
                            }
                        },
                        placeholder = { Text("2YG6", color = MutedSlate) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitJoin() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = PureWhite.copy(alpha = 0.25f),
                            focusedTextColor = AmberGold,
                            unfocusedTextColor = AmberGold,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_room_code_input"),
                    )
                    LiquidGlassSecondaryButton(
                        text = if (isEn) "Scan Room QR Code" else "امسح باركود الغرفة بالكاميرا",
                        icon = Icons.Rounded.QrCodeScanner,
                        tint = ElectricCyan,
                        onClick = {
                            showJoinDialog = false
                            onOpenQrScanner()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSubmitJoin,
                    onClick = { submitJoin() },
                ) {
                    Text(
                        text = if (isEn) "Join" else "دخول",
                        color = if (canSubmitJoin) AmberGold else MutedSlate,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) {
                    Text(if (isEn) "Cancel" else "إلغاء", color = MutedSlate)
                }
            },
        )
    }

    val alertMsg = onlineError ?: authMessage
    if (alertMsg != null) {
        AlertDialog(
            onDismissRequest = onDismissMessages,
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Notice" else "تنبيه", color = AmberGold) },
            text = { Text(alertMsg, color = SoftIce) },
            confirmButton = {
                TextButton(onClick = onDismissMessages) {
                    Text(if (isEn) "OK" else "حسناً", color = ElectricCyan)
                }
            },
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 106.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Bar (Sound, Language, Rejoin, Updates)
            item(key = "top_utility_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.1f))
                                .border(1.dp, PureWhite.copy(alpha = 0.18f), CircleShape)
                                .clickable {
                                    uiSound.play(UiSoundType.TOGGLE, force = !settings.soundEffects)
                                    onToggleSound()
                                }
                                .testTag("sound_toggle_chip"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (settings.soundEffects) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (isEn) "Sound" else "الصوت",
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        LiquidGlassChip(
                            text = if (isEn) "العربية" else "English",
                            icon = Icons.Rounded.Language,
                            color = VioletAura,
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("language_toggle_chip"),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (signedInUser != null && lastRoomCode.isNotBlank()) {
                            LiquidGlassChip(
                                text = if (isEn) "Rejoin $lastRoomCode" else "أعد الانضمام",
                                icon = Icons.Rounded.Replay,
                                color = AmberGold,
                                onClick = onRejoinLastRoom,
                                modifier = Modifier.testTag("rejoin_room_chip"),
                            )
                        }
                        LiquidGlassChip(
                            text = if (isEn) "Updates" else "التحديثات",
                            icon = Icons.Rounded.SystemUpdate,
                            color = ElectricCyan,
                            onClick = onOpenUpdateModal,
                            modifier = Modifier.testTag("hero_update_chip"),
                        )
                    }
                }
            }

            // Hero Banner Card with Free VIP Gift Badge
            item(key = "hero_banner") {
                LiquidGlassCard(
                    elevated = true,
                    accentColor = ElectricCyan,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_party_hero_1796321724846),
                            contentDescription = if (isEn) "Barra Al-Salfah game banner" else "خلفية لعبة برا السالفة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            DeepNavy.copy(alpha = 0.28f),
                                            DeepNavy.copy(alpha = 0.92f),
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LiquidGlassChip(
                                    text = if (isEn) "120Hz • Liquid Glass" else "120Hz • زجاجي سائل",
                                    icon = Icons.Rounded.Speed,
                                    color = NeonTeal,
                                )
                                LiquidGlassChip(
                                    text = if (isEn) "VIP Perks: FREE" else "مزايا VIP مجاناً",
                                    icon = Icons.Rounded.CardGiftcard,
                                    color = AmberGold,
                                    onClick = onOpenVipPerks,
                                    modifier = Modifier.testTag("free_vip_gift_chip"),
                                )
                            }

                            Column {
                                Text(
                                    text = if (isEn) "Barra Al-Salfah" else "برا السالفة",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = PureWhite,
                                )
                                Text(
                                    text = if (isEn) {
                                        "Online rooms with Live Voice Mic, QR invite & 3 game modes!"
                                    } else {
                                        "غرف أونلاين مع مايك صوتي مباشر، مسح QR، و3 أنماط لعب!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftIce.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }
            }

            // Online Multiplayer Hub (Create Room / Join Room / Scan QR / Nickname / Auth)
            item(key = "online_hub_card") {
                LiquidGlassCard(elevated = true, accentColor = AmberGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MeetingRoom, contentDescription = null, tint = AmberGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Online Rooms" else "اللعب أونلاين (غرف جماعية)",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        if (signedInUser != null) {
                            LiquidGlassChip(
                                text = if (isEn) "Sign out" else "خروج",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                color = MutedSlate,
                                onClick = onSignOutGoogle,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = settings.nickname,
                        onValueChange = onNicknameChange,
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricCyan) },
                        placeholder = {
                            Text(
                                text = if (isEn) "Enter your nickname..." else "اكتب اسمك باللعبة...",
                                color = MutedSlate,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = PureWhite.copy(alpha = 0.25f),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nickname_input"),
                    )

                    Spacer(Modifier.height(12.dp))

                    if (signedInUser == null) {
                        LiquidGlassPrimaryButton(
                            text = when {
                                isAuthLoading && isEn -> "Signing in with Google..."
                                isAuthLoading -> "جاري تسجيل الدخول بـ Google..."
                                isEn -> "Sign in with Google for Online Rooms"
                                else -> "سجل دخولك بـ Google لإنشاء أو دخول غرفة"
                            },
                            icon = Icons.AutoMirrored.Rounded.Login,
                            enabled = !isAuthLoading,
                            accentStart = ElectricCyan,
                            accentEnd = SkyGlow,
                            onClick = onSignInGoogle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_signin_button"),
                        )
                        if (isAuthLoading) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = ElectricCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isEn) "Connecting to Google..." else "يتم الاتصال بحساب Google...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftIce,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Scan Room QR Code" else "امسح باركود الغرفة (QR)",
                            icon = Icons.Rounded.QrCodeScanner,
                            enabled = !isAuthLoading,
                            tint = NeonTeal,
                            onClick = onOpenQrScanner,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_qr_button"),
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Create Room" else "انشئ غرفة",
                                icon = Icons.Rounded.Add,
                                enabled = !onlineBusy,
                                accentStart = AmberGold,
                                accentEnd = Color(0xFFF59E0B),
                                onClick = onCreateOnlineRoom,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("create_room_button"),
                            )
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Join Room" else "انضم لغرفة",
                                icon = Icons.Rounded.GroupAdd,
                                enabled = !onlineBusy,
                                accentStart = RoseImposter,
                                accentEnd = Color(0xFFBE123C),
                                onClick = { showJoinDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("join_room_button"),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Scan Room QR Code (Instant Join)" else "امسح باركود الغرفة بالكاميرا",
                            icon = Icons.Rounded.QrCodeScanner,
                            tint = ElectricCyan,
                            enabled = !onlineBusy,
                            onClick = onOpenQrScanner,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_qr_button"),
                        )
                        if (onlineBusy) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = ElectricCyan,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isEn) "Connecting to room..." else "جاري الاتصال بالغرفة...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (isEn) "Game Modes" else "أنماط اللعب",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftIce,
                    )
                    Spacer(Modifier.height(8.dp))

                    // 3 Compact Mode Cards with (i) Info button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GameMode.entries.forEach { mode ->
                            val selected = mode == selectedMode
                            val color = when (mode) {
                                GameMode.CLASSIC -> ElectricCyan
                                GameMode.ANSWERS -> VioletAura
                                GameMode.DRAWING -> NeonTeal
                            }
                            val icon = when (mode) {
                                GameMode.CLASSIC -> Icons.Rounded.Forum
                                GameMode.ANSWERS -> Icons.Rounded.QuestionAnswer
                                GameMode.DRAWING -> Icons.Rounded.Brush
                            }
                            LiquidGlassCard(
                                elevated = selected,
                                accentColor = color,
                                onClick = { onSelectMode(mode) },
                                contentPadding = PaddingValues(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_card_${mode.name.lowercase()}")
                                    .then(
                                        if (selected) Modifier.border(1.5.dp, color, RoundedCornerShape(24.dp))
                                        else Modifier
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = if (isEn) "Details for ${mode.titleEn}" else "تفاصيل ${mode.shortTitleAr}",
                                        tint = MutedSlate,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable {
                                                uiSound.play(UiSoundType.TAP)
                                                modeInfoDialog = mode
                                            },
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isEn) mode.titleEn else mode.shortTitleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Local Pass-and-Play Players Roster Card
            item(key = "players_card") {
                SectionHeader(
                    title = if (isEn) "Pass & Play (Same Device)" else "اللعب المحلي (نفس الجوال)",
                    subtitle = if (isEn) "Play offline with friends around you" else "مرّر الجوال بين الأصحاب بدون إنترنت",
                )
                Spacer(Modifier.height(6.dp))
                LiquidGlassCard(
                    accentColor = VioletAura,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = ElectricCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Players (${players.size})" else "اللاعبون (${players.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        if (players.any { it.score > 0 }) {
                            LiquidGlassChip(
                                text = if (isEn) "Reset Scores" else "تصفير النقاط",
                                icon = Icons.Rounded.Refresh,
                                color = AmberGold,
                                onClick = onResetScores,
                                modifier = Modifier.testTag("reset_scores_chip"),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { if (it.length <= 18) newPlayerName = it },
                            placeholder = {
                                Text(
                                    text = if (isEn) "Add player name..." else "اكتب اسم لاعب جديد...",
                                    color = MutedSlate,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newPlayerName.isNotBlank()) {
                                        onAddPlayer(newPlayerName)
                                        newPlayerName = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = PureWhite.copy(alpha = 0.22f),
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                cursorColor = ElectricCyan,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_name_input"),
                        )

                        val canAddPlayer = newPlayerName.isNotBlank() && players.size < 20
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (canAddPlayer) {
                                        Brush.linearGradient(listOf(ElectricCyan, SkyGlow))
                                    } else {
                                        Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.14f), PureWhite.copy(alpha = 0.08f)))
                                    }
                                )
                                .clickable(enabled = canAddPlayer) {
                                    uiSound.play(UiSoundType.PRIMARY)
                                    onAddPlayer(newPlayerName)
                                    newPlayerName = ""
                                }
                                .testTag("add_player_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = if (isEn) "Add player" else "إضافة لاعب",
                                tint = if (canAddPlayer) DeepNavy else MutedSlate,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(players, key = { it.id }) { player ->
                            val pColor = playerAvatarColors[player.colorIndex % playerAvatarColors.size]
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(pColor.copy(alpha = 0.14f))
                                    .border(1.dp, pColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(pColor.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(player.name.take(1), style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = player.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (player.score > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("${player.score}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                                        }
                                    }
                                }
                                if (players.size > 3) {
                                    IconButton(
                                        onClick = {
                                            uiSound.play(UiSoundType.BACK)
                                            onRemovePlayer(player.id)
                                        },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = if (isEn) "Remove ${player.name}" else "حذف ${player.name}",
                                            tint = MutedSlate,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.width(6.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Quick Category Selection
            item(key = "quick_categories") {
                SectionHeader(
                    title = if (isEn) "Word Pack" else "قسم السالفة",
                    subtitle = if (isEn) "Pick the topic for this session" else "اختر الفئة المناسبة لجلستكم",
                    trailing = {
                        LiquidGlassChip(
                            text = if (isEn) "All Packs" else "كل الأقسام",
                            color = ElectricCyan,
                            onClick = onOpenCategoriesTab,
                        )
                    },
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        val isSelected = cat.id == selectedCategoryId
                        val catTitle = cat.localizedTitle(isEn)
                        LiquidGlassCard(
                            elevated = isSelected,
                            accentColor = cat.accentColor,
                            onClick = { onSelectCategory(cat.id) },
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .width(154.dp)
                                .testTag("quick_cat_${cat.id}")
                                .then(
                                    if (isSelected) Modifier.border(1.5.dp, cat.accentColor, RoundedCornerShape(24.dp))
                                    else Modifier
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cat.accentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(cat.icon, contentDescription = catTitle, tint = cat.accentColor, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = catTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isEn) "${cat.words.size} words" else "${cat.words.size} سالفة",
                                style = MaterialTheme.typography.labelSmall,
                                color = cat.accentColor,
                            )
                        }
                    }
                }
            }

            // Start Local Game CTA
            item(key = "start_cta") {
                val chosenCat = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()
                val chosenTitle = chosenCat.localizedTitle(isEn)
                LiquidGlassPrimaryButton(
                    text = if (isEn) "Start Local Round ($chosenTitle)" else "ابدأ جولة محلية ($chosenTitle)",
                    icon = Icons.Rounded.PlayArrow,
                    enabled = players.size >= 3,
                    onClick = onStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_game_button"),
                )
            }
        }
    }
}
