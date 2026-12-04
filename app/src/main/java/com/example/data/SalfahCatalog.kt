package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import com.example.model.CustomCategoryData
import com.example.model.SalfahCategory
import com.example.ui.theme.AmberGold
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
import com.example.ui.theme.NeonTeal

object SalfahCatalog {

    val builtInCategories: List<SalfahCategory> = listOf(
        SalfahCategory(
            id = "objects",
            titleAr = "أشياء حولنا",
            titleEn = "Objects Around Us",
            descriptionAr = "أغراض يومية تشوفها في البيت والطلعة والسيارة",
            descriptionEn = "Everyday items you see at home, outdoors, or in the car",
            icon = Icons.Rounded.Inventory2,
            accentColor = AmberGold,
            words = listOf(
                "مفتاح", "شاحن", "نظارة شمسية", "ساعة يد", "سماعة", "مرآة", "مظلة",
                "محفظة", "حقيبة ظهر", "وسادة", "منشفة", "مقص", "شمعة", "كوب قهوة",
                "ريموت تلفزيون", "قلم حبر", "مروحة", "دفاية", "مكنسة", "بطانية"
            ),
            questionStarters = listOf(
                "تقدر تحطه في جيبك بسهولة؟",
                "تستخدمه كل يوم أول ما تصحى؟",
                "موجود غالباً في غرفة النوم ولا الصالة؟",
                "يحتاج كهرباء أو بطارية عشان يشتغل؟",
                "سعره غالي ولا رخيص ومتوفر بكل بيت؟"
            ),
            insiderAnswerPrompt = "اكتب مكان دايم تلاقي هالشيء فيه:",
            outsiderAnswerPrompt = "اكتب غرض شخصي ما تطلع من البيت بدونه:",
        ),
        SalfahCategory(
            id = "food",
            titleAr = "أكل ومشروبات",
            titleEn = "Food & Drinks",
            descriptionAr = "أشهر الوجبات والمطاعم والمشروبات العربية والعالمية",
            descriptionEn = "Popular dishes, restaurants, and drinks",
            icon = Icons.Rounded.Restaurant,
            accentColor = CatFood,
            words = listOf(
                "شاورما", "كبسة", "برجر", "سوشي", "بيتزا", "مندي", "فلافل", "ملوخية",
                "باستا", "تاكو", "مشاوي", "مسخن", "برياني", "هريس", "مطبق", "معصوب",
                "منسف", "لازانيا", "كشري", "سمبوسة", "ستيك", "رامن", "موهيتو", "قهوة عربية"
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
            id = "animals",
            titleAr = "حيوانات",
            titleEn = "Animals",
            descriptionAr = "كائنات حية وظواهر طبيعية مثيرة للنقاش",
            descriptionEn = "Wild, marine, and domestic creatures",
            icon = Icons.Rounded.Pets,
            accentColor = CatAnimals,
            words = listOf(
                "أسد", "باندا", "بطريق", "دولفين", "صقر", "جمل", "أخطبوط",
                "كنغر", "ثعلب", "نسر", "سلحفاة", "فراشة", "ذئب", "زرافة",
                "فيل", "نمر", "غزال", "قطة", "تمساح", "ببغاء"
            ),
            questionStarters = listOf(
                "تقدر تربيه في البيت ولا مستحيل؟",
                "هل يعيش في البر، البحر، ولا يطير؟",
                "هل هو سريع ولا بطيء؟",
                "قد شفته على الطبيعة ولا بس بالتلفزيون؟",
                "هل يخوّف ولا لطيف؟"
            ),
            insiderAnswerPrompt = "اكتب بيئته الطبيعية أو أبرز صفة شكلية فيه:",
            outsiderAnswerPrompt = "اكتب صفة حيوان يعجبك شكله أو سرعته:",
        ),
        SalfahCategory(
            id = "adventure",
            titleAr = "وقت المغامرة",
            titleEn = "Adventure Time",
            descriptionAr = "شخصيات ومغامرات الكرتون والأبطال الخارقين",
            descriptionEn = "Cartoon heroes, adventures, and iconic characters",
            icon = Icons.Rounded.Explore,
            accentColor = NeonTeal,
            words = listOf(
                "فين", "جيك الكلب", "أميرة العلكة", "مارسلين", "بي مو", "ملك الجليد",
                "سبايدرمان", "باتمان", "أيرون مان", "سونيك", "سوبر ماريو", "غامبول",
                "داروين", "سبونج بوب", "بسيط", "بن تن", "لوفي", "غوكو"
            ),
            questionStarters = listOf(
                "هل عنده قوة خارقة ولا يعتمد على الذكاء والأدوات؟",
                "لونه المميز يلفت النظر من بعيد؟",
                "عنده صديق مقرب دايم يمشي معه؟",
                "شخصيته مضحكة ولا جادة طول الوقت؟",
                "كم مرة شفت حلقة أو فيلم له؟"
            ),
            insiderAnswerPrompt = "اكتب لونه أو أشهر سلاح أو حركة يتميز فيها:",
            outsiderAnswerPrompt = "اكتب صفة تحبها في أي بطل مغامرات:",
        ),
        SalfahCategory(
            id = "countries",
            titleAr = "دول",
            titleEn = "Countries",
            descriptionAr = "دول عربية وعالمية ومعالم سياحية مشهورة",
            descriptionEn = "Arab and world destinations and landmarks",
            icon = Icons.Rounded.Public,
            accentColor = ElectricCyan,
            words = listOf(
                "السعودية", "العراق", "مصر", "الإمارات", "الكويت", "قطر", "الأردن",
                "المغرب", "تركيا", "اليابان", "فرنسا", "إيطاليا", "إسبانيا", "سويسرا",
                "بريطانيا", "أمريكا", "كوريا الجنوبية", "البرازيل", "تايلاند", "ألمانيا"
            ),
            questionStarters = listOf(
                "سفرها يحتاج فيزا طويلة ولا قريبة منا؟",
                "جوها بارد بالشتاء ولا حار أغلب السنة؟",
                "مشهورة بأكل معين الكل يحبه؟",
                "يتكلمون عربي فيها ولا لغة ثانية؟",
                "تتمنى تسافر لها الشهر الجاي؟"
            ),
            insiderAnswerPrompt = "اكتب معلم سياحي أو أكلة تشتهر فيها هالدولة:",
            outsiderAnswerPrompt = "اكتب شيء دايم تسويه لما تسافر أي مكان:",
        ),
        SalfahCategory(
            id = "sweets",
            titleAr = "الحلويات والمشروبات",
            titleEn = "Sweets & Cafes",
            descriptionAr = "كنافة، دونات، قهوة، وعصيرات تفتح النفس",
            descriptionEn = "Desserts, pastries, specialty coffee, and cold drinks",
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
            titleEn = "Anime & Cartoons",
            descriptionAr = "أشهر أعمال الأنمي وأفلام ومسلسلات الكرتون",
            descriptionEn = "Famous anime series and animated classics",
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
            titleEn = "Video Games",
            descriptionAr = "ألعاب الفيديو التنافسية، التختيم، والجمعات",
            descriptionEn = "Competitive multiplayer, story, and party games",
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
            titleEn = "Movies & Series",
            descriptionAr = "أضخم المسلسلات العالمية والأفلام الشهيرة",
            descriptionEn = "Blockbuster films and hit television shows",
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
            titleEn = "K-Pop & Music",
            descriptionAr = "فرق الكيبوب العالمية وأشهر نجوم الغناء",
            descriptionEn = "Global K-Pop groups and iconic music artists",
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
            titleEn = "Fruits & Veggies",
            descriptionAr = "خيارات منعشة ومضحكة لأسئلة التحجير السريعة",
            descriptionEn = "Fresh picks for quick, hilarious bluffing rounds",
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
            titleEn = "Places & Jobs",
            descriptionAr = "أماكن لعبة الجاسوس الكلاسيكية وأشهر المهن",
            descriptionEn = "Classic spy locations and famous professions",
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
            id = "tech",
            titleAr = "تقنية وتطبيقات",
            titleEn = "Tech & Apps",
            descriptionAr = "تطبيقات التواصل، الأجهزة الذكية، والذكاء الاصطناعي",
            descriptionEn = "Social apps, smart gadgets, and AI tools",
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
        titleEn = custom.title,
        descriptionAr = "حزمة مخصصة من إبداعك (${custom.words.size} سالفة)",
        descriptionEn = "Custom pack created by you (${custom.words.size} words)",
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

fun SalfahCategory.localizedTitle(isEn: Boolean): String = if (isEn) titleEn else titleAr
fun SalfahCategory.localizedDescription(isEn: Boolean): String = if (isEn) descriptionEn else descriptionAr
