package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.ui.graphics.Brush
import com.example.R
import com.example.audio.SoundEngine
import com.example.data.CurriculumRepository
import com.example.model.CurriculumUnit
import com.example.model.Lesson
import com.example.model.UserState
import com.example.ui.components.AnimatedFlameIcon
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyOptionButton
import com.example.ui.components.DailyXpRing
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
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.LogoViolet
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.XpGold
import com.example.ui.theme.XpGoldDark
import com.example.util.formatCountdownPersian
import com.example.util.todayDateKey
import com.example.util.toPersianDigits

@Composable
fun LearnPathScreen(
    userState: UserState,
    nowEpochMs: Long,
    isUnitUnlocked: (CurriculumUnit) -> Boolean,
    isLessonUnlocked: (Lesson) -> Boolean,
    onStartLesson: (String) -> Unit,
    onOpenChest: (Int) -> Unit,
    onOpenGuidebook: (Int) -> Unit,
    onOpenGlossary: () -> Unit,
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val units = CurriculumRepository.allUnits
    val todayKey = todayDateKey(nowEpochMs)
    val todayXp = userState.dailyXpHistory[todayKey] ?: 0
    val currentUnit = CurriculumRepository.getUnit(userState.currentUnitId) ?: units.first()
    val doubleXpActive = userState.doubleXpUntilEpochMs > nowEpochMs

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Top Gamification Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, LocalHooshinaColors.current.cardBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Brand Robot Logo + Name + Current Unit (right side in RTL)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_fg),
                            contentDescription = "لوگوی هوشینا",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6DCC16))
                                .border(1.5.dp, LocalHooshinaColors.current.primary, CircleShape),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "هوشینا",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LocalHooshinaColors.current.primary,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = LocalHooshinaColors.current.primarySoft,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "فصل ${toPersianDigits(currentUnit.id)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalHooshinaColors.current.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }

                    // Streak, Gems, Hearts, Theme Toggle, Glossary
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        // Streak pill
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedFlameIcon(isActive = userState.streakCount > 0, size = 20.dp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = toPersianDigits(userState.streakCount),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (userState.streakCount > 0) StreakOrange else LocalHooshinaColors.current.mutedText,
                            )
                        }

                        // Gems pill
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Diamond,
                                contentDescription = "الماس‌ها",
                                tint = CyanAccent,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = toPersianDigits(userState.gems),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccentDark,
                            )
                        }

                        // Hearts pill
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "قلب‌ها",
                                tint = ErrorRed,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = toPersianDigits(userState.hearts),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = ErrorRed,
                            )
                        }

                        // Quick Black / White theme switcher
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("quick_theme_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (userState.settings.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (userState.settings.darkMode) "تغییر به تم سفید" else "تغییر به تم سیاه",
                                tint = if (userState.settings.darkMode) XpGold else DarkRoyalBlue,
                            )
                        }

                        // Glossary shortcut
                        IconButton(
                            onClick = onOpenGlossary,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("open_glossary_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "واژه‌نامه هوش مصنوعی",
                                tint = LocalHooshinaColors.current.primary,
                            )
                        }
                    }
                }

                // Active timers row (heart refill or 2x XP)
                if (userState.hearts < 5 && userState.nextHeartRefillEpochMs > nowEpochMs || doubleXpActive) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (userState.hearts < 5 && userState.nextHeartRefillEpochMs > nowEpochMs) {
                            val left = formatCountdownPersian(userState.nextHeartRefillEpochMs - nowEpochMs)
                            Text(
                                text = "❤️ قلب بعدی تا $left",
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorRed,
                            )
                        }
                        if (doubleXpActive) {
                            val left = formatCountdownPersian(userState.doubleXpUntilEpochMs - nowEpochMs)
                            Surface(
                                color = XpGold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = XpGoldDark, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "امتیاز ۲× فعال ($left)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = XpGoldDark,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Winding Curriculum Path
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hero Companion & Daily XP Goal Card
            item {
                HooshinaCard(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        HoshiMascot(
                            mood = if (todayXp >= userState.settings.dailyGoalXp) HoshiMood.CELEBRATING else HoshiMood.HAPPY,
                            outfitId = userState.equippedOutfit,
                            size = 80.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        HoshiSpeechBubble(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سلام ${userState.profile.name}! 👋",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (todayXp >= userState.settings.dailyGoalXp) {
                                    "هدف امروزت رو کامل کردی! فوق‌العاده‌ای 🎉"
                                } else {
                                    "هدف امروز: ${toPersianDigits(todayXp)} از ${toPersianDigits(userState.settings.dailyGoalXp)} XP"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalHooshinaColors.current.mutedText,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        DailyXpRing(
                            todayXp = todayXp,
                            goalXp = userState.settings.dailyGoalXp,
                            size = 54.dp,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Resume Mid-Lesson Card if activeLessonSession exists
            val resumeSession = userState.activeLessonSession
            if (resumeSession != null) {
                val resumeLesson = CurriculumRepository.getLesson(resumeSession.lessonId)
                if (resumeLesson != null) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = LocalHooshinaColors.current.primarySoft,
                            border = BorderStroke(2.dp, LocalHooshinaColors.current.primary),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "درس نیمه‌تمام داری!",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LocalHooshinaColors.current.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${resumeLesson.title} (سوال ${toPersianDigits(resumeSession.currentQueueIndex + 1)} از ${toPersianDigits(resumeSession.queueExerciseIds.size)})",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                ChunkyButton(
                                    onClick = { onStartLesson(resumeLesson.id) },
                                    brush = DarkBlueButtonBrush,
                                    shadowColor = DarkRoyalBlueDeep,
                                    height = 42.dp,
                                    testTag = "resume_lesson_button",
                                ) {
                                    Text("ادامه درس", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // 8 Units with Winding Lesson Nodes
            items(units, key = { it.id }) { unit ->
                val unitUnlocked = isUnitUnlocked(unit)
                UnitSectionBlock(
                    unit = unit,
                    unitUnlocked = unitUnlocked,
                    userState = userState,
                    isLessonUnlocked = isLessonUnlocked,
                    onStartLesson = onStartLesson,
                    onOpenChest = onOpenChest,
                    onOpenGuidebook = onOpenGuidebook,
                )
                Spacer(modifier = Modifier.height(22.dp))
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun UnitSectionBlock(
    unit: CurriculumUnit,
    unitUnlocked: Boolean,
    userState: UserState,
    isLessonUnlocked: (Lesson) -> Boolean,
    onStartLesson: (String) -> Unit,
    onOpenChest: (Int) -> Unit,
    onOpenGuidebook: (Int) -> Unit,
) {
    val unitColor = Color(unit.colorHex)
    val unitAccentColor = Color(unit.accentHex)
    val completedInUnit = unit.lessons.count { it.id in userState.completedLessonIds }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Colored Unit Banner blending joyful unit colors with Dark Royal Blue
        val bannerModifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .then(
                if (unitUnlocked) {
                    Modifier.background(
                        Brush.horizontalGradient(
                            colors = listOf(unitColor, unitColor.copy(alpha = 0.9f), DarkRoyalBlue)
                        )
                    )
                } else {
                    Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                }
            )
        Box(modifier = bannerModifier) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "فصل ${toPersianDigits(unit.id)}: ${unit.title}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unitUnlocked) Color.White else LocalHooshinaColors.current.mutedText,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = unit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (unitUnlocked) Color.White.copy(alpha = 0.92f) else LocalHooshinaColors.current.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${toPersianDigits(completedInUnit)} از ${toPersianDigits(unit.lessons.size)} درس کامل شده",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unitUnlocked) Color.White.copy(alpha = 0.88f) else LocalHooshinaColors.current.mutedText,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                ChunkyOptionButton(
                    onClick = { onOpenGuidebook(unit.id) },
                    fillMaxWidth = false,
                    minHeight = 52.dp,
                    containerColor = if (unitUnlocked) DarkRoyalBlue else MaterialTheme.colorScheme.surface,
                    borderColor = if (unitUnlocked) Color.White.copy(alpha = 0.45f) else LocalHooshinaColors.current.cardBorder,
                    lipColor = if (unitUnlocked) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                    cornerRadius = 14.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    testTag = "guidebook_u${unit.id}",
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "راهنمای فصل ${toPersianDigits(unit.id)}",
                            tint = if (unitUnlocked) Color.White else LocalHooshinaColors.current.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "راهنما",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unitUnlocked) Color.White else LocalHooshinaColors.current.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Winding Path Nodes: Lessons 1..4 -> Node 5 Treasure Chest -> Node 6 Lesson 5 Unit Test Trophy
        val offsets = listOf(0.dp, (-46).dp, (-68).dp, (-34).dp, 34.dp, 0.dp)
        val lessons1To4 = unit.lessons.take(4)
        val unitTestLesson = unit.lessons.last()
        var containerCoords by remember(unit.id) { mutableStateOf<LayoutCoordinates?>(null) }
        val nodeCenters = remember(unit.id) { mutableStateListOf<Offset?>(null, null, null, null, null, null) }
        val completedPathColor = if (LocalHooshinaColors.current.isDark) unitAccentColor.copy(alpha = 0.65f) else unitColor.copy(alpha = 0.55f)
        val lockedPathColor = LocalHooshinaColors.current.cardBorder.copy(alpha = 0.75f)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { containerCoords = it }
                .drawBehind {
                    val strokeW = 7.dp.toPx()
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14.dp.toPx(), 10.dp.toPx()), 0f)
                    for (i in 0 until 5) {
                        val p1 = nodeCenters[i]
                        val p2 = nodeCenters[i + 1]
                        if (p1 != null && p2 != null) {
                            val midY = (p1.y + p2.y) / 2f
                            val curve = Path().apply {
                                moveTo(p1.x, p1.y)
                                cubicTo(p1.x, midY, p2.x, midY, p2.x, p2.y)
                            }
                            val segDone = when {
                                i < 4 -> lessons1To4[i].id in userState.completedLessonIds
                                else -> unit.id in userState.claimedChestUnitIds || (lessons1To4.last().id in userState.completedLessonIds)
                            }
                            drawPath(
                                path = curve,
                                color = if (segDone) completedPathColor else lockedPathColor,
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round,
                                    pathEffect = if (segDone) null else dashEffect,
                                ),
                            )
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            lessons1To4.forEachIndexed { idx, lesson ->
                val xOff = offsets[idx]
                val completed = lesson.id in userState.completedLessonIds
                val unlocked = isLessonUnlocked(lesson)
                val isCurrent = lesson.id == userState.currentLessonId && !completed

                PathLessonNode(
                    title = lesson.title,
                    nodeNumber = lesson.lessonNumber,
                    isCompleted = completed,
                    isUnlocked = unlocked,
                    isCurrent = isCurrent,
                    isTrophy = false,
                    unitColor = unitColor,
                    unitAccentColor = unitAccentColor,
                    xOffset = xOff,
                    onCircleCoords = { coords ->
                        val parent = containerCoords ?: return@PathLessonNode
                        if (parent.isAttached && coords.isAttached) {
                            val localCenter = parent.localPositionOf(
                                coords,
                                Offset(coords.size.width / 2f, coords.size.height / 2f),
                            )
                            if (nodeCenters[idx] != localCenter) nodeCenters[idx] = localCenter
                        }
                    },
                    onClick = { if (unlocked) onStartLesson(lesson.id) },
                    testTag = "lesson_node_${lesson.id}",
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Every 5th node in a unit is a Treasure Chest!
            val lesson4Done = lessons1To4.last().id in userState.completedLessonIds
            val chestClaimed = unit.id in userState.claimedChestUnitIds
            PathChestNode(
                unitId = unit.id,
                isUnlocked = lesson4Done,
                isClaimed = chestClaimed,
                xOffset = offsets[4],
                onCircleCoords = { coords ->
                    val parent = containerCoords ?: return@PathChestNode
                    if (parent.isAttached && coords.isAttached) {
                        val localCenter = parent.localPositionOf(
                            coords,
                            Offset(coords.size.width / 2f, coords.size.height / 2f),
                        )
                        if (nodeCenters[4] != localCenter) nodeCenters[4] = localCenter
                    }
                },
                onClick = { if (lesson4Done && !chestClaimed) onOpenChest(unit.id) },
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Unit ends with Trophy Unit Test node
            val testCompleted = unitTestLesson.id in userState.completedLessonIds
            val testUnlocked = isLessonUnlocked(unitTestLesson)
            val testCurrent = unitTestLesson.id == userState.currentLessonId && !testCompleted
            PathLessonNode(
                title = unitTestLesson.title,
                nodeNumber = unitTestLesson.lessonNumber,
                isCompleted = testCompleted,
                isUnlocked = testUnlocked,
                isCurrent = testCurrent,
                isTrophy = true,
                unitColor = unitColor,
                unitAccentColor = unitAccentColor,
                xOffset = offsets[5],
                onCircleCoords = { coords ->
                    val parent = containerCoords ?: return@PathLessonNode
                    if (parent.isAttached && coords.isAttached) {
                        val localCenter = parent.localPositionOf(
                            coords,
                            Offset(coords.size.width / 2f, coords.size.height / 2f),
                        )
                        if (nodeCenters[5] != localCenter) nodeCenters[5] = localCenter
                    }
                },
                onClick = { if (testUnlocked) onStartLesson(unitTestLesson.id) },
                testTag = "lesson_node_${unitTestLesson.id}",
            )
        }
    }
}

@Composable
private fun PathLessonNode(
    title: String,
    nodeNumber: Int,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isTrophy: Boolean,
    unitColor: Color,
    unitAccentColor: Color,
    xOffset: androidx.compose.ui.unit.Dp,
    onCircleCoords: (LayoutCoordinates) -> Unit,
    onClick: () -> Unit,
    testTag: String,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "node_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isCurrent) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val tooltipBobY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isCurrent) -5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tooltip_bob",
    )

    val nodeBg = when {
        isCompleted -> XpGold
        isCurrent -> unitColor
        isUnlocked -> unitColor.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val nodeLip = when {
        isCompleted -> XpGoldDark
        isUnlocked -> DarkRoyalBlueDeep
        else -> LocalHooshinaColors.current.cardBorder
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.offset(x = xOffset),
    ) {
        if (isCurrent) {
            val bubbleTint = if (LocalHooshinaColors.current.isDark) unitAccentColor else unitColor
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, bubbleTint),
                shadowElevation = 5.dp,
                modifier = Modifier.graphicsLayer { translationY = tooltipBobY.dp.toPx() },
            ) {
                Text(
                    text = "شروع ✨",
                    style = MaterialTheme.typography.labelLarge,
                    color = bubbleTint,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressOffset by animateDpAsState(
            targetValue = if (isPressed && isUnlocked) 5.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
            label = "node_press",
        )

        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(pulseScale)
                .onGloballyPositioned { coords -> onCircleCoords(coords) }
                .testTag(testTag)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = isUnlocked,
                ) {
                    SoundEngine.playTap()
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            // Outer halo ring for current node
            if (isCurrent) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = unitColor.copy(alpha = 0.28f),
                        radius = size.minDimension / 2f,
                    )
                }
            }
            // 3D lip circle
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(nodeLip),
            )
            // Glossy face circle
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .graphicsLayer { translationY = pressOffset.toPx() }
                    .clip(CircleShape)
                    .background(nodeBg),
                contentAlignment = Alignment.Center,
            ) {
                if (isUnlocked) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawOval(
                            color = Color.White.copy(alpha = 0.24f),
                            topLeft = Offset(size.width * 0.22f, size.height * 0.08f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.22f),
                        )
                    }
                }
                val iconTint = when {
                    isCompleted -> Color(0xFF422006)
                    isUnlocked -> Color.White
                    else -> LocalHooshinaColors.current.mutedText
                }
                val icon = when {
                    !isUnlocked -> Icons.Rounded.Lock
                    isTrophy -> Icons.Rounded.EmojiEvents
                    isCompleted -> Icons.Rounded.Check
                    isCurrent -> Icons.Rounded.PlayArrow
                    else -> Icons.Rounded.Star
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "$title — درس ${toPersianDigits(nodeNumber)}",
                    tint = iconTint,
                    modifier = Modifier.size(32.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = if (isUnlocked) MaterialTheme.colorScheme.onBackground else LocalHooshinaColors.current.mutedText,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 160.dp),
        )
    }
}

@Composable
private fun PathChestNode(
    unitId: Int,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    xOffset: androidx.compose.ui.unit.Dp,
    onCircleCoords: (LayoutCoordinates) -> Unit,
    onClick: () -> Unit,
) {
    val bg = when {
        isClaimed -> SuccessGreen
        isUnlocked -> CyanAccent
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val lip = when {
        isClaimed -> SuccessGreenDark
        isUnlocked -> CyanAccentDark
        else -> LocalHooshinaColors.current.cardBorder
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.offset(x = xOffset),
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressOffset by animateDpAsState(
            targetValue = if (isPressed && isUnlocked && !isClaimed) 5.dp else 0.dp,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
            label = "chest_press",
        )
        Box(
            modifier = Modifier
                .size(68.dp)
                .onGloballyPositioned { coords -> onCircleCoords(coords) }
                .testTag("chest_node_$unitId")
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = isUnlocked && !isClaimed,
                ) { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(y = 5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(lip),
            )
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .graphicsLayer { translationY = pressOffset.toPx() }
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isClaimed) Icons.Rounded.Check else Icons.Rounded.CardGiftcard,
                    contentDescription = "صندوقچه گنج فصل ${toPersianDigits(unitId)}",
                    tint = if (isUnlocked) Color.White else LocalHooshinaColors.current.mutedText,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isClaimed) "گنج دریافت شد ✓" else "صندوقچه گنج (+۲۵ 💎)",
            style = MaterialTheme.typography.labelSmall,
            color = if (isUnlocked && !isClaimed) {
                if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccentDark
            } else {
                LocalHooshinaColors.current.mutedText
            },
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun UnitGuidebookScreen(
    unit: CurriculumUnit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    NeuralNetworkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(unit.colorHex), DarkRoyalBlue)
                        )
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "راهنمای فصل ${toPersianDigits(unit.id)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HoshiMascot(mood = HoshiMood.HAPPY, size = 68.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    HoshiSpeechBubble(modifier = Modifier.weight(1f)) {
                        Text(
                            text = unit.guidebookSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                unit.guidebookSections.forEach { sec ->
                    HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = sec.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (LocalHooshinaColors.current.isDark) Color(unit.accentHex) else Color(unit.colorHex),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = sec.body,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = LocalHooshinaColors.current.primarySoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "مثال: ${sec.example}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                ChunkyButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("متوجه شدم، برگرد به مسیر", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun NoHeartsDialog(
    nextRefillMs: Long,
    nowEpochMs: Long,
    gems: Int,
    onGoPractice: () -> Unit,
    onBuyRefill: () -> Unit,
    onDismiss: () -> Unit,
) {
    val countdown = if (nextRefillMs > nowEpochMs) formatCountdownPersian(nextRefillMs - nowEpochMs) else "۳۰:۰۰"
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { HoshiMascot(mood = HoshiMood.SAD, size = 76.dp) },
        title = {
            Text(
                text = "قلب‌هات تموم شد! 💔",
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "برای شروع درس جدید حداقل به ۱ قلب نیاز داری. قلب بعدی تا $countdown دیگر آماده می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                ChunkyButton(
                    onClick = onGoPractice,
                    brush = DarkBlueButtonBrush,
                    shadowColor = DarkRoyalBlueDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("تمرین رایگان برای گرفتن قلب ❤️")
                }
                Spacer(modifier = Modifier.height(10.dp))
                ChunkyButton(
                    onClick = onBuyRefill,
                    enabled = gems >= 25,
                    containerColor = LogoViolet,
                    shadowColor = DarkRoyalBlueDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("پر کردن ۵ قلب (${toPersianDigits(25)} 💎)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بعداً")
            }
        },
    )
}
