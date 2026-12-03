package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import com.example.model.CustomCategoryData
import com.example.model.SalfahCategory
import com.example.ui.theme.CatAnimals
import com.example.ui.theme.CatAnime
import com.example.ui.theme.CatFood
import com.example.ui.theme.CatFruits
import com.example.ui.theme.CatGamers
import com.example.ui.theme.CatKpop
import com.example.ui.theme.CatPlaces
import com.example.ui.theme.CatSeries
import com.example.ui.theme.CatSweets
import com.example.ui.theme.CatTech
import com.example.ui.theme.ElectricCyan

object SalfahCatalog {

    val builtInCategories: List<SalfahCategory> = listOf(
        SalfahCategory(
            id = "food",
            titleAr = "الأكل والمطاعم",
            descriptionAr = "أشهر الوجبات والمطاعم والأكلات العربية والعالمية",
            icon = Icons.Rounded.Restaurant,
            accentColor = CatFood,
            words = listOf(
                "شاورما", "كبسة", "برجر", "سوشي", "بيتزا", "مندي", "فلافل", "ملوخية",
                "باستا", "تاكو", "مشاوي", "مسخن", "برياني", "هريس", "مطبق", "معصوب",
                "منسف", "لازانيا", "كشري", "سمبوسة", "ستيك", "رامن"
            ),
            questionStarters = listOf(
                "لو طلبناها الحين، كم شخص بيوافق ياكلها؟",
                "هل تنوكل بالملعقة ولا باليد؟",
                "تناسب الفطور ولا الغداء ولا العشاء آخر الليل؟",
                "تحط معها شطة أو صوص معين؟",
                "هل ريحتها قوية لما تنطبخ؟",
                "تفضلها من مطعم ولا شغل بيت؟"
            ),
            insiderAnswerPrompt = "اكتب إضافتك المفضلة أو الصوص اللي ما تستغني عنه معها:",
            outsiderAnswerPrompt = "اكتب شيء تحب تاكله أو تشربه وقت الجوع بالليل:",
        ),
        SalfahCategory(
            id = "sweets",
            titleAr = "الحلويات والمشروبات",
            descriptionAr = "كنافة، دونات، قهوة، وعصيرات تفتح النفس",
            icon = Icons.Rounded.Cake,
            accentColor = CatSweets,
            words = listOf(
                "كنافة", "دونات", "كوكيز", "بقلاوة", "تشيز كيك", "تيراميسو", "ماتشا",
                "شاهي كرك", "آيس كريم", "وافل", "كريب", "قهوة تركية", "موهيتو",
                "سحلب", "أم علي", "بان كيك", "لقيمات", "ماكرون", "ميلك شيك", "سبانش لاتيه"
            ),
            questionStarters = listOf(
                "تتاكل أو تنشرب باردة ولا حارة؟",
                "هل سكرها خفيف ولا يرفع السكر من أول لقمة؟",
                "متى آخر مرة جربتها؟",
                "هل تليق مع القهوة العربية؟",
                "فيها شوكولاتة أو قشطة؟"
            ),
            insiderAnswerPrompt = "اكتب متى تحب تطلبها (صباح، بعد العشاء، في البرد...):",
            outsiderAnswerPrompt = "اكتب وصفاً سريعاً لطعم شيء تطلبه من الكافيه:",
        ),
        SalfahCategory(
            id = "anime",
            titleAr = "الأنمي والكرتون",
            descriptionAr = "أشهر أعمال الأنمي وأفلام ومسلسلات الكرتون",
            icon = Icons.Rounded.AutoAwesome,
            accentColor = CatAnime,
            words = listOf(
                "ناروتو", "ون بيس", "هجوم العمالقة", "قاتل الشياطين", "مذكرة الموت",
                "دراغون بول", "هنتر إكس هنتر", "جوجوتسو كايسن", "كابتن ماجد",
                "المحقق كونان", "سبونج بوب", "غامبول", "توم وجيري", "بليتش",
                "أبطال الديجيتال", "سولو ليفلينغ", "سبايدرمان", "سالي"
            ),
            questionStarters = listOf(
                "هل القصة فيها قتالات خارقة ولا غموض أو كوميديا؟",
                "كم حلقة تقريباً أو هل هو طويل جداً؟",
                "هل تابعته وأنت صغير ولا قريب؟",
                "هل البطل فيه ذكي ولا مندفع؟",
                "لو بتعطيه تقييم من ١٠، كم يستاهل؟"
            ),
            insiderAnswerPrompt = "اكتب صفة تميز البطل أو أكثر شيء علق ببالك فيه:",
            outsiderAnswerPrompt = "اكتب كلمة تصف عمل ترفيهي شفته وأعجبك:",
        ),
        SalfahCategory(
            id = "gamers",
            titleAr = "القيمرز والألعاب",
            descriptionAr = "ألعاب الفيديو التنافسية، التختيم، والجمعات",
            icon = Icons.Rounded.SportsEsports,
            accentColor = CatGamers,
            words = listOf(
                "ببجي", "فورتنايت", "ماين كرافت", "فيفا", "كول أوف ديوتي", "روبلوكس",
                "سوبر ماريو", "دارك سولز", "جي تي إيه", "أوفرواتش", "فالورانت",
                "إيلدن رينغ", "أمونغ أس", "روكيت ليغ", "تيكين", "ريزدنت إيفل", "أبيكس ليجندز"
            ),
            questionStarters = listOf(
                "تنلعب أونلاين مع أصحابك ولا تختيم لحالك؟",
                "هل ترفع الضغط وتعصبك ولا تروقك؟",
                "تلعبها على الجوال ولا البي سي ولا السوني؟",
                "فيها أسلحة وتصويب ولا بناء ومغامرات؟",
                "كم ساعة تقريباً قضيتها فيها؟"
            ),
            insiderAnswerPrompt = "اكتب كلمة واحدة تصف شعورك أثناء لعبها (حماس، قهر، ضحك...):",
            outsiderAnswerPrompt = "اكتب شعورك لما تجلس تلعب مع أخوياك:",
        ),
        SalfahCategory(
            id = "series",
            titleAr = "المسلسلات والأفلام",
            descriptionAr = "أضخم المسلسلات العالمية والأفلام الشهيرة",
            icon = Icons.Rounded.Movie,
            accentColor = CatSeries,
            words = listOf(
                "قيم أوف ثرونز", "بريزون بريك", "بريكنغ باد", "لا كاسا دي بابيل",
                "سترينجر ثينقز", "فريندز", "سوتس", "شيرلوك", "إنترستيلار",
                "أفاتار", "ذا لاست أوف أس", "هاوس", "فايكنغز", "طاش ما طاش",
                "الهيبة", "إنسبشن", "الجوكر", "باتمان"
            ),
            questionStarters = listOf(
                "هل تصنيفه أكشن، جريمة، خيال علمي، ولا كوميدي؟",
                "هل نهايته كانت مرضية برأيك؟",
                "تشوفه مع العائلة ولا لحالك؟",
                "هل في شخصية فيه الكل يحبها أو يكرهها؟",
                "كم موسم أو جزء له تقريباً؟"
            ),
            insiderAnswerPrompt = "اكتب المكان أو الجو العام اللي تدور فيه الأحداث:",
            outsiderAnswerPrompt = "اكتب أجواء نوع الأفلام أو المسلسلات اللي تحبها:",
        ),
        SalfahCategory(
            id = "kpop",
            titleAr = "الكيبوب والموسيقى",
            descriptionAr = "فرق الكيبوب العالمية وأشهر نجوم الغناء",
            icon = Icons.Rounded.MusicNote,
            accentColor = CatKpop,
            words = listOf(
                "BTS", "BLACKPINK", "EXO", "TWICE", "Stray Kids", "NewJeans",
                "SEVENTEEN", "NCT", "ITZY", "aespa", "فيروز", "أم كلثوم",
                "محمد عبده", "تايلور سويفت", "ذا ويكند", "إمينيم", "بيلي إيليش"
            ),
            questionStarters = listOf(
                "هل هو فنان منفرد ولا فرقة كاملة؟",
                "الأغاني بالعربي، الكوري، ولا الإنجليزي؟",
                "هل يشتهرون بالرقص الاستعراضي ولا الطرب الهادئ؟",
                "تسمع لهم في السيارة ولا في الجيم؟",
                "هل جمهورهم ضخم على السوشيال ميديا؟"
            ),
            insiderAnswerPrompt = "اكتب متى أو وين تفضل تسمع لهم:",
            outsiderAnswerPrompt = "اكتب كيف تختار أغانيك المفضلة بالعادة:",
        ),
        SalfahCategory(
            id = "fruits",
            titleAr = "الفواكه والخضار",
            descriptionAr = "خيارات منعشة ومضحكة لأسئلة التحجير السريعة",
            icon = Icons.Rounded.Eco,
            accentColor = CatFruits,
            words = listOf(
                "فراولة", "مانجو", "بطيخ", "أفوكادو", "رمان", "برتقال", "موز",
                "تفاح", "أناناس", "كيوي", "جزر", "طماطم", "باذنجان", "بطاطس",
                "خيار", "ليمون", "عنب", "كرز", "جوز هند", "تين"
            ),
            questionStarters = listOf(
                "ينأكل بقشره ولا لازم تقشره؟",
                "طعمه حلو، حامض، ولا ينطبخ مع الأكل؟",
                "وش لونه من برّا ومن جوّا؟",
                "يتسوى منه عصير مشهور؟",
                "حجمه كبير ولا صغير في اليد؟"
            ),
            insiderAnswerPrompt = "اكتب لونه من الداخل أو طريقة أكله المفضلة عندك:",
            outsiderAnswerPrompt = "اكتب صفة مفضلة عندك في الفواكه أو الخضار:",
        ),
        SalfahCategory(
            id = "places",
            titleAr = "الأماكن والمهن",
            descriptionAr = "أماكن لعبة الجاسوس الكلاسيكية وأشهر المهن",
            icon = Icons.Rounded.LocationOn,
            accentColor = CatPlaces,
            words = listOf(
                "مستشفى", "مدرسة", "مطار", "ملعب كرة قدم", "مركبة فضائية", "غواصة",
                "متحف", "محكمة", "سيرك", "مكتبة", "فندق خمس نجوم", "محطة قطار",
                "طبيب جراح", "طيار", "رائد فضاء", "مبرمج", "شيف", "محقق جنائي"
            ),
            questionStarters = listOf(
                "هل تزوره يومياً ولا في مناسبات معينة؟",
                "هل يحتاج لبس رسمي أو زي خاص؟",
                "هل يكون فيه زحمة ناس ولا هدوء؟",
                "تروحه بالصيف ولا بأي وقت بالسنة؟",
                "كم تقضي فيه من الوقت عادةً؟"
            ),
            insiderAnswerPrompt = "اكتب أداة أو شيء واحد تلاقيه هناك دائماً:",
            outsiderAnswerPrompt = "اكتب شيء تحب تاخذه معك لما تطلع من البيت:",
        ),
        SalfahCategory(
            id = "animals",
            titleAr = "الحيوانات والطبيعة",
            descriptionAr = "كائنات حية وظواهر طبيعية مثيرة للنقاش",
            icon = Icons.Rounded.Pets,
            accentColor = CatAnimals,
            words = listOf(
                "أسد", "باندا", "بطريق", "دولفين", "صقر", "جمل", "أخطبوط",
                "كنغر", "ثعلب", "نسر", "سلحفاة", "فراشة", "ذئب", "زرافة",
                "بركان", "شلال", "صحراء", "قمر", "شفق قطبي"
            ),
            questionStarters = listOf(
                "تقدر تربيه في البيت ولا مستحيل؟",
                "هل يعيش في البر، البحر، ولا يطير؟",
                "هل هو سريع ولا بطيء؟",
                "قد شفته على الطبيعة ولا بس بالتلفزيون؟",
                "هل يخوّف ولا لطيف؟"
            ),
            insiderAnswerPrompt = "اكتب بيئته الطبيعية أو أبرز صفة شكلية فيه:",
            outsiderAnswerPrompt = "اكتب مكان طبيعي تتمنى تزوره في إجازتك:",
        ),
        SalfahCategory(
            id = "tech",
            titleAr = "تقنية وتطبيقات",
            descriptionAr = "تطبيقات التواصل، الأجهزة الذكية، والذكاء الاصطناعي",
            icon = Icons.Rounded.Devices,
            accentColor = CatTech,
            words = listOf(
                "تيك توك", "إنستغرام", "واتساب", "يوتيوب", "شات جي بي تي", "آيفون",
                "بلايستيشن", "واي فاي", "بلوتوث", "طائرة درون", "نظارة واقع افتراضي",
                "سناب شات", "ديسكورد", "تليغرام", "باور بانك", "ساعة ذكية"
            ),
            questionStarters = listOf(
                "هل تستخدمه كل يوم ولا بس وقت الحاجة؟",
                "هل يشتغل بدون إنترنت؟",
                "هل يضيع وقتك كثير ولا ينجز لك شغلك؟",
                "تقدر تعيش أسبوع كامل بدونه؟",
                "يميل للشباب أكثر ولا يستخدمه الكل؟"
            ),
            insiderAnswerPrompt = "اكتب كم ساعة باليوم تقريباً تقضيها عليه أو تستخدمه:",
            outsiderAnswerPrompt = "اكتب كم ساعة تستخدم جوالك باليوم تقريباً:",
        ),
    )

    fun toCategory(custom: CustomCategoryData): SalfahCategory = SalfahCategory(
        id = custom.id,
        titleAr = custom.title,
        descriptionAr = "حزمة مخصصة من إبداعك (${custom.words.size} سالفة)",
        icon = Icons.Rounded.Star,
        accentColor = ElectricCyan,
        words = custom.words,
        questionStarters = listOf(
            "كم مرة تقابله أو تسمع عنه في حياتك؟",
            "هل يناسب جمعة الأصحاب ولا العائلة؟",
            "لو وصفته بكلمة وحدة إيش بتكون؟",
            "هل تحبه ولا مالك فيه؟",
        ),
        insiderAnswerPrompt = "اكتب كلمة تلمّح للسالفة بدون ما تحرقها:",
        outsiderAnswerPrompt = "اكتب كلمة عامة تناسب موضوع الجلسة:",
        isCustom = true,
    )
}
