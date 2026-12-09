package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.audio.SoundEngine
import com.example.data.CurriculumRepository
import com.example.model.Exercise
import com.example.model.ExerciseType
import com.example.model.MatchPair
import com.example.model.UserState
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyOptionButton
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.HooshinaCard
import com.example.ui.components.HooshinaProgressBar
import com.example.ui.components.HoshiMascot
import com.example.ui.components.HoshiMood
import com.example.ui.components.HoshiSpeechBubble
import com.example.ui.components.NeuralNetworkBackground
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanAccentDark
import com.example.ui.theme.DarkBlueButtonBrush
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.XpGold
import com.example.ui.theme.XpGoldDark
import com.example.util.formatDurationPersian
import com.example.util.toPersianDigits
import com.example.viewmodel.LessonCompleteSummary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun LessonRunnerScreen(
    lessonId: String,
    isPractice: Boolean,
    userState: UserState,
    practiceExercises: List<Exercise>,
    onAnswerRecorded: (exercise: Exercise, isCorrect: Boolean, elapsedDeltaSec: Int) -> Unit,
    onPracticeAnswer: (exercise: Exercise, isCorrect: Boolean) -> Unit,
    onAdvanceLesson: () -> Unit,
    onFinishPractice: (correctCount: Int, totalCount: Int, elapsedSeconds: Int) -> Unit,
    onAbort: () -> Unit,
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    BackHandler { showExitConfirm = true }

    // Determine current exercise & progress (using timestamps so there is zero 1s recomposition churn)
    val session = userState.activeLessonSession
    var practiceIdx by remember { mutableIntStateOf(0) }
    var practiceCorrectCount by remember { mutableIntStateOf(0) }
    val lessonStartMs = remember { System.currentTimeMillis() }
    var questionStartMs by remember { mutableLongStateOf(lessonStartMs) }

    val currentExercise: Exercise?
    val progressRatio: Float
    val isReviewRound: Boolean

    if (isPractice) {
        currentExercise = practiceExercises.getOrNull(practiceIdx)
        progressRatio = if (practiceExercises.isEmpty()) 1f else (practiceIdx + 1).toFloat() / practiceExercises.size
        isReviewRound = false
    } else {
        val currentId = session?.queueExerciseIds?.getOrNull(session.currentQueueIndex)
        currentExercise = currentId?.let { CurriculumRepository.getExercise(it) }
        val total = (session?.queueExerciseIds?.size ?: 1).coerceAtLeast(1)
        val idx = (session?.currentQueueIndex ?: 0)
        progressRatio = (idx + 1).toFloat() / total
        val baseCount = CurriculumRepository.getLesson(lessonId)?.exercises?.size ?: total
        isReviewRound = idx >= baseCount
    }

    if (currentExercise == null) {
        LaunchedEffect(Unit) { onAbort() }
        return
    }

    // Per-exercise interactive state keyed by currentExercise.id + queue position
    val questionKey = if (isPractice) "p_${practiceIdx}_${currentExercise.id}" else "l_${session?.currentQueueIndex}_${currentExercise.id}"
    var checkedState by remember(questionKey) { mutableStateOf<Boolean?>(null) } // null=unanswered, true=correct, false=wrong
    var showHint by remember(questionKey) { mutableStateOf(false) }

    // Exercise-specific states
    var selectedOptionIndex by remember(questionKey) { mutableStateOf<Int?>(null) }
    var selectedVisualId by remember(questionKey) { mutableStateOf<String?>(null) }
    var selectedTrueFalse by remember(questionKey) { mutableStateOf<Boolean?>(null) }
    var selectedBlankWord by remember(questionKey) { mutableStateOf<String?>(null) }
    val sentenceChosenIndices = remember(questionKey) { mutableStateListOf<Int>() }
    val shuffledSentenceWords = remember(questionKey) {
        currentExercise.orderedWords.mapIndexed { i, w -> i to w }.shuffled()
    }

    // Match pairs state
    val shuffledDefs = remember(questionKey) {
        currentExercise.matchPairs.shuffled()
    }
    var selectedTermId by remember(questionKey) { mutableStateOf<String?>(null) }
    var selectedDefId by remember(questionKey) { mutableStateOf<String?>(null) }
    val matchedPairIds = remember(questionKey) { mutableStateListOf<String>() }
    var wrongMatchFlash by remember(questionKey) { mutableStateOf(false) }
    var matchMistakeMade by remember(questionKey) { mutableStateOf(false) }

    // Shake animation for wrong answers
    val shakeOffset = remember(questionKey) { Animatable(0f) }

    LaunchedEffect(checkedState) {
        if (checkedState == false) {
            val deltas = listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f)
            for (d in deltas) {
                shakeOffset.animateTo(d, tween(45))
            }
        }
    }

    val canSubmit = when (currentExercise.type) {
        ExerciseType.MULTIPLE_CHOICE, ExerciseType.FIX_PROMPT, ExerciseType.SCENARIO -> selectedOptionIndex != null
        ExerciseType.IMAGE_CHOICE -> selectedVisualId != null
        ExerciseType.TRUE_FALSE -> selectedTrueFalse != null
        ExerciseType.FILL_BLANK -> selectedBlankWord != null
        ExerciseType.SENTENCE_BUILDER -> sentenceChosenIndices.size == currentExercise.orderedWords.size
        ExerciseType.MATCH_PAIRS -> matchedPairIds.size == currentExercise.matchPairs.size
    }

    val correctAnswerText = remember(questionKey) {
        when (currentExercise.type) {
            ExerciseType.MULTIPLE_CHOICE, ExerciseType.FIX_PROMPT, ExerciseType.SCENARIO ->
                currentExercise.options.getOrElse(currentExercise.correctIndex) { "" }
            ExerciseType.IMAGE_CHOICE ->
                currentExercise.visualOptions.find { it.id == currentExercise.correctVisualId }?.label ?: ""
            ExerciseType.TRUE_FALSE ->
                if (currentExercise.trueFalseAnswer) "درست" else "غلط"
            ExerciseType.FILL_BLANK -> currentExercise.correctBlankWord
            ExerciseType.SENTENCE_BUILDER -> currentExercise.orderedWords.joinToString(" ")
            ExerciseType.MATCH_PAIRS -> "همه جفت‌ها"
        }
    }

    val hoshiMood = when (checkedState) {
        true -> HoshiMood.CELEBRATING
        false -> HoshiMood.SAD
        null -> if (showHint) HoshiMood.WINKING else HoshiMood.THINKING
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NeuralNetworkBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    // Top Exercise Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { showExitConfirm = true },
                            modifier = Modifier.testTag("lesson_close_button"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "خروج از درس")
                        }
                        HooshinaProgressBar(
                            progress = progressRatio,
                            fillColor = if (isPractice) CyanAccent else SuccessGreen,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "قلب‌ها",
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = toPersianDigits(userState.hearts),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ErrorRed,
                            )
                        }
                    }

                    if (isReviewRound || isPractice || userState.currentCorrectStreak >= 2) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isReviewRound || isPractice) {
                                Surface(
                                    color = if (isPractice) CyanAccent.copy(alpha = 0.16f) else XpGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = if (isPractice) "تمرین تقویتی (بدون کم شدن قلب ❤️)" else "مرور دوباره سوال قبلی 🔁",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPractice) {
                                            if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccentDark
                                        } else {
                                            if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark
                                        },
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            if (userState.currentCorrectStreak >= 2) {
                                Surface(
                                    color = com.example.ui.theme.StreakOrange.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, com.example.ui.theme.StreakOrange.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = "🔥 ${toPersianDigits(userState.currentCorrectStreak)} پاسخ درست پشت‌سرهم!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (LocalHooshinaColors.current.isDark) Color(0xFFFDBA74) else com.example.ui.theme.StreakOrangeDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mascot + Duolingo Speech Bubble
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        HoshiMascot(
                            mood = hoshiMood,
                            outfitId = userState.equippedOutfit,
                            size = 68.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        HoshiSpeechBubble(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (showHint && currentExercise.hint.isNotEmpty()) {
                                        "💡 راهنمایی: ${currentExercise.hint}"
                                    } else {
                                        exerciseTypeLabel(currentExercise.type)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalHooshinaColors.current.mutedText,
                                    modifier = Modifier.weight(1f),
                                )
                                if (currentExercise.hint.isNotEmpty() && checkedState == null) {
                                    IconButton(
                                        onClick = {
                                            SoundEngine.playTap()
                                            showHint = !showHint
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = "نمایش راهنمایی هوشی",
                                            tint = if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Question Body with smooth RTL Duolingo slide-and-fade between exercises
                    AnimatedContent(
                        targetState = questionKey,
                        transitionSpec = {
                            (slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
                            ) { -it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(180)) { it / 3 } + fadeOut(tween(160)))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        label = "question_transition",
                    ) { _ ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = currentExercise.prompt,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                        val hooshinaColors = LocalHooshinaColors.current
                        when (currentExercise.type) {
                            ExerciseType.MULTIPLE_CHOICE,
                            ExerciseType.FIX_PROMPT,
                            ExerciseType.SCENARIO -> {
                                val letters = listOf("الف", "ب", "ج", "د")
                                currentExercise.options.forEachIndexed { idx, opt ->
                                    val isSelected = selectedOptionIndex == idx
                                    val isCorrectRevealed = checkedState != null && idx == currentExercise.correctIndex
                                    val isWrongRevealed = checkedState == false && isSelected
                                    val borderCol = when {
                                        isCorrectRevealed -> SuccessGreen
                                        isWrongRevealed -> ErrorRed
                                        isSelected -> hooshinaColors.optionSelectedBorder
                                        else -> hooshinaColors.cardBorder
                                    }
                                    val lipCol = when {
                                        isCorrectRevealed -> SuccessGreenDark
                                        isWrongRevealed -> ErrorRedDark
                                        isSelected -> hooshinaColors.optionSelectedLip
                                        else -> hooshinaColors.cardBorder
                                    }
                                    val bgCol = when {
                                        isCorrectRevealed -> hooshinaColors.successBg
                                        isWrongRevealed -> hooshinaColors.errorBg
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    ChunkyOptionButton(
                                        onClick = { selectedOptionIndex = idx },
                                        enabled = checkedState == null,
                                        selected = isSelected || isCorrectRevealed,
                                        fillBrush = if (checkedState == null && isSelected) hooshinaColors.softSpectrumBrush else null,
                                        containerColor = bgCol,
                                        borderColor = borderCol,
                                        lipColor = lipCol,
                                        cornerRadius = 18.dp,
                                        lipHeight = 4.dp,
                                        contentPadding = PaddingValues(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 10.dp),
                                        testTag = "option_$idx",
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                color = if (isSelected) DarkRoyalBlue else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = letters.getOrElse(idx) { "${toPersianDigits(idx + 1)}" },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }

                            ExerciseType.IMAGE_CHOICE -> {
                                val rows = currentExercise.visualOptions.chunked(2)
                                rows.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        rowItems.forEach { opt ->
                                            val isSelected = selectedVisualId == opt.id
                                            val isCorrectRevealed = checkedState != null && opt.id == currentExercise.correctVisualId
                                            val isWrongRevealed = checkedState == false && isSelected
                                            val borderCol = when {
                                                isCorrectRevealed -> SuccessGreen
                                                isWrongRevealed -> ErrorRed
                                                isSelected -> hooshinaColors.optionSelectedBorder
                                                else -> hooshinaColors.cardBorder
                                            }
                                            val lipCol = when {
                                                isCorrectRevealed -> SuccessGreenDark
                                                isWrongRevealed -> ErrorRedDark
                                                isSelected -> hooshinaColors.optionSelectedLip
                                                else -> hooshinaColors.cardBorder
                                            }
                                            val bgCol = when {
                                                isCorrectRevealed -> hooshinaColors.successBg
                                                isWrongRevealed -> hooshinaColors.errorBg
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                            ChunkyOptionButton(
                                                onClick = { selectedVisualId = opt.id },
                                                enabled = checkedState == null,
                                                selected = isSelected || isCorrectRevealed,
                                                fillBrush = if (checkedState == null && isSelected) hooshinaColors.softSpectrumBrush else null,
                                                containerColor = bgCol,
                                                borderColor = borderCol,
                                                lipColor = lipCol,
                                                cornerRadius = 20.dp,
                                                lipHeight = 5.dp,
                                                contentPadding = PaddingValues(16.dp),
                                                modifier = Modifier.weight(1f),
                                                testTag = "visual_opt_${opt.id}",
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Surface(
                                                        color = if (isSelected) Color.White.copy(alpha = 0.22f) else hooshinaColors.primarySoft,
                                                        shape = androidx.compose.foundation.shape.CircleShape,
                                                        border = BorderStroke(1.5.dp, borderCol.copy(alpha = 0.55f)),
                                                        modifier = Modifier.size(66.dp),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(text = opt.emoji, fontSize = 36.sp)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Text(
                                                        text = opt.label,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }

                            ExerciseType.TRUE_FALSE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    listOf(true to "درست ✅", false to "غلط ❌").forEach { (value, label) ->
                                        val isSelected = selectedTrueFalse == value
                                        val isCorrectRevealed = checkedState != null && value == currentExercise.trueFalseAnswer
                                        val isWrongRevealed = checkedState == false && isSelected
                                        val borderCol = when {
                                            isCorrectRevealed -> SuccessGreen
                                            isWrongRevealed -> ErrorRed
                                            isSelected -> hooshinaColors.optionSelectedBorder
                                            else -> hooshinaColors.cardBorder
                                        }
                                        val lipCol = when {
                                            isCorrectRevealed -> SuccessGreenDark
                                            isWrongRevealed -> ErrorRedDark
                                            isSelected -> hooshinaColors.optionSelectedLip
                                            else -> hooshinaColors.cardBorder
                                        }
                                        val bgCol = when {
                                            isCorrectRevealed -> hooshinaColors.successBg
                                            isWrongRevealed -> hooshinaColors.errorBg
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        ChunkyOptionButton(
                                            onClick = { selectedTrueFalse = value },
                                            enabled = checkedState == null,
                                            selected = isSelected || isCorrectRevealed,
                                            minHeight = 106.dp,
                                            fillBrush = if (checkedState == null && isSelected) hooshinaColors.softSpectrumBrush else null,
                                            containerColor = bgCol,
                                            borderColor = borderCol,
                                            lipColor = lipCol,
                                            cornerRadius = 20.dp,
                                            lipHeight = 5.dp,
                                            modifier = Modifier.weight(1f),
                                            testTag = "tf_$value",
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.align(Alignment.Center),
                                            )
                                        }
                                    }
                                }
                            }

                            ExerciseType.FILL_BLANK -> {
                                val displaySentence = currentExercise.blankSentence.replace(
                                    "____",
                                    selectedBlankWord?.let { " [ $it ] " } ?: " [ ............ ] ",
                                )
                                HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = displaySentence,
                                        style = MaterialTheme.typography.titleMedium,
                                        lineHeight = 30.sp,
                                    )
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    currentExercise.wordBank.forEach { word ->
                                        val isSel = selectedBlankWord == word
                                        val isCorrectRevealed = checkedState != null && word == currentExercise.correctBlankWord
                                        val isWrongRevealed = checkedState == false && isSel
                                        val borderCol = when {
                                            isCorrectRevealed -> SuccessGreen
                                            isWrongRevealed -> ErrorRed
                                            isSel -> hooshinaColors.optionSelectedBorder
                                            else -> hooshinaColors.cardBorder
                                        }
                                        val lipCol = when {
                                            isCorrectRevealed -> SuccessGreenDark
                                            isWrongRevealed -> ErrorRedDark
                                            isSel -> hooshinaColors.optionSelectedLip
                                            else -> hooshinaColors.cardBorder
                                        }
                                        val bgCol = when {
                                            isCorrectRevealed -> hooshinaColors.successBg
                                            isWrongRevealed -> hooshinaColors.errorBg
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        ChunkyOptionButton(
                                            onClick = { selectedBlankWord = word },
                                            enabled = checkedState == null,
                                            selected = isSel || isCorrectRevealed,
                                            fillMaxWidth = false,
                                            minHeight = 46.dp,
                                            fillBrush = if (isSel && checkedState == null) DarkBlueButtonBrush else null,
                                            containerColor = bgCol,
                                            contentColor = if (isSel && checkedState == null) Color.White else MaterialTheme.colorScheme.onSurface,
                                            borderColor = borderCol,
                                            lipColor = lipCol,
                                            cornerRadius = 14.dp,
                                            lipHeight = 4.dp,
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                            useChipSound = true,
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSel && checkedState == null) Color.White else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.align(Alignment.Center),
                                            )
                                        }
                                    }
                                }
                            }

                            ExerciseType.SENTENCE_BUILDER -> {
                                // Answer zone
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(124.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, hooshinaColors.cardBorder),
                                ) {
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (sentenceChosenIndices.isEmpty()) {
                                            Text(
                                                text = "روی کلمات پایین بزن تا جمله ساخته شود...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = hooshinaColors.mutedText,
                                            )
                                        } else {
                                            sentenceChosenIndices.forEach { bankPos ->
                                                val word = shuffledSentenceWords[bankPos].second
                                                ChunkyOptionButton(
                                                    onClick = { sentenceChosenIndices.remove(bankPos) },
                                                    enabled = checkedState == null,
                                                    selected = true,
                                                    fillMaxWidth = false,
                                                    minHeight = 40.dp,
                                                    fillBrush = DarkBlueButtonBrush,
                                                    contentColor = Color.White,
                                                    borderColor = DarkRoyalBlue,
                                                    lipColor = DarkRoyalBlueDeep,
                                                    cornerRadius = 12.dp,
                                                    lipHeight = 3.dp,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                                    useChipSound = true,
                                                ) {
                                                    Text(
                                                        text = word,
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.align(Alignment.Center),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                // Word bank
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    shuffledSentenceWords.forEachIndexed { bankPos, (_, word) ->
                                        val used = bankPos in sentenceChosenIndices
                                        ChunkyOptionButton(
                                            onClick = { sentenceChosenIndices.add(bankPos) },
                                            enabled = !used && checkedState == null,
                                            selected = false,
                                            fillMaxWidth = false,
                                            minHeight = 42.dp,
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            borderColor = hooshinaColors.cardBorder,
                                            lipColor = hooshinaColors.cardBorder,
                                            cornerRadius = 12.dp,
                                            lipHeight = 3.5.dp,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            useChipSound = true,
                                            modifier = Modifier.alpha(if (used) 0.25f else 1f),
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.align(Alignment.Center),
                                            )
                                        }
                                    }
                                }
                            }

                            ExerciseType.MATCH_PAIRS -> {
                                LaunchedEffect(selectedTermId, selectedDefId) {
                                    val t = selectedTermId
                                    val d = selectedDefId
                                    if (t != null && d != null) {
                                        if (t == d) {
                                            SoundEngine.playCorrect(matchedPairIds.size + 1)
                                            matchedPairIds.add(t)
                                            selectedTermId = null
                                            selectedDefId = null
                                            if (matchedPairIds.size == currentExercise.matchPairs.size && checkedState == null) {
                                                val isPerfectMatch = !matchMistakeMade
                                                checkedState = true
                                                val delta = ((System.currentTimeMillis() - questionStartMs) / 1000L).toInt().coerceAtLeast(1)
                                                if (isPractice) {
                                                    if (isPerfectMatch) practiceCorrectCount++
                                                    onPracticeAnswer(currentExercise, isPerfectMatch)
                                                } else {
                                                    onAnswerRecorded(currentExercise, isPerfectMatch, delta)
                                                }
                                            }
                                        } else {
                                            SoundEngine.playWrong()
                                            matchMistakeMade = true
                                            wrongMatchFlash = true
                                            delay(420)
                                            wrongMatchFlash = false
                                            selectedTermId = null
                                            selectedDefId = null
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    // Terms column
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        currentExercise.matchPairs.forEach { pair ->
                                            val matched = pair.id in matchedPairIds
                                            val selected = selectedTermId == pair.id
                                            MatchChipCard(
                                                text = pair.term,
                                                matched = matched,
                                                selected = selected,
                                                errorFlash = wrongMatchFlash && selected,
                                                onClick = {
                                                    if (!matched) {
                                                        selectedTermId = if (selected) null else pair.id
                                                    }
                                                },
                                            )
                                        }
                                    }
                                    // Definitions column
                                    Column(
                                        modifier = Modifier.weight(1.25f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        shuffledDefs.forEach { pair ->
                                            val matched = pair.id in matchedPairIds
                                            val selected = selectedDefId == pair.id
                                            MatchChipCard(
                                                text = pair.definition,
                                                matched = matched,
                                                selected = selected,
                                                errorFlash = wrongMatchFlash && selected,
                                                onClick = {
                                                    if (!matched) {
                                                        selectedDefId = if (selected) null else pair.id
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }

                    // Bottom Check button (hidden while feedback sheet is shown)
                    if (checkedState == null && currentExercise.type != ExerciseType.MATCH_PAIRS) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ChunkyButton(
                            onClick = {
                                val isCorrect = when (currentExercise.type) {
                                    ExerciseType.MULTIPLE_CHOICE, ExerciseType.FIX_PROMPT, ExerciseType.SCENARIO ->
                                        selectedOptionIndex == currentExercise.correctIndex
                                    ExerciseType.IMAGE_CHOICE ->
                                        selectedVisualId == currentExercise.correctVisualId
                                    ExerciseType.TRUE_FALSE ->
                                        selectedTrueFalse == currentExercise.trueFalseAnswer
                                    ExerciseType.FILL_BLANK ->
                                        selectedBlankWord == currentExercise.correctBlankWord
                                    ExerciseType.SENTENCE_BUILDER ->
                                        sentenceChosenIndices.map { shuffledSentenceWords[it].second } == currentExercise.orderedWords
                                    ExerciseType.MATCH_PAIRS -> true
                                }
                                checkedState = isCorrect
                                val delta = ((System.currentTimeMillis() - questionStartMs) / 1000L).toInt().coerceAtLeast(1)
                                if (isPractice) {
                                    if (isCorrect) practiceCorrectCount++
                                    onPracticeAnswer(currentExercise, isCorrect)
                                } else {
                                    onAnswerRecorded(currentExercise, isCorrect, delta)
                                }
                            },
                            enabled = canSubmit,
                            brush = DarkBlueButtonBrush,
                            shadowColor = DarkRoyalBlueDeep,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "check_answer_button",
                        ) {
                            Text(
                                text = "بررسی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }

        // Feedback Bottom Sheet with Duolingo spring bounce
        AnimatedVisibility(
            visible = checkedState != null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 400f),
            ) { it } + fadeIn(tween(180)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val isOk = checkedState == true
            val isDark = LocalHooshinaColors.current.isDark
            val sheetBg = if (isOk) LocalHooshinaColors.current.successBg else LocalHooshinaColors.current.errorBg
            val titleColor = if (isDark) {
                if (isOk) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
            } else {
                if (isOk) SuccessGreenDark else ErrorRedDark
            }
            val btnColor = if (isOk) SuccessGreen else ErrorRed
            val btnShadow = if (isOk) SuccessGreenDark else ErrorRedDark

            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = sheetBg,
                shadowElevation = 12.dp,
                border = BorderStroke(1.5.dp, btnColor.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = titleColor,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOk) "عالی بود! 🎉" else "پاسخ درست: $correctAnswerText",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentExercise.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ChunkyButton(
                        onClick = {
                            val now = System.currentTimeMillis()
                            questionStartMs = now
                            if (isPractice) {
                                if (practiceIdx + 1 < practiceExercises.size) {
                                    practiceIdx++
                                } else {
                                    val elapsedSec = ((now - lessonStartMs) / 1000L).toInt().coerceAtLeast(1)
                                    onFinishPractice(practiceCorrectCount, practiceExercises.size, elapsedSec)
                                }
                            } else {
                                onAdvanceLesson()
                            }
                        },
                        containerColor = btnColor,
                        shadowColor = btnShadow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "continue_after_check_button",
                    ) {
                        Text(
                            text = "ادامه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("خروج از درس؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isPractice) "اگر خارج شوی پیشرفت این جلسه تمرین ذخیره نمی‌شود."
                    else "مطمئنی می‌خوای خارج بشی؟ پاسخ‌های قبلیت ذخیره شده و بعداً می‌تونی از همینجا ادامه بدی!"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    onAbort()
                }) {
                    Text("خروج", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("ادامه درس")
                }
            },
        )
    }
}

@Composable
private fun MatchChipCard(
    text: String,
    matched: Boolean,
    selected: Boolean,
    errorFlash: Boolean,
    onClick: () -> Unit,
) {
    val hooshinaColors = LocalHooshinaColors.current
    val alpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (matched) 0.22f else 1f,
        animationSpec = tween(350),
        label = "match_fade",
    )
    val borderColor = when {
        matched -> SuccessGreen
        errorFlash -> ErrorRed
        selected -> hooshinaColors.optionSelectedBorder
        else -> hooshinaColors.cardBorder
    }
    val lipColor = when {
        matched -> SuccessGreenDark
        errorFlash -> ErrorRedDark
        selected -> hooshinaColors.optionSelectedLip
        else -> hooshinaColors.cardBorder
    }
    val bgColor = when {
        matched -> hooshinaColors.successBg
        errorFlash -> hooshinaColors.errorBg
        else -> MaterialTheme.colorScheme.surface
    }
    ChunkyOptionButton(
        onClick = onClick,
        enabled = !matched,
        selected = selected && !matched,
        minHeight = 52.dp,
        fillBrush = if (selected && !matched && !errorFlash) hooshinaColors.softSpectrumBrush else null,
        containerColor = bgColor,
        borderColor = borderColor,
        lipColor = lipColor,
        cornerRadius = 14.dp,
        lipHeight = 4.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        useChipSound = true,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
        )
    }
}

private fun exerciseTypeLabel(type: ExerciseType): String = when (type) {
    ExerciseType.MULTIPLE_CHOICE -> "گزینه درست را انتخاب کن"
    ExerciseType.IMAGE_CHOICE -> "کارت مناسب را انتخاب کن"
    ExerciseType.TRUE_FALSE -> "درست یا غلط؟"
    ExerciseType.FILL_BLANK -> "جای خالی را کامل کن"
    ExerciseType.SENTENCE_BUILDER -> "کلمات را به ترتیب درست بچین"
    ExerciseType.MATCH_PAIRS -> "جفت‌های مرتبط را به هم وصل کن"
    ExerciseType.FIX_PROMPT -> "🪄 بهترین پرامپت را انتخاب کن"
    ExerciseType.SCENARIO -> "🎭 موقعیت واقعی را تحلیل کن"
}

@Composable
fun LessonCompleteScreen(
    summary: LessonCompleteSummary,
    equippedOutfit: String,
    onContinue: () -> Unit,
) {
    var animatedXp by remember { mutableIntStateOf(0) }
    var animatedGems by remember { mutableIntStateOf(0) }
    var appeared by remember { mutableStateOf(false) }
    val heroScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 320f),
        label = "complete_hero_scale",
    )
    LaunchedEffect(summary.xpEarned, summary.gemsEarned) {
        appeared = true
        val steps = 24
        for (i in 1..steps) {
            delay(22)
            animatedXp = (summary.xpEarned * i) / steps
            animatedGems = (summary.gemsEarned * i) / steps
        }
        animatedXp = summary.xpEarned
        animatedGems = summary.gemsEarned
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HoshiMascot(
                            mood = HoshiMood.CELEBRATING,
                            outfitId = equippedOutfit,
                            size = 200.dp,
                            modifier = Modifier.scale(heroScale),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (summary.isPerfect) "درس بی‌نقص! فوق‌العاده بود! 🌟" else "آفرین! درس کامل شد! 🎉",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = LocalHooshinaColors.current.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = summary.lessonTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                        Spacer(modifier = Modifier.height(22.dp))

                        val isDark = LocalHooshinaColors.current.isDark
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatPillCard(
                                label = "امتیاز XP",
                                value = "+${toPersianDigits(animatedXp)}",
                                color = if (isDark) XpGold else XpGoldDark,
                                icon = { Icon(Icons.Rounded.Star, contentDescription = null, tint = XpGold) },
                                modifier = Modifier.weight(1f),
                            )
                            StatPillCard(
                                label = "دقت پاسخ",
                                value = "${toPersianDigits(summary.accuracyPercent)}٪",
                                color = if (isDark) SuccessGreen else SuccessGreenDark,
                                icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen) },
                                modifier = Modifier.weight(1f),
                            )
                            StatPillCard(
                                label = "زمان",
                                value = formatDurationPersian(summary.elapsedSeconds),
                                color = if (isDark) RobotCyanGlow else CyanAccentDark,
                                icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, tint = if (isDark) RobotCyanGlow else CyanAccent) },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = CyanAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "پاداش الماس: +${toPersianDigits(animatedGems)} الماس",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (summary.heartRestored) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "❤️ یک قلب جدید به حساب تو اضافه شد!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        if (summary.leveledUpTo != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = XpGold.copy(alpha = 0.22f),
                                border = BorderStroke(2.dp, XpGold),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark,
                                        modifier = Modifier.size(32.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "ارتقای سطح! 🎊",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark,
                                        )
                                        Text(
                                            text = "تبریک! به سطح ${toPersianDigits(summary.leveledUpTo)} هوش مصنوعی رسیدی!",
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }

                        if (summary.newlyUnlockedAchievements.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "نشان‌های جدید بازشده 🏅",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                summary.newlyUnlockedAchievements.forEach { badge ->
                                    Text("• $badge", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    ChunkyButton(
                        onClick = onContinue,
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "lesson_complete_continue_button",
                    ) {
                        Text("ادامه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        ConfettiOverlay()
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    color: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    HooshinaCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            icon()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LocalHooshinaColors.current.mutedText,
            )
        }
    }
}
