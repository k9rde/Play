package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura

@Composable
fun RulesScreen(isEn: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionHeader(
                    title = if (isEn) "Game Rules & How to Win" else "قوانين اللعبة وطريقة الفوز",
                    subtitle = if (isEn) {
                        "Everything you need to master bluffing and spot the outsider"
                    } else {
                        "كل ما تحتاجه لتكون محترفاً في التمويه وكشف الكذابين"
                    },
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "1. Classic Mode (Questions & Bluffing)" else "1. النمط الكلاسيكي (الأسئلة والتحجير)",
                    body = if (isEn) {
                        "All players know the secret word except one (or more) outsider. Ask clever indirect questions to prove you know it without exposing it, then vote for the suspect!"
                    } else {
                        "كل اللاعبين يعرفون الكلمة السرية إلا شخصاً واحداً (أو أكثر) يكون «برا السالفة». اسألوا بعض أسئلة غير مباشرة بحيث تثبتون أنكم فاهمين بدون ما تفضحون الكلمة، ثم صوّتوا على المشتبه به!"
                    },
                    icon = Icons.Rounded.Forum,
                    color = ElectricCyan,
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "2. Secret Answers Mode" else "2. نمط الأجوبة السرية",
                    body = if (isEn) {
                        "Each player secretly answers a question about the word, while the outsider receives a tricky decoy question! Everyone's answers reveal together to trigger hilarious debates."
                    } else {
                        "يمرر الجوال ويجاوب كل لاعب سراً على سؤال يخص السالفة، بينما يحصل اللي برا السالفة على سؤال تمويهي عام! بعدها تنعرض كل الإجابات أمام الجميع لتبدأ الشكوك والضحك."
                    },
                    icon = Icons.Rounded.QuestionAnswer,
                    color = VioletAura,
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "3. Group Drawing Mode" else "3. نمط الرسم الجماعي",
                    body = if (isEn) {
                        "Players take turns drawing part of the word on one shared canvas. The outsider draws blindly trying not to ruin the sketch or get caught!"
                    } else {
                        "يرسم كل لاعب بدوره جزءاً صغيراً من السالفة على نفس اللوحة خلال ثوانٍ معدودة. اللي برا السالفة مضطر يرسم على عماها ويحاول يكمل الرسمة بدون ما يخربها أو ينكشف!"
                    },
                    icon = Icons.Rounded.Brush,
                    color = NeonTeal,
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "4. Scoring System" else "4. حساب النقاط",
                    body = if (isEn) {
                        "• Insiders: +100 pts when voting for the true outsider.\n• Outsider: +100 pts if you escape top votes, plus +100 bonus pts if you guess the secret word at the end!"
                    } else {
                        "• داخل السالفة: +100 نقطة إذا صوّت للمخادع الصحيح.\n• برا السالفة: +100 نقطة إذا نجحت بالتمويه ولم تحصل على أعلى أصوات، و+100 نقطة إضافية إذا خمّنت الكلمة السرية في النهاية!"
                    },
                    icon = Icons.Rounded.EmojiEvents,
                    color = AmberGold,
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "5. Chaos Mode" else "5. وضع الفوضى (Chaos Mode)",
                    body = if (isEn) {
                        "Enable it in Settings! Gives a surprise chance that EVERY player in the round is outside the secret word for maximum paranoia."
                    } else {
                        "يمكنك تفعيله من الإعدادات! يضيف احتمالية مفاجئة أن يكون كل اللاعبين «برا السالفة» في نفس الجولة لتشتعل الجلسة بالشكوك والضحك."
                    },
                    icon = Icons.Rounded.AutoAwesome,
                    color = RoseImposter,
                )
            }

            item {
                RuleCard(
                    title = if (isEn) "Pro Bluffing Tip" else "نصيحة للمحترفين",
                    body = if (isEn) {
                        "If you're the outsider, avoid overly vague questions and instead build naturally on what previous players said!"
                    } else {
                        "إذا كنت برا السالفة: لا تسأل أسئلة عامة جداً مثل «هل هو حلو؟» بل استغل إجابات اللي قبلك وابنِ عليها إجابتك بثقة!"
                    },
                    icon = Icons.Rounded.Lightbulb,
                    color = EmeraldSuccess,
                )
            }
        }
    }
}

@Composable
private fun RuleCard(
    title: String,
    body: String,
    icon: ImageVector,
    color: Color,
) {
    LiquidGlassCard(accentColor = color, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }
        Spacer(Modifier.height(8.dp))
        Text(text = body, style = MaterialTheme.typography.bodyLarge, color = SoftIce)
    }
}
