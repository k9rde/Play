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
fun RulesScreen() {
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
                    title = "قوانين اللعبة وطريقة الفوز",
                    subtitle = "كل ما تحتاجه لتكون محترفاً في التمويه وكشف الكذابين",
                )
            }

            item {
                RuleCard(
                    title = "1. النمط الكلاسيكي (الأسئلة والتحجير)",
                    body = "كل اللاعبين يعرفون الكلمة السرية إلا شخصاً واحداً (أو أكثر) يكون «برا السالفة». اسألوا بعض أسئلة غير مباشرة بحيث تثبتون أنكم فاهمين بدون ما تفضحون الكلمة، ثم صوّتوا على المشتبه به!",
                    icon = Icons.Rounded.Forum,
                    color = ElectricCyan,
                )
            }

            item {
                RuleCard(
                    title = "2. نمط الأجوبة السرية",
                    body = "يمرر الجوال ويجاوب كل لاعب سراً على سؤال يخص السالفة، بينما يحصل اللي برا السالفة على سؤال تمويهي عام! بعدها تنعرض كل الإجابات أمام الجميع لتبدأ الشكوك والضحك.",
                    icon = Icons.Rounded.QuestionAnswer,
                    color = VioletAura,
                )
            }

            item {
                RuleCard(
                    title = "3. نمط الرسم الجماعي",
                    body = "يرسم كل لاعب بدوره جزءاً صغيراً من السالفة على نفس اللوحة خلال ثوانٍ معدودة. اللي برا السالفة مضطر يرسم على عماها ويحاول يكمل الرسمة بدون ما يخربها أو ينكشف!",
                    icon = Icons.Rounded.Brush,
                    color = NeonTeal,
                )
            }

            item {
                RuleCard(
                    title = "4. حساب النقاط",
                    body = "• داخل السالفة: +100 نقطة إذا صوّت للمخادع الصحيح.\n• برا السالفة: +100 نقطة إذا نجحت بالتمويه ولم تحصل على أعلى أصوات، و+100 نقطة إضافية إذا خمّنت الكلمة السرية في النهاية!",
                    icon = Icons.Rounded.EmojiEvents,
                    color = AmberGold,
                )
            }

            item {
                RuleCard(
                    title = "5. وضع الفوضى (Chaos Mode)",
                    body = "يمكنك تفعيله من الإعدادات! يضيف احتمالية مفاجئة أن يكون كل اللاعبين «برا السالفة» في نفس الجولة لتشتعل الجلسة بالشكوك والضحك.",
                    icon = Icons.Rounded.AutoAwesome,
                    color = RoseImposter,
                )
            }

            item {
                RuleCard(
                    title = "نصيحة للمحترفين",
                    body = "إذا كنت برا السالفة: لا تسأل أسئلة عامة جداً مثل «هل هو حلو؟» بل استغل إجابات اللي قبلك وابنِ عليها إجابتك بثقة!",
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
