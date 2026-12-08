package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import com.example.audio.SoundEngine
import com.example.data.CurriculumRepository
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyOptionButton
import com.example.ui.components.HooshinaCard
import com.example.ui.components.HooshinaProgressBar
import com.example.ui.components.HoshiMascot
import com.example.ui.components.HoshiMood
import com.example.ui.components.HoshiSpeechBubble
import com.example.ui.components.NeuralNetworkBackground
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBlueButtonBrush
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.LogoViolet
import com.example.ui.theme.RobotCyanGlow
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.65f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = 280f),
        label = "splash_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "splash_alpha",
    )
    val pulseTransition = rememberInfiniteTransition(label = "splash_rings")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring_pulse",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1550)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(LogoViolet, DarkRoyalBlue, Color(0xFF090D16))
                )
            )
            .clickable { onFinished() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val baseR = size.minDimension * 0.24f * ringScale
            drawCircle(color = RobotCyanGlow.copy(alpha = 0.10f), radius = baseR * 1.55f, center = c)
            drawCircle(color = RobotCyanGlow.copy(alpha = 0.16f), radius = baseR * 1.15f, center = c)
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .padding(24.dp),
        ) {
            HoshiMascot(mood = HoshiMood.CELEBRATING, size = 160.dp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "هوشینا",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "یادگیری هوش مصنوعی با ربات هوشی",
                style = MaterialTheme.typography.titleMedium,
                color = RobotCyanGlow,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    onComplete: (
        name: String,
        knowledgeLevel: String,
        learningReason: String,
        dailyGoalXp: Int,
        takePlacementTest: Boolean,
    ) -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("beginner") }
    var reason by remember { mutableStateOf("کنجکاوی و یادگیری") }
    var dailyGoal by remember { mutableIntStateOf(20) }

    BackHandler(enabled = step > 0) {
        step--
    }

    NeuralNetworkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
            ) {
                // Header progress bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (step > 0) {
                        IconButton(onClick = { step-- }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "مرحله قبل",
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                    HooshinaProgressBar(
                        progress = (step + 1) / 5f,
                        fillColor = LogoViolet,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${toPersianDigits(step + 1)} از ${toPersianDigits(5)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalHooshinaColors.current.mutedText,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 400f)) {
                            if (forward) -it / 3 else it / 3
                        } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(170)) {
                                if (forward) it / 3 else -it / 3
                            } + fadeOut(tween(150)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "onboarding_step",
                ) { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when (currentStep) {
                            0 -> {
                                Spacer(modifier = Modifier.height(20.dp))
                                HoshiMascot(mood = HoshiMood.HAPPY, size = 160.dp)
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "به هوشینا خوش اومدی! 👋",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "سلام! من «هوشی» هستم؛ هم‌سفر تو در دنیای شگفت‌انگیز هوش مصنوعی.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "در هوشینا با درس‌های کوتاه، تمرین‌های بازی‌محور، الماس و نشان‌های افتخار، مفاهیم هوش مصنوعی را به زبان ساده و فارسی یاد می‌گیری!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LocalHooshinaColors.current.mutedText,
                                    )
                                }
                            }

                            1 -> {
                                HoshiMascot(mood = HoshiMood.WINKING, size = 110.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "اسمت چیه قهرمان؟",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "هوشی دوست دارد با اسم خودت صدایت بزند.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LocalHooshinaColors.current.mutedText,
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { if (it.length <= 28) name = it },
                                    label = { Text("نام یا نام مستعار") },
                                    placeholder = { Text("مثلاً: سارا، امیر، مریم...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = LocalHooshinaColors.current.primary,
                                        unfocusedBorderColor = LocalHooshinaColors.current.cardBorder,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input"),
                                )
                            }

                            2 -> {
                                HoshiMascot(mood = HoshiMood.THINKING, size = 104.dp)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "آشنایی فعلیت با هوش مصنوعی چقدره؟",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                val levels = listOf(
                                    Triple("beginner", "تازه‌کارم (مبتدی)", "هیچ پیش‌زمینه‌ای ندارم و می‌خوام از صفر شروع کنم 🌱"),
                                    Triple("intermediate", "کمی آشنا هستم", "با چت‌بات‌ها کار کردم ولی مفاهیم پایه را دقیق نمی‌دانم 💡"),
                                    Triple("advanced", "پیشرفته هستم (آزمون تعیین سطح)", "مفاهیم پایه را بلدم و می‌خواهم با یک آزمون سریع فصل‌های اول را رد کنم 🚀"),
                                )
                                levels.forEach { (id, title, sub) ->
                                    SelectableOptionCard(
                                        title = title,
                                        subtitle = sub,
                                        selected = level == id,
                                        onClick = { level = id },
                                        testTag = "level_$id",
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }

                            3 -> {
                                HoshiMascot(mood = HoshiMood.HAPPY, size = 104.dp)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "هدفت از یادگیری هوش مصنوعی چیه؟",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                val reasons = listOf(
                                    "پیشرفت شغلی و حرفه‌ای" to "💼",
                                    "درس، مدرسه و دانشگاه" to "🎓",
                                    "کنجکاوی و فهم دنیای فناوری" to "🔭",
                                    "ایده‌پردازی و کار با پرامپت‌ها" to "🪄",
                                )
                                reasons.forEach { (rTitle, emoji) ->
                                    SelectableOptionCard(
                                        title = "$emoji  $rTitle",
                                        subtitle = null,
                                        selected = reason == rTitle,
                                        onClick = { reason = rTitle },
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }

                            else -> {
                                HoshiMascot(mood = HoshiMood.CELEBRATING, size = 104.dp)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "هدف روزانه چقدر باشه؟",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "هر زمان بخواهی می‌توانی از تنظیمات تغییرش دهی.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalHooshinaColors.current.mutedText,
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                val goals = listOf(
                                    10 to "آرام — روزی ${toPersianDigits(10)} XP (حدود ۵ دقیقه)",
                                    20 to "منظم — روزی ${toPersianDigits(20)} XP (پیشنهادی ⭐)",
                                    30 to "جدی — روزی ${toPersianDigits(30)} XP (حدود ۱۵ دقیقه)",
                                    50 to "قهرمان — روزی ${toPersianDigits(50)} XP (تمرین فشرده 🔥)",
                                )
                                goals.forEach { (xpVal, label) ->
                                    SelectableOptionCard(
                                        title = label,
                                        subtitle = null,
                                        selected = dailyGoal == xpVal,
                                        onClick = { dailyGoal = xpVal },
                                        testTag = "goal_$xpVal",
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (step < 4) {
                    ChunkyButton(
                        onClick = { step++ },
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "onboarding_next_button",
                    ) {
                        Text(
                            text = if (step == 0) "بزن بریم!" else "ادامه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    if (level == "advanced") {
                        ChunkyButton(
                            onClick = {
                                onComplete(name, level, reason, dailyGoal, true)
                            },
                            brush = DarkBlueButtonBrush,
                            shadowColor = DarkRoyalBlueDeep,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "start_placement_button",
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "شروع آزمون تعیین سطح",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        ChunkyButton(
                            onClick = {
                                onComplete(name, level, reason, dailyGoal, false)
                            },
                            containerColor = DarkRoyalBlue,
                            shadowColor = DarkRoyalBlueDeep,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "skip_placement_button",
                        ) {
                            Text(
                                text = "شروع از فصل اول",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        ChunkyButton(
                            onClick = {
                                onComplete(name, level, reason, dailyGoal, false)
                            },
                            brush = DarkBlueButtonBrush,
                            shadowColor = DarkRoyalBlueDeep,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "onboarding_finish_button",
                        ) {
                            Text(
                                text = "شروع یادگیری با هوشی!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    val hooshinaColors = LocalHooshinaColors.current
    val borderColor = if (selected) hooshinaColors.optionSelectedBorder else hooshinaColors.cardBorder
    val lipColor = if (selected) hooshinaColors.optionSelectedLip else hooshinaColors.cardBorder

    ChunkyOptionButton(
        onClick = onClick,
        selected = selected,
        fillBrush = if (selected) hooshinaColors.softSpectrumBrush else null,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = borderColor,
        lipColor = lipColor,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
        testTag = testTag,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = hooshinaColors.mutedText,
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "انتخاب شده",
                    tint = hooshinaColors.primary,
                )
            }
        }
    }
}

@Composable
fun PlacementTestScreen(
    onFinish: (correctCount: Int) -> Unit,
    onSkipAll: () -> Unit,
) {
    val questions = remember { CurriculumRepository.placementExercises }
    var idx by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }

    BackHandler { onSkipAll() }

    val ex = questions[idx]

    NeuralNetworkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onSkipAll) {
                        Icon(Icons.Rounded.Close, contentDescription = "رد کردن آزمون")
                    }
                    HooshinaProgressBar(
                        progress = (idx + 1).toFloat() / questions.size,
                        fillColor = CyanAccent,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${toPersianDigits(idx + 1)}/${toPersianDigits(questions.size)}",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HoshiMascot(mood = HoshiMood.THINKING, size = 72.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    HoshiSpeechBubble(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "آزمون تعیین سطح سریع: به ${toPersianDigits(questions.size)} سوال پاسخ بده تا فصل‌های مناسب برات باز بشه!",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedContent(
                    targetState = idx,
                    transitionSpec = {
                        (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 420f)) { -it / 3 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(180)) { it / 3 } + fadeOut(tween(150)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "placement_q_transition",
                ) { qIdx ->
                    val currentEx = questions[qIdx]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = currentEx.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        val choices = when {
                            currentEx.options.isNotEmpty() -> currentEx.options
                            currentEx.wordBank.isNotEmpty() -> currentEx.wordBank
                            else -> listOf("درست", "غلط")
                        }
                        choices.forEachIndexed { optionIdx, label ->
                            SelectableOptionCard(
                                title = label,
                                subtitle = null,
                                selected = selectedIdx == optionIdx,
                                onClick = { selectedIdx = optionIdx },
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                ChunkyButton(
                    onClick = {
                        val chosen = selectedIdx ?: return@ChunkyButton
                        val isCorrect = when {
                            ex.options.isNotEmpty() -> chosen == ex.correctIndex
                            ex.wordBank.isNotEmpty() -> ex.wordBank[chosen] == ex.correctBlankWord
                            else -> (chosen == 0) == ex.trueFalseAnswer
                        }
                        if (isCorrect) {
                            correctCount++
                            SoundEngine.playCorrect()
                        } else {
                            SoundEngine.playWrong()
                        }
                        selectedIdx = null
                        if (idx + 1 < questions.size) {
                            idx++
                        } else {
                            onFinish(correctCount)
                        }
                    },
                    enabled = selectedIdx != null,
                    brush = DarkBlueButtonBrush,
                    shadowColor = DarkRoyalBlueDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (idx + 1 < questions.size) "سوال بعدی" else "ثبت و نمایش نتیجه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
