package com.example.data

import com.example.model.AchievementDef
import com.example.model.BotPlayer
import com.example.model.CurriculumUnit
import com.example.model.Exercise
import com.example.model.GlossaryTerm
import com.example.model.Lesson
import com.example.model.QuestState
import com.example.model.ShopItemDef
import com.example.ui.components.HoshiOutfit
import kotlin.math.abs

object CurriculumRepository {

    val allUnits: List<CurriculumUnit> by lazy {
        CurriculumUnits1To4.units + CurriculumUnits5To8.units
    }

    val allLessons: List<Lesson> by lazy {
        allUnits.flatMap { it.lessons }
    }

    private val exerciseByIdMap: Map<String, Exercise> by lazy {
        allLessons.flatMap { it.exercises }.associateBy { it.id }
    }

    fun getUnit(unitId: Int): CurriculumUnit? = allUnits.find { it.id == unitId }

    fun getLesson(lessonId: String): Lesson? = allLessons.find { it.id == lessonId }

    fun getExercise(exerciseId: String): Exercise? = exerciseByIdMap[exerciseId]

    fun getNextLessonId(completedLessonIds: Set<String>): String {
        return allLessons.firstOrNull { it.id !in completedLessonIds }?.id ?: allLessons.last().id
    }

    fun getUnitIdForLesson(lessonId: String): Int {
        return getLesson(lessonId)?.unitId ?: 1
    }

    /**
     * Placement test (آزمون تعیین سطح) for advanced users during onboarding.
     * Scoring high allows skipping Unit 1 or Units 1-2 or Units 1-3!
     */
    val placementExercises: List<Exercise> by lazy {
        listOf(
            exerciseByIdMap["u1_l3_e1"]!!,
            exerciseByIdMap["u2_l2_e1"]!!,
            exerciseByIdMap["u3_l2_e2"]!!,
            exerciseByIdMap["u3_l3_e1"]!!,
            exerciseByIdMap["u4_l3_e2"]!!,
            exerciseByIdMap["u4_l4_e1"]!!,
            exerciseByIdMap["u5_l1_e2"]!!,
            exerciseByIdMap["u6_l4_e1"]!!,
        )
    }

    val glossaryTerms: List<GlossaryTerm> by lazy {
        listOf(
            GlossaryTerm("g1", "هوش مصنوعی", "Artificial Intelligence (AI)", "علم و فناوری ساخت سیستم‌هایی که کارهای نیازمند هوش انسانی مانند یادگیری، استدلال و تشخیص را انجام می‌دهند.", "پیشنهاد مسیر کم‌ترافیک یا پاسخگویی هوشمند.", 1),
            GlossaryTerm("g2", "هوش محدود", "Narrow AI (ANI)", "هوش مصنوعی که فقط برای یک وظیفه مشخص طراحی و آموزش دیده است.", "سیستم تشخیص پلاک یا مترجم ماشینی.", 1),
            GlossaryTerm("g3", "هوش عمومی مصنوعی", "Artificial General Intelligence (AGI)", "هوش فرضی در سطح انسان که بتواند هر مسئله جدیدی را یاد بگیرد و حل کند.", "هنوز ساخته نشده است.", 1),
            GlossaryTerm("g4", "آزمون تورینگ", "Turing Test", "آزمونی که بررسی می‌کند آیا یک ماشین می‌تواند طوری گفتگو کند که انسان آن را از انسان واقعی تشخیص ندهد.", "معرفی‌شده توسط آلن تورینگ در سال ۱۹۵۰.", 1),
            GlossaryTerm("g5", "داده ساختاریافته", "Structured Data", "داده‌های منظم در قالب جدول با سطر و ستون مشخص.", "جدول نمرات یا فاکتورهای فروش در اکسل.", 2),
            GlossaryTerm("g6", "دیتاست", "Dataset", "مجموعه‌ای از داده‌های جمع‌آوری و سازمان‌دهی‌شده برای آموزش و آزمایش مدل‌ها.", "دیتاست ۵۰ هزار عکس برچسب‌دار میوه‌ها.", 2),
            GlossaryTerm("g7", "ویژگی", "Feature", "متغیر ورودی یا مشخصه‌ای که مدل از روی آن پیش‌بینی انجام می‌دهد.", "متراژ، سال ساخت و محله در قیمت خانه.", 2),
            GlossaryTerm("g8", "برچسب", "Label", "مقدار هدف یا پاسخ صحیحی که مدل باید آن را پیش‌بینی کند.", "کلمه «هرزنامه» یا «عادی» برای ایمیل.", 2),
            GlossaryTerm("g9", "داده پرت", "Outlier", "داده‌ای که اختلاف شدید و غیرعادی با سایر نمونه‌ها دارد.", "ثبت سن ۹۹۹ سال در فرم ثبت‌نام.", 2),
            GlossaryTerm("g10", "پاکسازی داده", "Data Cleaning", "اصلاح خطاها، حذف تکراری‌ها و پر کردن مقادیر گم‌شده پیش از آموزش مدل.", "حذف کاراکترهای نامعتبر در شماره تلفن‌ها.", 2),
            GlossaryTerm("g11", "یادگیری ماشین", "Machine Learning (ML)", "زیرشاخه‌ای از AI که در آن کامپیوتر بدون برنامه‌نویسی تک‌تک قوانین، الگوها را از داده‌ها یاد می‌گیرد.", "کشف الگوی خرید مشتریان.", 3),
            GlossaryTerm("g12", "یادگیری با ناظر", "Supervised Learning", "آموزش مدل با داده‌هایی که برچسب پاسخ صحیح دارند.", "تشخیص تومور با عکس‌های برچسب‌دار پزشک.", 3),
            GlossaryTerm("g13", "دسته‌بندی", "Classification", "پیش‌بینی یک گروه یا کلاس مشخص برای هر داده.", "تعیین اینکه پیامک تبلیغاتی است یا نه.", 3),
            GlossaryTerm("g14", "رگرسیون", "Regression", "پیش‌بینی یک مقدار عددی پیوسته.", "تخمین قیمت آپارتمان یا دمای فردا.", 3),
            GlossaryTerm("g15", "یادگیری بدون ناظر", "Unsupervised Learning", "یافتن ساختار و گروه‌های پنهان در داده‌های بی‌برچسب.", "بخش‌بندی مشتریان بدون دسته‌بندی قبلی.", 3),
            GlossaryTerm("g16", "خوشه‌بندی", "Clustering", "قرار دادن داده‌های شبیه به هم در گروه‌های خودکار.", "الگوریتم K-Means.", 3),
            GlossaryTerm("g17", "یادگیری تقویتی", "Reinforcement Learning (RL)", "یادگیری عامل هوشمند از طریق آزمون و خطا در محیط و دریافت پاداش یا جریمه.", "آموزش ربات برای حفظ تعادل یا بازی شطرنج.", 3),
            GlossaryTerm("g18", "استنتاج", "Inference", "استفاده از مدل آموزش‌دیده برای پیش‌بینی روی داده‌های جدید.", "باز کردن قفل گوشی با تشخیص چهره در لحظه.", 3),
            GlossaryTerm("g19", "شبکه عصبی", "Neural Network", "مدل محاسباتی لایه‌لایه با الهام از نورون‌های مغز.", "تشخیص دست‌خط با شبکه چندلایه.", 4),
            GlossaryTerm("g20", "وزن", "Weight", "عددی در شبکه عصبی که اهمیت هر ورودی را مشخص می‌کند و در آموزش تنظیم می‌شود.", "وزن بالا برای متراژ در قیمت خانه.", 4),
            GlossaryTerm("g21", "یادگیری عمیق", "Deep Learning", "استفاده از شبکه‌های عصبی با لایه‌های پنهان متعدد برای یادگیری مفاهیم پیچیده.", "مدل‌های تشخیص صدا و تصویر مدرن.", 4),
            GlossaryTerm("g22", "پس‌انتشار خطا", "Backpropagation", "الگوریتم برگرداندن خطا از خروجی به لایه‌های قبلی برای اصلاح وزن‌ها.", "موتور یادگیری شبکه‌های عصبی.", 4),
            GlossaryTerm("g23", "گرادیان کاهشی", "Gradient Descent", "روش حرکت گام‌به‌گام در جهت کاهش تابع خطا.", "پایین آمدن از تپه خطا به سمت دره.", 4),
            GlossaryTerm("g24", "بیش‌برازش", "Overfitting", "حفظ کردن جزئیات و نویز داده آموزش و ضعف در داده‌های جدید.", "دقت ۹۹٪ در تمرین ولی ۵۵٪ در آزمون.", 4),
            GlossaryTerm("g25", "کم‌برازش", "Underfitting", "سادگی بیش از حد مدل که حتی الگوی داده‌های آموزش را یاد نمی‌گیرد.", "دقت پایین در هر دو مجموعه تمرین و آزمون.", 4),
            GlossaryTerm("g26", "دراپ‌اوت", "Dropout", "خاموش کردن تصادفی بخشی از نورون‌ها حین آموزش برای جلوگیری از بیش‌برازش.", "افزایش قدرت تعمیم‌پذیری شبکه.", 4),
            GlossaryTerm("g27", "پردازش زبان طبیعی", "Natural Language Processing (NLP)", "فناوری درک، تحلیل و تولید زبان انسان توسط ماشین.", "مترجم فارسی و چت‌بات‌ها.", 5),
            GlossaryTerm("g28", "توکن", "Token", "واحدهای کوچک شکسته‌شده متن (کلمه یا زیرکلمه) برای ورود به مدل زبانی.", "تبدیل جمله به دنباله شناسه‌های عددی.", 5),
            GlossaryTerm("g29", "تحلیل احساسات", "Sentiment Analysis", "تشخیص بار عاطفی مثبت، منفی یا خنثی یک متن.", "بررسی رضایت کاربران از نظرات فروشگاه.", 5),
            GlossaryTerm("g30", "تشخیص موجودیت‌های نام‌دار", "Named Entity Recognition (NER)", "یافتن نام افراد، مکان‌ها، تاریخ‌ها و سازمان‌ها در متن.", "تشخیص «تهران» به عنوان مکان.", 5),
            GlossaryTerm("g31", "تبدیل گفتار به متن", "Speech-to-Text (ASR)", "تبدیل صدای گفتاری انسان به متن تایپ‌شده.", "تایپ صوتی فارسی در گوشی.", 5),
            GlossaryTerm("g32", "ترنسفورمر", "Transformer", "معماری انقلابی شبکه عصبی مبتنی بر مکانیزم توجه برای پردازش موازی متن.", "پایه تمام مدل‌های زبانی بزرگ امروزی.", 5),
            GlossaryTerm("g33", "مکانیزم توجه", "Self-Attention", "توانایی مدل برای سنجش ارتباط معنایی کلمات مختلف جمله با یکدیگر.", "فهم مرجع ضمیر «او» در جمله طولانی.", 5),
            GlossaryTerm("g34", "مدل زبانی بزرگ", "Large Language Model (LLM)", "مدل زبانی عظیم آموزش‌دیده بر میلیاردها متن برای تولید و فهم زبان.", "دستیارهای گفتگومحور مدرن.", 6),
            GlossaryTerm("g35", "پرامپت", "Prompt", "متن دستور، پرسش یا زمینه‌ای که کاربر به هوش مصنوعی می‌دهد.", "نوشتن دستور دقیق با نقش و قالب خروجی.", 6),
            GlossaryTerm("g36", "تفکر زنجیره‌ای", "Chain-of-Thought (CoT)", "وادار کردن مدل به توضیح گام‌به‌گام استدلال برای کاهش خطای منطقی.", "اضافه کردن «قدم‌به‌قدم حل کن» در پرامپت.", 6),
            GlossaryTerm("g37", "پرامپت چندنمونه‌ای", "Few-Shot Prompting", "دادن ۲ تا ۳ مثال ورودی و خروجی درون پرامپت برای یاد دادن فرمت دقیق.", "نمایش دو نمونه خلاصه‌نویسی پیش از متن سوم.", 6),
            GlossaryTerm("g38", "توهم هوش مصنوعی", "AI Hallucination", "تولید اطلاعات غلط یا ساختگی توسط مدل زبانی با لحنی کاملاً مطمئن.", "ساختن نام کتاب یا آمار خیالی.", 6),
            GlossaryTerm("g39", "تولید تقویت‌شده با بازیابی", "Retrieval-Augmented Generation (RAG)", "جستجو در اسناد معتبر و به‌روز پیش از تولید پاسخ توسط LLM.", "پاسخگویی دقیق از روی فایل‌های آیین‌نامه شرکت.", 6),
            GlossaryTerm("g40", "بینایی ماشین", "Computer Vision (CV)", "توانایی کامپیوتر در تحلیل و درک محتوای تصاویر و ویدیوها.", "تشخیص پلاک و عکاسی پرتره.", 7),
            GlossaryTerm("g41", "نویسه‌خوان نوری", "Optical Character Recognition (OCR)", "استخراج متن تایپی یا دست‌نویس از روی تصویر.", "اسکن کارت ملی یا قبض.", 7),
            GlossaryTerm("g42", "تشخیص اشیا", "Object Detection", "شناسایی چند شیء و رسم کادر دور هر کدام در تصویر.", "شناسایی عابران و خودروها در خیابان.", 7),
            GlossaryTerm("g43", "قطعه‌بندی تصویر", "Image Segmentation", "جدا کردن مرز دقیق هر شیء در سطح تک‌تک پیکسل‌ها.", "حذف دقیق پس‌زمینه عکس.", 7),
            GlossaryTerm("g44", "مدل انتشار", "Diffusion Model", "مدل مولد تصویری که با زدودن تدریجی نویز، تصویر جدید خلق می‌کند.", "تولید تصویر هنری از متن.", 7),
            GlossaryTerm("g45", "دیپ‌فیک", "Deepfake", "جعل واقع‌گرایانه چهره یا صدای افراد در ویدیو و صوت با هوش مصنوعی.", "کلاهبرداری کلون صدا یا ویدیوهای جعلی.", 7),
            GlossaryTerm("g46", "سوگیری الگوریتمی", "Algorithmic Bias", "تصمیم‌گیری ناعادلانه مدل به دلیل داده‌های آموزشی نامتوازن یا تبعیض‌آمیز.", "دقت کمتر سیستم در گروه‌های کم‌نماینده.", 8),
            GlossaryTerm("g47", "گمنام‌سازی داده", "Data Anonymization", "حذف نشانه‌های هویتی افراد پیش از تحلیل یا ارسال داده.", "حذف نام و کد ملی در دیتاست پزشکی.", 8),
            GlossaryTerm("g48", "هوش مصنوعی روی دستگاه", "On-Device AI", "اجرای مدل هوش مصنوعی مستقیماً روی گوشی بدون نیاز به ارسال داده به سرور.", "حفظ حریم خصوصی و عملکرد آفلاین.", 8),
        )
    }

    val achievements: List<AchievementDef> by lazy {
        listOf(
            AchievementDef("first_step", "اولین قدم", "اولین درس هوشینا را با موفقیت کامل کن", "🚀", 1, 15),
            AchievementDef("streak_3", "شعله پایدار", "۳ روز پیاپی بدون وقفه تمرین کن", "🔥", 3, 25),
            AchievementDef("streak_7", "۷ روز پیاپی", "یک هفته کامل هر روز یک درس بخوان", "⚡", 7, 60),
            AchievementDef("no_mistake", "بدون اشتباه", "یک درس را با دقت ۱۰۰٪ و بدون حتی یک غلط تمام کن", "🎯", 1, 20),
            AchievementDef("xp_100", "صدتایی!", "مجموع امتیازت را به ۱۰۰ XP برسان", "⭐", 100, 20),
            AchievementDef("xp_500", "قهرمان یادگیری", "مجموع ۵۰۰ XP کسب کن", "🏅", 500, 40),
            AchievementDef("xp_1000", "۱۰۰۰ امتیاز", "با ۱۰۰۰ XP به جمع نخبگان هوش مصنوعی بپیوند", "👑", 1000, 80),
            AchievementDef("prompt_master", "استاد پرامپت", "۳ درس از فصل مدل‌های زبانی و پرامپت را کامل کن", "🪄", 3, 35),
            AchievementDef("treasure_hunter", "شکارچی گنج", "۳ صندوقچه گنج را در مسیر یادگیری باز کن", "💎", 3, 30),
            AchievementDef("unit_finisher", "فاتح ۴ فصل", "حداقل ۲۰ درس از مسیر را تکمیل کن", "🎓", 20, 50),
            AchievementDef("fashion_hoshi", "خوش‌پوش", "یک لباس جدید برای ربات هوشی از فروشگاه بخر", "🕶️", 1, 20),
            AchievementDef("scholar_all", "دانش‌آموخته هوشینا", "هر ۴۰ درس دوره هوش مصنوعی را کامل کن", "🏆", 40, 150),
        )
    }

    val shopItems: List<ShopItemDef> by lazy {
        listOf(
            ShopItemDef(
                id = "streak_freeze",
                title = "محافظ استریک",
                description = "اگر یک روز یادت رفت درس بخوانی، استریکت را حفظ می‌کند.",
                emoji = "🧊",
                priceGems = 30,
                category = "powerup",
            ),
            ShopItemDef(
                id = "heart_refill",
                title = "پر کردن کامل قلب‌ها",
                description = "همه ۵ قلب تو را بلافاصله پر می‌کند تا بدون انتظار ادامه دهی.",
                emoji = "❤️",
                priceGems = 25,
                category = "powerup",
            ),
            ShopItemDef(
                id = "double_xp",
                title = "بوستر ۲ برابر XP",
                description = "به مدت ۱۵ دقیقه تمام امتیازهای درس‌ها ۲ برابر حساب می‌شوند!",
                emoji = "⚡",
                priceGems = 40,
                category = "powerup",
            ),
            ShopItemDef(
                id = HoshiOutfit.GLASSES.id,
                title = HoshiOutfit.GLASSES.titleFa,
                description = "عینک طلایی هوشمند که ظاهر هوشی را بسیار باهوش‌تر می‌کند.",
                emoji = "🕶️",
                priceGems = HoshiOutfit.GLASSES.priceGems,
                category = "outfit",
            ),
            ShopItemDef(
                id = HoshiOutfit.HEADPHONES.id,
                title = HoshiOutfit.HEADPHONES.titleFa,
                description = "هدفون نارنجی پرانرژی برای تمرکز هنگام یادگیری.",
                emoji = "🎧",
                priceGems = HoshiOutfit.HEADPHONES.priceGems,
                category = "outfit",
            ),
            ShopItemDef(
                id = HoshiOutfit.CROWN.id,
                title = HoshiOutfit.CROWN.titleFa,
                description = "تاج طلایی ویژه یادگیرندگان برتر هوشینا.",
                emoji = "👑",
                priceGems = HoshiOutfit.CROWN.priceGems,
                category = "outfit",
            ),
            ShopItemDef(
                id = HoshiOutfit.WIZARD_HAT.id,
                title = HoshiOutfit.WIZARD_HAT.titleFa,
                description = "کلاه جادوگر الگوریتم‌ها و پرامپت‌نویسی!",
                emoji = "🧙",
                priceGems = HoshiOutfit.WIZARD_HAT.priceGems,
                category = "outfit",
            ),
            ShopItemDef(
                id = HoshiOutfit.SUPER_CAPE.id,
                title = HoshiOutfit.SUPER_CAPE.titleFa,
                description = "شنل ابرقهرمان هوش مصنوعی برای جشن گرفتن پیشرفت تو.",
                emoji = "🦸",
                priceGems = HoshiOutfit.SUPER_CAPE.priceGems,
                category = "outfit",
            ),
        )
    }

    fun generateDailyQuests(): List<QuestState> = listOf(
        QuestState(
            id = "q_lessons",
            title = "۲ درس جدید کامل کن",
            target = 2,
            progress = 0,
            rewardGems = 20,
            claimed = false,
        ),
        QuestState(
            id = "q_streak_answers",
            title = "۵ پاسخ درست پشت‌سرهم بده",
            target = 5,
            progress = 0,
            rewardGems = 15,
            claimed = false,
        ),
        QuestState(
            id = "q_xp",
            title = "۳۰ امتیاز (XP) امروز کسب کن",
            target = 30,
            progress = 0,
            rewardGems = 25,
            claimed = false,
        ),
    )

    fun initialBotsForTier(tier: String): List<BotPlayer> {
        val baseOffset = when (tier) {
            "الماسی" -> 180
            "طلایی" -> 110
            "نقره‌ای" -> 60
            else -> 15
        }
        val namesAndAvatars = listOf(
            "آرمان رحیمی" to "🦊",
            "سارا محمدی" to "🦋",
            "کیانوش فرهادی" to "🦁",
            "نیلوفر کریمی" to "🌸",
            "پارسا حسینی" to "🚀",
            "مهسا توکلی" to "🦉",
            "امیرحسین مرادی" to "⚡",
            "درسا کاظمی" to "🌟",
            "سهراب رضایی" to "🧠",
            "یاسمین نوری" to "🎨",
            "دانیال موسوی" to "🛸",
            "رویا جعفری" to "🍀",
            "ماهان صادقی" to "🐉",
            "هستی امینی" to "💎",
            "شایان اکبری" to "🎯",
            "تارا شریفی" to "🦊",
            "پویا نادری" to "🔥",
            "غزل باقری" to "✨",
            "کسری زمانی" to "🤖",
            "آوا سلطانی" to "🌙",
        )
        return namesAndAvatars.mapIndexed { idx, (name, avatar) ->
            val spread = ((20 - idx) * 9) + (abs(name.hashCode()) % 17)
            BotPlayer(
                id = "bot_$idx",
                name = name,
                avatarEmoji = avatar,
                xp = baseOffset + spread,
                growthPerHour = 2 + (idx % 5),
            )
        }
    }
}
