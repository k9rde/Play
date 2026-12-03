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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppSettings
import com.example.model.GameMode
import com.example.model.Player
import com.example.model.SalfahCategory
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura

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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Banner Card
            item(key = "hero_banner") {
                LiquidGlassCard(
                    elevated = true,
                    accentColor = ElectricCyan,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_party_hero_1796321724846),
                            contentDescription = "خلفية لعبة برا السالفة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            DeepNavy.copy(alpha = 0.25f),
                                            DeepNavy.copy(alpha = 0.88f),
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
                                    text = "120Hz • زجاجي سائل",
                                    icon = Icons.Rounded.Speed,
                                    color = NeonTeal,
                                )
                                LiquidGlassChip(
                                    text = "التحديثات",
                                    icon = Icons.Rounded.SystemUpdate,
                                    color = ElectricCyan,
                                    onClick = onOpenUpdateModal,
                                    modifier = Modifier.testTag("hero_update_chip"),
                                )
                            }

                            Column {
                                Text(
                                    text = "برا السالفة",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = PureWhite,
                                )
                                Text(
                                    text = "جمعتكم أحلى مع 3 أنماط لعب: الكلاسيكي، الأجوبة السرية، والرسم الجماعي!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftIce.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }
            }

            // Game Mode Selector
            item(key = "mode_selector") {
                SectionHeader(
                    title = "اختر نمط اللعب",
                    subtitle = "مستوحاة من أحدث أوضاع اللعب الجماعي",
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GameMode.entries.forEach { mode ->
                        val isSelected = mode == selectedMode
                        val modeColor = when (mode) {
                            GameMode.CLASSIC -> ElectricCyan
                            GameMode.ANSWERS -> VioletAura
                            GameMode.DRAWING -> NeonTeal
                        }
                        val modeIcon = when (mode) {
                            GameMode.CLASSIC -> Icons.Rounded.Forum
                            GameMode.ANSWERS -> Icons.Rounded.QuestionAnswer
                            GameMode.DRAWING -> Icons.Rounded.Brush
                        }
                        LiquidGlassCard(
                            elevated = isSelected,
                            accentColor = modeColor,
                            onClick = { onSelectMode(mode) },
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mode_card_${mode.name.lowercase()}")
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            1.5.dp,
                                            modeColor.copy(alpha = 0.85f),
                                            RoundedCornerShape(24.dp),
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(modeColor.copy(alpha = if (isSelected) 0.28f else 0.14f))
                                        .border(1.dp, modeColor.copy(alpha = 0.45f), RoundedCornerShape(15.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = modeIcon,
                                        contentDescription = mode.titleAr,
                                        tint = modeColor,
                                        modifier = Modifier.size(25.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = mode.titleAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                        )
                                        LiquidGlassChip(
                                            text = mode.badgeAr,
                                            color = modeColor,
                                            selected = isSelected,
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = mode.subtitleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftIce.copy(alpha = 0.82f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Players Roster Card
            item(key = "players_card") {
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
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = null,
                                tint = ElectricCyan,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "اللاعبون (${players.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                        }
                        if (players.any { it.score > 0 }) {
                            LiquidGlassChip(
                                text = "تصفير النقاط",
                                icon = Icons.Rounded.Refresh,
                                color = AmberGold,
                                onClick = onResetScores,
                                modifier = Modifier.testTag("reset_scores_chip"),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Add player input row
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
                                    text = "اكتب اسم لاعب جديد...",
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

                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(listOf(ElectricCyan, SkyGlow))
                                )
                                .clickable {
                                    if (newPlayerName.isNotBlank()) {
                                        onAddPlayer(newPlayerName)
                                        newPlayerName = ""
                                    }
                                }
                                .testTag("add_player_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "إضافة لاعب",
                                tint = DeepNavy,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Players horizontal scrollable roster
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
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
                                    Text(
                                        text = player.name.take(1),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                    )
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
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = AmberGold,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "${player.score}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberGold,
                                            )
                                        }
                                    }
                                }
                                if (players.size > 3) {
                                    IconButton(
                                        onClick = { onRemovePlayer(player.id) },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "حذف ${player.name}",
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

                    Spacer(Modifier.height(10.dp))
                    val outsiderText = if (settings.outsiderCount == 0) {
                        if (players.size >= 7) "تلقائي (2 برا السالفة)" else "تلقائي (1 برا السالفة)"
                    } else {
                        "عدد اللي برا السالفة: ${settings.outsiderCount}"
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LiquidGlassChip(text = outsiderText, color = RoseImposter)
                        if (settings.chaosMode) {
                            LiquidGlassChip(
                                text = "وضع الفوضى مفعل",
                                icon = Icons.Rounded.AutoAwesome,
                                color = AmberGold,
                            )
                        }
                    }
                }
            }

            // Quick Category Selection
            item(key = "quick_categories") {
                SectionHeader(
                    title = "قسم السالفة",
                    subtitle = "اختر الفئة المناسبة لجلستكم",
                    trailing = {
                        LiquidGlassChip(
                            text = "كل الأقسام",
                            color = ElectricCyan,
                            onClick = onOpenCategoriesTab,
                        )
                    },
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val isSelected = cat.id == selectedCategoryId
                        LiquidGlassCard(
                            elevated = isSelected,
                            accentColor = cat.accentColor,
                            onClick = { onSelectCategory(cat.id) },
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .width(154.dp)
                                .testTag("quick_cat_${cat.id}")
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            1.5.dp,
                                            cat.accentColor,
                                            RoundedCornerShape(24.dp),
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cat.accentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.titleAr,
                                    tint = cat.accentColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = cat.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${cat.words.size} سالفة",
                                style = MaterialTheme.typography.labelSmall,
                                color = cat.accentColor,
                            )
                        }
                    }
                }
            }

            // Start Game CTA
            item(key = "start_cta") {
                val chosenCat = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()
                LiquidGlassPrimaryButton(
                    text = "ابدأ الجولة (${chosenCat.titleAr})",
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
