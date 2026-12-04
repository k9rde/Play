package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.data.localizedDescription
import com.example.data.localizedTitle
import com.example.data.localizedWords
import com.example.model.SalfahCategory
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoriesScreen(
    categories: List<SalfahCategory>,
    selectedCategoryId: String,
    isEn: Boolean,
    onSelectAndPlay: (String) -> Unit,
    onCreateCustomCategory: (title: String, rawWords: String) -> Unit,
    onDeleteCustomCategory: (String) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val uiSound = LocalUiSound.current

    val filtered = remember(categories, searchQuery) {
        if (searchQuery.isBlank()) categories
        else categories.filter {
            it.titleAr.contains(searchQuery, ignoreCase = true) ||
                it.titleEn.contains(searchQuery, ignoreCase = true) ||
                it.words.any { w -> w.contains(searchQuery, ignoreCase = true) } ||
                it.wordsEn.any { w -> w.contains(searchQuery, ignoreCase = true) }
        }
    }

    if (showCreateDialog) {
        var packTitle by remember { mutableStateOf("") }
        var packWords by remember { mutableStateOf("") }
        val parsedWords = remember(packWords) {
            packWords.split("\n", "،", ",").map { it.trim() }.filter { it.isNotBlank() }.distinct()
        }
        val canSave = packTitle.isNotBlank() && parsedWords.size >= 4
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Custom Word Pack" else "حزمة سوالف مخصصة", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEn) {
                            "Enter a pack name and at least 4 words separated by commas or new lines:"
                        } else {
                            "أضف اسم القسم ثم اكتب على الأقل 4 كلمات مفصولة بفاصلة أو سطر جديد:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftIce,
                    )
                    OutlinedTextField(
                        value = packTitle,
                        onValueChange = { if (it.length <= 36) packTitle = it },
                        label = {
                            Text(
                                if (isEn) "Pack name (e.g. Childhood Memories)" else "اسم القسم (مثلاً: ذكريات الطفولة)",
                                color = MutedSlate,
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = PureWhite.copy(alpha = 0.2f),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                        ),
                    )
                    OutlinedTextField(
                        value = packWords,
                        onValueChange = { packWords = it },
                        label = {
                            Text(if (isEn) "Words (4+ items)" else "السوالف (4 كلمات فأكثر)", color = MutedSlate)
                        },
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = PureWhite.copy(alpha = 0.2f),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                        ),
                    )
                    Text(
                        text = if (isEn) {
                            "Added ${parsedWords.size}/4 required words"
                        } else {
                            "تمت إضافة ${parsedWords.size} من أصل 4 كلمات مطلوبة على الأقل"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (parsedWords.size >= 4) NeonTeal else RoseImposter,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSave,
                    onClick = {
                        onCreateCustomCategory(packTitle, packWords)
                        showCreateDialog = false
                    },
                ) {
                    Text(
                        text = if (isEn) "Save Pack" else "حفظ الحزمة",
                        color = if (canSave) ElectricCyan else MutedSlate,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(if (isEn) "Cancel" else "إلغاء", color = MutedSlate)
                }
            },
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                SectionHeader(
                    title = if (isEn) "Word Packs" else "أقسام السوالف",
                    subtitle = if (isEn) "13+ free packs & custom pack creator" else "13+ حزمة مجانية قابلة للتخصيص",
                    trailing = {
                        LiquidGlassChip(
                            text = if (isEn) "New Pack" else "حزمة جديدة",
                            icon = Icons.Rounded.Add,
                            color = NeonTeal,
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("create_custom_pack_button"),
                        )
                    },
                )
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(if (isEn) "Search packs or words..." else "ابحث عن قسم أو كلمة...", color = MutedSlate)
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricCyan)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = PureWhite.copy(alpha = 0.2f),
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            items(filtered, key = { it.id }) { cat ->
                val isSelected = cat.id == selectedCategoryId
                val isExpanded = expandedId == cat.id
                LiquidGlassCard(
                    elevated = isSelected || isExpanded,
                    accentColor = cat.accentColor,
                    onClick = { expandedId = if (isExpanded) null else cat.id },
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cat.accentColor.copy(alpha = 0.2f))
                                .border(1.dp, cat.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = cat.localizedTitle(isEn),
                                tint = cat.accentColor,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = cat.localizedTitle(isEn),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                )
                                if (isSelected) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = if (isEn) "Selected" else "مختار",
                                        tint = cat.accentColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = cat.localizedDescription(isEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                            )
                        }
                        if (cat.isCustom) {
                            IconButton(onClick = {
                                uiSound.play(UiSoundType.BACK)
                                onDeleteCustomCategory(cat.id)
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = if (isEn) "Delete pack" else "حذف القسم",
                                    tint = RoseImposter,
                                )
                            }
                        }
                    }

                    if (isExpanded) {
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val displayWords = cat.localizedWords(isEn)
                            displayWords.take(12).forEach { word ->
                                LiquidGlassChip(text = word, color = cat.accentColor)
                            }
                            if (displayWords.size > 12) {
                                LiquidGlassChip(
                                    text = if (isEn) "+${displayWords.size - 12} more" else "+${displayWords.size - 12} المزيد",
                                    color = MutedSlate,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        LiquidGlassPrimaryButton(
                            text = if (isEn) "Play This Pack Now" else "العب بهذا القسم الآن",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onSelectAndPlay(cat.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
