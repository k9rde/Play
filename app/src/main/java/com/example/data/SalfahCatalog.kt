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
            wordsEn = listOf(
                "Key", "Charger", "Sunglasses", "Wristwatch", "Headphones", "Mirror", "Umbrella",
                "Wallet", "Backpack", "Pillow", "Towel", "Scissors", "Candle", "Coffee Mug",
                "TV Remote", "Ink Pen", "Fan", "Heater", "Broom", "Blanket"
            ),
            questionStarters = listOf(
                "تقدر تحطه في جيبك بسهولة؟",
                "تستخدمه كل يوم أول ما تصحى؟",
                "موجود غالباً في غرفة النوم ولا الصالة؟",
                "يحتاج كهرباء أو بطارية عشان يشتغل؟",
                "سعره غالي ولا رخيص ومتوفر بكل بيت؟"
            ),
            questionStartersEn = listOf(
                "Can it easily fit inside your pocket?",
                "Do you use it every morning right after waking up?",
                "Is it usually found in the bedroom or living room?",
                "Does it need electricity or a battery to work?",
                "Is it expensive or an affordable everyday item?"
            ),
            insiderAnswerPrompt = "اكتب مكان دايم تلاقي هالشيء فيه:",
            insiderAnswerPromptEn = "Write a place where you usually find this item:",
            outsiderAnswerPrompt = "اكتب غرض شخصي ما تطلع من البيت بدونه:",
            outsiderAnswerPromptEn = "Write a personal item you rarely leave home without:",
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
            wordsEn = listOf(
                "Shawarma", "Kabsa", "Burger", "Sushi", "Pizza", "Mandi", "Falafel", "Molokhia",
                "Pasta", "Tacos", "BBQ Grill", "Musakhan", "Biryani", "Harees", "Mutabbaq", "Masoub",
                "Mansaf", "Lasagna", "Koshari", "Samosa", "Steak", "Ramen", "Mojito", "Arabic Coffee"
            ),
            questionStarters = listOf(
                "لو طلبناها الحين، كم شخص بيوافق ياكلها؟",
                "هل تنوكل بالملعقة ولا باليد؟",
                "تناسب الفطور ولا الغداء ولا العشاء آخر الليل؟",
                "تحط معها شطة أو صوص معين؟",
                "هل ريحتها قوية لما تنطبخ؟",
                "تفضلها من مطعم ولا شغل بيت؟"
            ),
            questionStartersEn = listOf(
                "If we ordered it right now, how many here would agree to eat it?",
                "Do you eat it with a spoon/fork or with your hands?",
                "Is it best for breakfast, lunch, or late-night cravings?",
                "Do you add hot sauce or a special dip with it?",
                "Does it have a strong aroma when cooked?",
                "Do you prefer it from a restaurant or homemade?"
            ),
            insiderAnswerPrompt = "اكتب إضافتك المفضلة أو الصوص اللي ما تستغني عنه معها:",
            insiderAnswerPromptEn = "Write your favorite topping, side, or sauce with it:",
            outsiderAnswerPrompt = "اكتب شيء تحب تاكله أو تشربه وقت الجوع بالليل:",
            outsiderAnswerPromptEn = "Write something you love to eat or drink when hungry late at night:",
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
            wordsEn = listOf(
                "Lion", "Panda", "Penguin", "Dolphin", "Falcon", "Camel", "Octopus",
                "Kangaroo", "Fox", "Eagle", "Turtle", "Butterfly", "Wolf", "Giraffe",
                "Elephant", "Tiger", "Gazelle", "Cat", "Crocodile", "Parrot"
            ),
            questionStarters = listOf(
                "تقدر تربيه في البيت ولا مستحيل؟",
                "هل يعيش في البر، البحر، ولا يطير؟",
                "هل هو سريع ولا بطيء؟",
                "قد شفته على الطبيعة ولا بس بالتلفزيون؟",
                "هل يخوّف ولا لطيف؟"
            ),
            questionStartersEn = listOf(
                "Could you keep it as a pet at home or no way?",
                "Does it live on land, in water, or fly?",
                "Is it fast or slow?",
                "Have you ever seen one in real life?",
                "Is it scary or cute?"
            ),
            insiderAnswerPrompt = "اكتب بيئته الطبيعية أو أبرز صفة شكلية فيه:",
            insiderAnswerPromptEn = "Write its natural habitat or most recognizable trait:",
            outsiderAnswerPrompt = "اكتب صفة حيوان يعجبك شكله أو سرعته:",
            outsiderAnswerPromptEn = "Write a trait of an animal whose look or speed you admire:",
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
            wordsEn = listOf(
                "Finn", "Jake the Dog", "Princess Bubblegum", "Marceline", "BMO", "Ice King",
                "Spider-Man", "Batman", "Iron Man", "Sonic", "Super Mario", "Gumball",
                "Darwin", "SpongeBob", "Patrick Star", "Ben 10", "Luffy", "Goku"
            ),
            questionStarters = listOf(
                "هل عنده قوة خارقة ولا يعتمد على الذكاء والأدوات؟",
                "لونه المميز يلفت النظر من بعيد؟",
                "عنده صديق مقرب دايم يمشي معه؟",
                "شخصيته مضحكة ولا جادة طول الوقت؟",
                "كم مرة شفت حلقة أو فيلم له؟"
            ),
            questionStartersEn = listOf(
                "Do they have superpowers or rely on gadgets and smarts?",
                "Is their signature color easy to spot?",
                "Do they always travel with a close sidekick?",
                "Are they funny or serious most of the time?",
                "How many times have you watched their show or movie?"
            ),
            insiderAnswerPrompt = "اكتب لونه أو أشهر سلاح أو حركة يتميز فيها:",
            insiderAnswerPromptEn = "Write their signature color, gadget, or famous move:",
            outsiderAnswerPrompt = "اكتب صفة تحبها في أي بطل مغامرات:",
            outsiderAnswerPromptEn = "Write a trait you love in any adventure hero:",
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
            wordsEn = listOf(
                "Saudi Arabia", "Iraq", "Egypt", "UAE", "Kuwait", "Qatar", "Jordan",
                "Morocco", "Turkey", "Japan", "France", "Italy", "Spain", "Switzerland",
                "UK", "USA", "South Korea", "Brazil", "Thailand", "Germany"
            ),
            questionStarters = listOf(
                "سفرها يحتاج فيزا طويلة ولا قريبة منا؟",
                "جوها بارد بالشتاء ولا حار أغلب السنة؟",
                "مشهورة بأكل معين الكل يحبه؟",
                "يتكلمون عربي فيها ولا لغة ثانية؟",
                "تتمنى تسافر لها الشهر الجاي؟"
            ),
            questionStartersEn = listOf(
                "Does traveling there take a long flight or is it nearby?",
                "Is the weather cold in winter or warm most of the year?",
                "Is it famous for a dish everyone loves?",
                "What language do people speak there?",
                "Would you want to visit it next month?"
            ),
            insiderAnswerPrompt = "اكتب معلم سياحي أو أكلة تشتهر فيها هالدولة:",
            insiderAnswerPromptEn = "Write a famous landmark or dish from this country:",
            outsiderAnswerPrompt = "اكتب شيء دايم تسويه لما تسافر أي مكان:",
            outsiderAnswerPromptEn = "Write something you always do when visiting a new place:",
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
            wordsEn = listOf(
                "Kunafa", "Donut", "Cookies", "Baklava", "Cheesecake", "Tiramisu", "Matcha",
                "Karak Tea", "Ice Cream", "Waffle", "Crepe", "Turkish Coffee", "Mojito",
                "Sahlab", "Om Ali", "Pancake", "Luqaimat", "Macaron", "Milkshake", "Spanish Latte"
            ),
            questionStarters = listOf(
                "تتاكل أو تنشرب باردة ولا حارة؟",
                "هل سكرها خفيف ولا يرفع السكر من أول لقمة؟",
                "متى آخر مرة جربتها؟",
                "هل تليق مع القهوة العربية؟",
                "فيها شوكولاتة أو قشطة؟"
            ),
            questionStartersEn = listOf(
                "Is it served hot or ice cold?",
                "Is it lightly sweet or super sugary?",
                "When was the last time you had it?",
                "Does it pair well with coffee?",
                "Does it have chocolate or cream?"
            ),
            insiderAnswerPrompt = "اكتب متى تحب تطلبها (صباح، بعد العشاء، في البرد...):",
            insiderAnswerPromptEn = "Write when you love ordering it (morning, after dinner, cold weather...):",
            outsiderAnswerPrompt = "اكتب وصفاً سريعاً لطعم شيء تطلبه من الكافيه:",
            outsiderAnswerPromptEn = "Write a quick flavor note of something you order at a cafe:",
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
            wordsEn = listOf(
                "Naruto", "One Piece", "Attack on Titan", "Demon Slayer", "Death Note",
                "Dragon Ball", "Hunter x Hunter", "Jujutsu Kaisen", "Captain Tsubasa",
                "Detective Conan", "SpongeBob", "Gumball", "Tom & Jerry", "Bleach",
                "Digimon", "Solo Leveling", "Spider-Man", "Princess Sara"
            ),
            questionStarters = listOf(
                "هل القصة فيها قتالات خارقة ولا غموض أو كوميديا؟",
                "كم حلقة تقريباً أو هل هو طويل جداً؟",
                "هل تابعته وأنت صغير ولا قريب؟",
                "هل البطل فيه ذكي ولا مندفع؟",
                "لو بتعطيه تقييم من ١٠، كم يستاهل؟"
            ),
            questionStartersEn = listOf(
                "Is it mainly action battles, mystery, or comedy?",
                "Is it super long or a short series?",
                "Did you watch it as a kid or recently?",
                "Is the main hero a strategic genius or reckless?",
                "Out of 10, what score would you give it?"
            ),
            insiderAnswerPrompt = "اكتب صفة تميز البطل أو أكثر شيء علق ببالك فيه:",
            insiderAnswerPromptEn = "Write a trait of the hero or the most memorable detail:",
            outsiderAnswerPrompt = "اكتب كلمة تصف عمل ترفيهي شفته وأعجبك:",
            outsiderAnswerPromptEn = "Write a word describing a great show you enjoyed:",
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
            wordsEn = listOf(
                "PUBG", "Fortnite", "Minecraft", "EA FC / FIFA", "Call of Duty", "Roblox",
                "Super Mario", "Dark Souls", "GTA", "Overwatch", "Valorant",
                "Elden Ring", "Among Us", "Rocket League", "Tekken", "Resident Evil", "Apex Legends"
            ),
            questionStarters = listOf(
                "تنلعب أونلاين مع أصحابك ولا تختيم لحالك؟",
                "هل ترفع الضغط وتعصبك ولا تروقك؟",
                "تلعبها على الجوال ولا البي سي ولا السوني؟",
                "فيها أسلحة وتصويب ولا بناء ومغامرات؟",
                "كم ساعة تقريباً قضيتها فيها؟"
            ),
            questionStartersEn = listOf(
                "Do you play it online with friends or solo story mode?",
                "Does it tilt you or help you relax?",
                "Do you play it on mobile, PC, or console?",
                "Does it involve shooting, sports, or building?",
                "Roughly how many hours have you sunk into it?"
            ),
            insiderAnswerPrompt = "اكتب كلمة واحدة تصف شعورك أثناء لعبها (حماس، قهر، ضحك...):",
            insiderAnswerPromptEn = "Write one word for how it feels playing it (hype, rage, chill...):",
            outsiderAnswerPrompt = "اكتب شعورك لما تجلس تلعب مع أخوياك:",
            outsiderAnswerPromptEn = "Write how you feel gaming with your squad:",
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
            wordsEn = listOf(
                "Game of Thrones", "Prison Break", "Breaking Bad", "Money Heist",
                "Stranger Things", "Friends", "Suits", "Sherlock", "Interstellar",
                "Avatar", "The Last of Us", "House MD", "Vikings", "Tash Ma Tash",
                "Al Hayba", "Inception", "Joker", "The Batman"
            ),
            questionStarters = listOf(
                "هل تصنيفه أكشن، جريمة، خيال علمي، ولا كوميدي؟",
                "هل نهايته كانت مرضية برأيك؟",
                "تشوفه مع العائلة ولا لحالك؟",
                "هل في شخصية فيه الكل يحبها أو يكرهها؟",
                "كم موسم أو جزء له تقريباً؟"
            ),
            questionStartersEn = listOf(
                "Is it action, crime, sci-fi, or comedy?",
                "Was the ending satisfying in your opinion?",
                "Would you watch it with family or solo?",
                "Does it have a character everyone loves or hates?",
                "Roughly how many seasons or parts does it have?"
            ),
            insiderAnswerPrompt = "اكتب المكان أو الجو العام اللي تدور فيه الأحداث:",
            insiderAnswerPromptEn = "Write the setting or overall vibe of the story:",
            outsiderAnswerPrompt = "اكتب أجواء نوع الأفلام أو المسلسلات اللي تحبها:",
            outsiderAnswerPromptEn = "Write the vibe of movies or shows you usually enjoy:",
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
            wordsEn = listOf(
                "BTS", "BLACKPINK", "EXO", "TWICE", "Stray Kids", "NewJeans",
                "SEVENTEEN", "NCT", "ITZY", "aespa", "Fairuz", "Umm Kulthum",
                "Mohammed Abdu", "Taylor Swift", "The Weeknd", "Eminem", "Billie Eilish"
            ),
            questionStarters = listOf(
                "هل هو فنان منفرد ولا فرقة كاملة؟",
                "الأغاني بالعربي، الكوري، ولا الإنجليزي؟",
                "هل يشتهرون بالرقص الاستعراضي ولا الطرب الهادئ؟",
                "تسمع لهم في السيارة ولا في الجيم؟",
                "هل جمهورهم ضخم على السوشيال ميديا؟"
            ),
            questionStartersEn = listOf(
                "Is it a solo artist or a full group?",
                "Are their songs in Arabic, Korean, or English?",
                "Are they known for intense choreography or chill vocals?",
                "Do you listen to them in the car or at the gym?",
                "Do they have a massive fanbase online?"
            ),
            insiderAnswerPrompt = "اكتب متى أو وين تفضل تسمع لهم:",
            insiderAnswerPromptEn = "Write when or where you prefer listening to them:",
            outsiderAnswerPrompt = "اكتب كيف تختار أغانيك المفضلة بالعادة:",
            outsiderAnswerPromptEn = "Write how you usually pick songs for your playlist:",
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
            wordsEn = listOf(
                "Strawberry", "Mango", "Watermelon", "Avocado", "Pomegranate", "Orange", "Banana",
                "Apple", "Pineapple", "Kiwi", "Carrot", "Tomato", "Eggplant", "Potato",
                "Cucumber", "Lemon", "Grapes", "Cherry", "Coconut", "Fig"
            ),
            questionStarters = listOf(
                "ينأكل بقشره ولا لازم تقشره؟",
                "طعمه حلو، حامض، ولا ينطبخ مع الأكل؟",
                "وش لونه من برّا ومن جوّا؟",
                "يتسوى منه عصير مشهور؟",
                "حجمه كبير ولا صغير في اليد؟"
            ),
            questionStartersEn = listOf(
                "Do you eat it with the peel or peel it first?",
                "Is it sweet, sour, or cooked in savory dishes?",
                "What colors is it outside and inside?",
                "Is it popular for making juice?",
                "Is it large or small in your hand?"
            ),
            insiderAnswerPrompt = "اكتب لونه من الداخل أو طريقة أكله المفضلة عندك:",
            insiderAnswerPromptEn = "Write its inside color or your favorite way to eat it:",
            outsiderAnswerPrompt = "اكتب صفة مفضلة عندك في الفواكه أو الخضار:",
            outsiderAnswerPromptEn = "Write a quality you like in fruits or veggies:",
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
            wordsEn = listOf(
                "Hospital", "School", "Airport", "Football Stadium", "Spaceship", "Submarine",
                "Museum", "Courtroom", "Circus", "Library", "5-Star Hotel", "Train Station",
                "Surgeon", "Pilot", "Astronaut", "Software Engineer", "Chef", "Detective"
            ),
            questionStarters = listOf(
                "هل تزوره يومياً ولا في مناسبات معينة؟",
                "هل يحتاج لبس رسمي أو زي خاص؟",
                "هل يكون فيه زحمة ناس ولا هدوء؟",
                "تروحه بالصيف ولا بأي وقت بالسنة؟",
                "كم تقضي فيه من الوقت عادةً؟"
            ),
            questionStartersEn = listOf(
                "Do people go there daily or on special occasions?",
                "Does it require a uniform or dress code?",
                "Is it usually crowded or quiet?",
                "Can you visit it any time of the year?",
                "How long do people normally spend there?"
            ),
            insiderAnswerPrompt = "اكتب أداة أو شيء واحد تلاقيه هناك دائماً:",
            insiderAnswerPromptEn = "Write one tool or object you always find there:",
            outsiderAnswerPrompt = "اكتب شيء تحب تاخذه معك لما تطلع من البيت:",
            outsiderAnswerPromptEn = "Write something you like taking along whenever going out:",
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
            wordsEn = listOf(
                "TikTok", "Instagram", "WhatsApp", "YouTube", "ChatGPT", "iPhone",
                "PlayStation", "Wi-Fi", "Bluetooth", "Drone", "VR Headset",
                "Snapchat", "Discord", "Telegram", "Power Bank", "Smartwatch"
            ),
            questionStarters = listOf(
                "هل تستخدمه كل يوم ولا بس وقت الحاجة؟",
                "هل يشتغل بدون إنترنت؟",
                "هل يضيع وقتك كثير ولا ينجز لك شغلك؟",
                "تقدر تعيش أسبوع كامل بدونه؟",
                "يميل للشباب أكثر ولا يستخدمه الكل؟"
            ),
            questionStartersEn = listOf(
                "Do you use it daily or only when needed?",
                "Does it work without internet?",
                "Does it waste hours or boost productivity?",
                "Could you live an entire week without it?",
                "Do mostly young people use it or everyone?"
            ),
            insiderAnswerPrompt = "اكتب كم ساعة باليوم تقريباً تقضيها عليه أو تستخدمه:",
            insiderAnswerPromptEn = "Write roughly how many hours a day you use it:",
            outsiderAnswerPrompt = "اكتب كم ساعة تستخدم جوالك باليوم تقريباً:",
            outsiderAnswerPromptEn = "Write roughly how many hours a day you use your phone:",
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
        wordsEn = custom.words,
        questionStarters = listOf(
            "كم مرة تقابله أو تسمع عنه في حياتك؟",
            "هل يناسب جمعة الأصحاب ولا العائلة؟",
            "لو وصفته بكلمة وحدة إيش بتكون؟",
            "هل تحبه ولا مالك فيه؟",
        ),
        questionStartersEn = listOf(
            "How often do you run into or hear about it?",
            "Does it fit a friends' hangout or family gathering?",
            "If you described it in one word, what would it be?",
            "Do you like it or not really?",
        ),
        insiderAnswerPrompt = "اكتب كلمة تلمّح للسالفة بدون ما تحرقها:",
        insiderAnswerPromptEn = "Write a hint word without giving it away:",
        outsiderAnswerPrompt = "اكتب كلمة عامة تناسب موضوع الجلسة:",
        outsiderAnswerPromptEn = "Write a general word fitting the theme:",
        isCustom = true,
    )
}

fun SalfahCategory.localizedTitle(isEn: Boolean): String = if (isEn) titleEn else titleAr
fun SalfahCategory.localizedDescription(isEn: Boolean): String = if (isEn) descriptionEn else descriptionAr
fun SalfahCategory.localizedWords(isEn: Boolean): List<String> = if (isEn) wordsEn else words
fun SalfahCategory.localizedQuestionStarters(isEn: Boolean): List<String> = if (isEn) questionStartersEn else questionStarters
fun SalfahCategory.localizedInsiderPrompt(isEn: Boolean): String = if (isEn) insiderAnswerPromptEn else insiderAnswerPrompt
fun SalfahCategory.localizedOutsiderPrompt(isEn: Boolean): String = if (isEn) outsiderAnswerPromptEn else outsiderAnswerPrompt
