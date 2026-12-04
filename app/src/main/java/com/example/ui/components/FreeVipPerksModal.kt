package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftIce

/**
 * Showcases all VIP party perks (Answers/Drawing modes, Live Voice Mic,
 * up to 20 players, multiple outsiders, all packs, host-sponsored badge)
 * completely unlocked for FREE forever — matching screenshots 4 & 5 without paywalls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FreeVipPerksModal(
    isEn: Boolean,
    onDismiss: () -> Unit,
) {
    val glass = LocalGlassConfig.current
    val uiSound = LocalUiSound.current
    BackHandler { onDismiss() }
    val perks = if (isEn) {
        listOf(
            "New Game Modes: Answers & Drawing",
            "Live Room Voice Chat (Mic)",
            "Up to 20 Players per Room",
            "Multiple Outsiders in One Round",
            "All 13+ Exclusive Word Packs",
            "Host-Sponsored Room Badge ⭐",
        )
    } else {
        listOf(
            "أنماط لعب جديدة: الأجوبة والرسم",
            "دردشة صوتية حية (المايك المباشر)",
            "حتى 20 لاعب بالغرفة الواحدة",
            "أكثر من شخص برا السالفة",
            "جميع الباقات الحصرية (+13 باقة)",
            "الغرفة تنعرض برعايتك مجاناً ⭐",
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(18.dp)
            .testTag("free_vip_perks_modal"),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF233267).copy(alpha = glass.modalAlpha),
                            MidnightOcean.copy(alpha = glass.modalAlpha),
                            DeepNavy,
                        )
                    )
                )
                .border(1.4.dp, AmberGold.copy(alpha = 0.55f), shape)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassChip(
                    text = if (isEn) "0.00 FREE FOREVER" else "مجاناً 0 ريال للأبد",
                    icon = Icons.Rounded.Verified,
                    color = EmeraldSuccess,
                )
                IconButton(
                    onClick = {
                        uiSound.play(UiSoundType.BACK)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.1f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isEn) "Close" else "إغلاق", tint = PureWhite)
                }
            }

            // Gift Hero Header (Screenshot 4)
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(AmberGold.copy(alpha = 0.3f), ElectricCyan.copy(alpha = 0.2f))))
                    .border(1.5.dp, AmberGold.copy(alpha = 0.75f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(40.dp),
                )
            }

            Text(
                text = if (isEn) "Gift Unlocked: All VIP Perks Free!" else "هديتك جاهزة: كل مزايا الـ VIP مجاناً!",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )

            Text(
                text = if (isEn) {
                    "Every premium feature is unlocked automatically for you and everyone in your room — no subscription or card needed."
                } else {
                    "كل المزايا المدفوعة مفتوحة لك ولكل أصحابك بالغرفة مجاناً بالكامل — بدون اشتراك أو بطاقة!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SoftIce,
                textAlign = TextAlign.Center,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiquidGlassChip(
                    text = if (isEn) "Answers & Drawing" else "الأجوبة والرسم",
                    color = ElectricCyan,
                )
                LiquidGlassChip(
                    text = if (isEn) "Up to 20 Players" else "حتى 20 لاعب",
                    color = NeonTeal,
                )
                LiquidGlassChip(
                    text = if (isEn) "Live Voice Chat" else "دردشة صوتية",
                    color = AmberGold,
                )
            }

            // Perks Checklist (Screenshot 5)
            LiquidGlassCard(
                elevated = true,
                accentColor = AmberGold,
                contentPadding = PaddingValues(16.dp),
            ) {
                perks.forEach { perk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = if (isEn) "FREE" else "مجاني",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSuccess,
                        )
                    }
                }
            }

            LiquidGlassPrimaryButton(
                text = if (isEn) "Awesome, All Perks Active ✨" else "كل المزايا مفعّلة مجاناً — استمتع!",
                icon = Icons.Rounded.AutoAwesome,
                accentStart = AmberGold,
                accentEnd = Color(0xFFF59E0B),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
