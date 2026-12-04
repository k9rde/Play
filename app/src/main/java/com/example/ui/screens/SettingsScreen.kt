package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.model.AppSettings
import com.example.ui.components.GlassDivider
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassSecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura
import com.example.ui.theme.WhatsAppGreen
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onTransparencyChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onToggleSmooth120Hz: (Boolean) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSetDiscussionSeconds: (Int) -> Unit,
    onSetDrawingSeconds: (Int) -> Unit,
    onSetOutsiderCount: (Int) -> Unit,
    onToggleChaosMode: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleForceRtl: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenVipPerks: () -> Unit,
    onCheckUpdates: () -> Unit,
    onResetScores: () -> Unit,
    onClearAllData: () -> Unit,
) {
    val context = LocalContext.current
    val isEn = settings.languageCode == "en"
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MidnightOcean,
            title = { Text(if (isEn) "Clear All Data?" else "مسح جميع البيانات؟", color = PureWhite) },
            text = {
                Text(
                    text = if (isEn) {
                        "Player names, scores, custom packs, and settings will be reset to defaults."
                    } else {
                        "سيتم مسح أسماء اللاعبين، النقاط، الحزم المخصصة، وإرجاع الإعدادات للافتراضي."
                    },
                    color = SoftIce,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onClearAllData()
                }) {
                    Text(if (isEn) "Clear All" else "مسح الكل", color = RoseImposter)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(if (isEn) "Cancel" else "إلغاء", color = ElectricCyan)
                }
            },
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "settings_header") {
                SectionHeader(
                    title = if (isEn) "Settings & Full Control" else "الإعدادات والتحكم الكامل",
                    subtitle = if (isEn) "Customize Liquid Glass, game timers, language & updates" else "خصص الشفافية الزجاجية، قوانين اللعب، والتحديثات",
                )
            }

            // 1. Updates & Version Control
            item(key = "updates_card") {
                LiquidGlassCard(elevated = true, accentColor = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = ElectricCyan)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(if (isEn) "Updates & Version" else "التحديثات والإصدار", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                Text(
                                    text = if (isEn) "Current version: v${BuildConfig.VERSION_NAME}" else "الإصدار الحالي: v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeonTeal,
                                )
                            }
                        }
                        LiquidGlassChip(text = "v${BuildConfig.VERSION_NAME}", color = ElectricCyan)
                    }

                    Spacer(Modifier.height(12.dp))
                    LiquidGlassPrimaryButton(
                        text = if (isEn) "Check for Updates" else "التحقق من التحديثات",
                        icon = Icons.Rounded.SystemUpdate,
                        onClick = onCheckUpdates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("check_updates_button"),
                    )

                    Spacer(Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = if (isEn) "Auto-Check Updates" else "التحقق التلقائي من التحديثات",
                        subtitle = if (isEn) "Automatically check GitHub Pages for new releases" else "فحص وجود إصدار جديد عبر GitHub Pages تلقائياً",
                        checked = settings.autoCheckUpdates,
                        onCheckedChange = onToggleAutoUpdate,
                    )

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Download Page" else "صفحة التحميل الرسمية",
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(GameViewModel.OFFICIAL_DOWNLOAD_PAGE))
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Free VIP Gift ✨" else "مزايا VIP مجاناً ✨",
                            tint = AmberGold,
                            onClick = onOpenVipPerks,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 2. Appearance & Liquid Glass Transparency Control
            item(key = "glass_appearance") {
                LiquidGlassCard(accentColor = VioletAura) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Opacity, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Liquid Glass & Language" else "مظهر Liquid Glass واللغة", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    }
                    Spacer(Modifier.height(10.dp))

                    val transparencyPct = (settings.glassTransparency * 100).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(if (isEn) "Glass Card Opacity" else "شفافية البطاقات الزجاجية", style = MaterialTheme.typography.titleMedium, color = SoftIce)
                        Text("$transparencyPct%", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    }
                    Slider(
                        value = settings.glassTransparency,
                        onValueChange = onTransparencyChange,
                        valueRange = 0.1f..0.95f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = PureWhite.copy(alpha = 0.2f),
                        ),
                        modifier = Modifier.testTag("glass_transparency_slider"),
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidGlassChip(
                            text = if (isEn) "Crystal" else "شفاف كريستالي",
                            selected = settings.glassTransparency < 0.35f,
                            color = ElectricCyan,
                            onClick = { onTransparencyChange(0.22f) },
                        )
                        LiquidGlassChip(
                            text = if (isEn) "Balanced" else "زجاجي متوازن",
                            selected = settings.glassTransparency in 0.35f..0.7f,
                            color = NeonTeal,
                            onClick = { onTransparencyChange(0.55f) },
                        )
                        LiquidGlassChip(
                            text = if (isEn) "Deep Frost" else "زجاجي عميق",
                            selected = settings.glassTransparency > 0.7f,
                            color = VioletAura,
                            onClick = { onTransparencyChange(0.85f) },
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    GlassDivider()
                    Spacer(Modifier.height(12.dp))

                    val blurPct = (settings.blurIntensity * 100).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BlurOn, contentDescription = null, tint = NeonTeal, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Backdrop Blur Intensity" else "شدة الضبابية الخلفية", style = MaterialTheme.typography.titleMedium, color = SoftIce)
                        }
                        Text("$blurPct%", style = MaterialTheme.typography.titleMedium, color = NeonTeal)
                    }
                    Slider(
                        value = settings.blurIntensity,
                        onValueChange = onBlurChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonTeal,
                            activeTrackColor = NeonTeal,
                            inactiveTrackColor = PureWhite.copy(alpha = 0.2f),
                        ),
                    )

                    SettingSwitchRow(
                        title = if (isEn) "Ultra-Smooth 120Hz Motion" else "حركة فائقة السلاسة 120Hz",
                        subtitle = if (isEn) "GPU-accelerated animations on high refresh displays" else "تشغيل مؤثرات GPU الفائقة على الشاشات السريعة",
                        checked = settings.smooth120Hz,
                        onCheckedChange = onToggleSmooth120Hz,
                        icon = Icons.Rounded.Speed,
                    )

                    SettingSwitchRow(
                        title = if (isEn) "English Interface" else "الواجهة الإنجليزية (English)",
                        subtitle = if (isEn) "Switch full app language between English & Arabic" else "تحويل كامل التطبيق بين العربية والإنجليزية",
                        checked = isEn,
                        onCheckedChange = { onToggleLanguage() },
                    )

                    SettingSwitchRow(
                        title = if (isEn) "Right-to-Left (RTL) Layout" else "واجهة عربية (RTL)",
                        subtitle = if (isEn) "Force right-to-left directional layout" else "توجيه جميع العناصر والقوائم من اليمين لليسار",
                        checked = settings.forceRtl,
                        onCheckedChange = onToggleForceRtl,
                    )
                }
            }

            // 3. Gameplay & Party Controls
            item(key = "gameplay_controls") {
                LiquidGlassCard(accentColor = NeonTeal) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = NeonTeal)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Gameplay Rules" else "تحكم قواعد اللعب", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    }
                    Spacer(Modifier.height(12.dp))

                    Text(if (isEn) "Discussion Timer (Classic)" else "مؤقت النقاش (النمط الكلاسيكي)", style = MaterialTheme.typography.titleMedium, color = SoftIce)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 120, 180, 240).forEach { sec ->
                            LiquidGlassChip(
                                text = if (isEn) "${sec / 60}m" else "${sec / 60} د",
                                icon = Icons.Rounded.Timer,
                                selected = settings.discussionSeconds == sec,
                                color = ElectricCyan,
                                onClick = { onSetDiscussionSeconds(sec) },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(if (isEn) "Drawing Turn Duration" else "مدة دور الرسم لكل لاعب", style = MaterialTheme.typography.titleMedium, color = SoftIce)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 15, 20, 30).forEach { sec ->
                            LiquidGlassChip(
                                text = if (isEn) "${sec}s" else "$sec ث",
                                selected = settings.drawingTurnSeconds == sec,
                                color = NeonTeal,
                                onClick = { onSetDrawingSeconds(sec) },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(if (isEn) "Number of Outsiders" else "عدد الأشخاص «برا السالفة»", style = MaterialTheme.typography.titleMedium, color = SoftIce)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to (if (isEn) "Auto" else "تلقائي"), 1 to "1", 2 to "2", 3 to "3").forEach { (cnt, label) ->
                            LiquidGlassChip(
                                text = label,
                                selected = settings.outsiderCount == cnt,
                                color = RoseImposter,
                                onClick = { onSetOutsiderCount(cnt) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    GlassDivider()
                    Spacer(Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = if (isEn) "Chaos Mode" else "وضع الفوضى (Chaos Mode)",
                        subtitle = if (isEn) "Surprise chance that every player is an outsider!" else "احتمال مفاجئ أن يكون جميع اللاعبين برا السالفة!",
                        checked = settings.chaosMode,
                        onCheckedChange = onToggleChaosMode,
                        icon = Icons.Rounded.AutoAwesome,
                    )
                    SettingSwitchRow(
                        title = if (isEn) "Haptic Feedback" else "الاهتزاز التفاعلي (Haptics)",
                        subtitle = if (isEn) "Subtle tap feedback when revealing cards & voting" else "نبضة خفيفة عند كشف الدور والتصويت",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                    )
                    SettingSwitchRow(
                        title = if (isEn) "Sound Effects" else "المؤثرات الصوتية",
                        subtitle = if (isEn) "Click/tap sounds, timer alerts, and audio feedback" else "أصوات النقر على الأزرار وتنبيهات الجولات",
                        checked = settings.soundEffects,
                        onCheckedChange = onToggleSoundEffects,
                        forceSoundOnEnable = true,
                    )
                }
            }

            // 4. Data & Reset Controls
            item(key = "data_controls") {
                LiquidGlassCard(accentColor = AmberGold) {
                    Text(if (isEn) "Data & Scores" else "إدارة البيانات والنقاط", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Reset Scores" else "تصفير النقاط",
                            icon = Icons.Rounded.Refresh,
                            tint = AmberGold,
                            onClick = onResetScores,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Clear Data" else "مسح البيانات",
                            icon = Icons.Rounded.DeleteForever,
                            tint = RoseImposter,
                            onClick = { showResetDialog = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 5. Contact Developer Card (At the VERY BOTTOM)
            item(key = "contact_developer_card") {
                ContactDeveloperCard()
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    forceSoundOnEnable: Boolean = false,
) {
    val uiSound = LocalUiSound.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = { next ->
                uiSound.play(UiSoundType.TOGGLE, force = forceSoundOnEnable && next)
                onCheckedChange(next)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepNavy,
                checkedTrackColor = ElectricCyan,
                uncheckedThumbColor = SoftIce,
                uncheckedTrackColor = PureWhite.copy(alpha = 0.14f),
            ),
        )
    }
}

@Composable
fun ContactDeveloperCard() {
    val context = LocalContext.current
    val uiSound = LocalUiSound.current
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF0C152B).copy(alpha = 0.9f),
                        Color(0xFF0A1B33).copy(alpha = 0.85f),
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        PureWhite.copy(alpha = 0.24f),
                        ElectricCyan.copy(alpha = 0.2f),
                        PureWhite.copy(alpha = 0.08f),
                    )
                ),
                shape = shape,
            )
            .padding(18.dp)
            .testTag("contact_developer_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Sky-blue RTL title near top-right
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "للتواصل مع المطور",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Force physical Left = WhatsApp, Right = Instagram
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Left Button: WhatsApp with green border/glow
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        WhatsAppGreen.copy(alpha = 0.24f),
                                        Color(0xFF0C1D24).copy(alpha = 0.8f),
                                    )
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                color = WhatsAppGreen.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(20.dp),
                            )
                            .clickable {
                                uiSound.play(UiSoundType.TAP)
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/9647746088000"))
                                    )
                                }
                            }
                            .testTag("developer_whatsapp_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        WhatsAppGlyph(modifier = Modifier.size(34.dp))
                    }

                    Spacer(Modifier.width(24.dp))

                    // Right Button: Instagram with pink/violet border/glow
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        InstagramPink.copy(alpha = 0.24f),
                                        VioletAura.copy(alpha = 0.16f),
                                        Color(0xFF15122B).copy(alpha = 0.8f),
                                    )
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                brush = Brush.linearGradient(listOf(InstagramPink, VioletAura)),
                                shape = RoundedCornerShape(20.dp),
                            )
                            .clickable {
                                uiSound.play(UiSoundType.TAP)
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/0nusn"))
                                    )
                                }
                            }
                            .testTag("developer_instagram_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        InstagramGlyph(modifier = Modifier.size(32.dp))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Instagram: @0nusn  •  WhatsApp: +9647746088000",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun WhatsAppGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = w * 0.42f
        val center = Offset(w * 0.5f, h * 0.48f)

        // Outer speech circle
        drawCircle(
            color = WhatsAppGreen,
            radius = radius,
            center = center,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round),
        )
        // Speech tail
        val tail = Path().apply {
            moveTo(w * 0.24f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.89f)
            lineTo(w * 0.36f, h * 0.82f)
        }
        drawPath(tail, color = WhatsAppGreen, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))

        // Inner phone handset arc
        val phone = Path().apply {
            moveTo(w * 0.36f, h * 0.34f)
            cubicTo(w * 0.33f, h * 0.50f, w * 0.48f, h * 0.65f, w * 0.64f, h * 0.60f)
        }
        drawPath(phone, color = PureWhite, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
    }
}

@Composable
private fun InstagramGlyph(modifier: Modifier = Modifier) {
    val brush = Brush.linearGradient(listOf(AmberGold, InstagramPink, VioletAura))
    Canvas(modifier = modifier) {
        val stroke = size.width * 0.09f
        val pad = stroke
        drawRoundRect(
            brush = brush,
            topLeft = Offset(pad, pad),
            size = Size(size.width - pad * 2, size.height - pad * 2),
            cornerRadius = CornerRadius(size.width * 0.26f, size.width * 0.26f),
            style = Stroke(width = stroke),
        )
        drawCircle(
            brush = brush,
            radius = size.width * 0.21f,
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = PureWhite,
            radius = size.width * 0.055f,
            center = Offset(size.width * 0.74f, size.height * 0.26f),
        )
    }
}
