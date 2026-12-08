package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CurriculumRepository
import com.example.ui.components.NeuralNetworkBackground
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnPathScreen
import com.example.ui.screens.LessonCompleteScreen
import com.example.ui.screens.LessonRunnerScreen
import com.example.ui.screens.NoHeartsDialog
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlacementTestScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UnitGuidebookScreen
import com.example.ui.theme.HooshinaTheme
import com.example.ui.theme.LocalHooshinaColors
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HooshinaViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HooshinaViewModel = viewModel()
            HooshinaApp(viewModel = viewModel)
        }
    }
}

@Composable
fun HooshinaApp(viewModel: HooshinaViewModel) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val showNoHeartsModal by viewModel.showNoHeartsModal.collectAsStateWithLifecycle()
    val practiceExercises by viewModel.practiceExercises.collectAsStateWithLifecycle()

    HooshinaTheme(darkTheme = userState.settings.darkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    when {
                        targetState is AppScreen.LessonComplete -> {
                            (scaleIn(
                                initialScale = 0.92f,
                                animationSpec = spring(dampingRatio = 0.74f, stiffness = 340f),
                            ) + fadeIn(tween(260))) togetherWith fadeOut(tween(180))
                        }
                        targetState == AppScreen.MainTabs && initialState != AppScreen.Splash -> {
                            (slideInHorizontally(tween(260)) { it / 5 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(180)))
                        }
                        else -> {
                            (slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 400f),
                            ) { -it / 5 } + fadeIn(tween(240))) togetherWith
                                (slideOutHorizontally(tween(180)) { it / 6 } + fadeOut(tween(180)))
                        }
                    }
                },
                label = "root_screen_transition",
            ) { currentScreen ->
                when (currentScreen) {
                    AppScreen.Splash -> {
                        SplashScreen(onFinished = { viewModel.finishSplash() })
                    }

                    AppScreen.Onboarding -> {
                        OnboardingScreen(
                            onComplete = { name, level, reason, dailyGoal, takePlacement ->
                                viewModel.completeOnboarding(
                                    name = name,
                                    knowledgeLevel = level,
                                    learningReason = reason,
                                    dailyGoalXp = dailyGoal,
                                    takePlacementTest = takePlacement,
                                )
                            }
                        )
                    }

                    AppScreen.PlacementTest -> {
                        PlacementTestScreen(
                            onFinish = { correctCount -> viewModel.finishPlacementTest(correctCount) },
                            onSkipAll = { viewModel.finishPlacementTest(0) },
                        )
                    }

                    is AppScreen.LessonRunner -> {
                        LessonRunnerScreen(
                            lessonId = currentScreen.lessonId,
                            isPractice = currentScreen.isPractice,
                            userState = userState,
                            practiceExercises = practiceExercises,
                            onAnswerRecorded = { ex, ok, delta ->
                                viewModel.recordAnswerInLesson(currentScreen.lessonId, ex, ok, delta)
                            },
                            onPracticeAnswer = { ex, ok ->
                                viewModel.recordPracticeAnswer(ex, ok)
                            },
                            onAdvanceLesson = { viewModel.advanceLessonQueueOrFinish() },
                            onFinishPractice = { correct, total, elapsed ->
                                viewModel.finishPracticeSession(correct, total, elapsed)
                            },
                            onAbort = { viewModel.abortLesson(clearProgress = false) },
                        )
                    }

                    is AppScreen.LessonComplete -> {
                        LessonCompleteScreen(
                            summary = currentScreen.summary,
                            equippedOutfit = userState.equippedOutfit,
                            onContinue = { viewModel.navigateBackToMain() },
                        )
                    }

                    is AppScreen.UnitGuidebook -> {
                        val unit = CurriculumRepository.getUnit(currentScreen.unitId)
                            ?: CurriculumRepository.allUnits.first()
                        UnitGuidebookScreen(
                            unit = unit,
                            onBack = { viewModel.navigateBackToMain() },
                        )
                    }

                    AppScreen.Glossary -> {
                        GlossaryScreen(onBack = { viewModel.navigateBackToMain() })
                    }

                    AppScreen.Settings -> {
                        SettingsScreen(
                            userState = userState,
                            onToggleDarkMode = { viewModel.setDarkMode(it) },
                            onToggleSound = { viewModel.setSoundEnabled(it) },
                            onChangeDailyGoal = { viewModel.setDailyGoal(it) },
                            onExportJson = { viewModel.exportProgressJson() },
                            onImportJson = { viewModel.importProgressJson(it) },
                            onResetProgress = { viewModel.resetAllProgress() },
                            onBack = { viewModel.navigateBackToMain() },
                        )
                    }

                    AppScreen.MainTabs -> {
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                HooshinaBottomBar(
                                    selectedTab = selectedTab,
                                    onSelectTab = { viewModel.selectTab(it) },
                                )
                            },
                        ) { innerPadding: PaddingValues ->
                            NeuralNetworkBackground(
                                modifier = Modifier.padding(innerPadding),
                            ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = {
                                        val dir = if (targetState.ordinal >= initialState.ordinal) -1 else 1
                                        (slideInHorizontally(tween(210)) { dir * (it / 8) } + fadeIn(tween(200))) togetherWith
                                            (slideOutHorizontally(tween(170)) { -dir * (it / 10) } + fadeOut(tween(150)))
                                    },
                                    label = "main_tab_transition",
                                ) { tab ->
                                    when (tab) {
                                        MainTab.HOME -> {
                                            val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
                                            LearnPathScreen(
                                                userState = userState,
                                                nowEpochMs = nowEpochMs,
                                                isUnitUnlocked = { unit -> viewModel.isUnitUnlocked(unit, userState) },
                                                isLessonUnlocked = { lesson -> viewModel.isLessonUnlocked(lesson, userState) },
                                                onStartLesson = { lessonId -> viewModel.startOrResumeLesson(lessonId) },
                                                onOpenChest = { unitId -> viewModel.openTreasureChest(unitId) },
                                                onOpenGuidebook = { unitId -> viewModel.openGuidebook(unitId) },
                                                onOpenGlossary = { viewModel.openGlossary() },
                                                onToggleDarkMode = { viewModel.setDarkMode(!userState.settings.darkMode) },
                                            )
                                        }

                                        MainTab.PRACTICE -> PracticeScreen(
                                            userState = userState,
                                            onStartPractice = { viewModel.startPracticeSession() },
                                        )

                                        MainTab.LEADERBOARD -> {
                                            val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
                                            LeaderboardScreen(
                                                userState = userState,
                                                entries = viewModel.computeLeaderboard(),
                                                nowEpochMs = nowEpochMs,
                                            )
                                        }

                                        MainTab.QUESTS -> QuestsScreen(
                                            userState = userState,
                                            onClaimReward = { questId -> viewModel.claimQuestReward(questId) },
                                        )

                                        MainTab.SHOP -> {
                                            val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
                                            ShopScreen(
                                                userState = userState,
                                                nowEpochMs = nowEpochMs,
                                                onBuyItem = { itemId -> viewModel.buyShopItem(itemId) },
                                            )
                                        }

                                        MainTab.PROFILE -> {
                                            val lvl = viewModel.levelForXp(userState.totalXp)
                                            val range = viewModel.xpRangeForLevel(lvl)
                                            ProfileScreen(
                                                userState = userState,
                                                level = lvl,
                                                xpRange = range,
                                                achievementProgress = { id -> viewModel.achievementProgress(userState, id) },
                                                onUpdateProfile = { name, avatar -> viewModel.updateProfileInfo(name, avatar) },
                                                onOpenGlossary = { viewModel.openGlossary() },
                                                onOpenSettings = { viewModel.openSettings() },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Notification Banner
            AnimatedVisibility(
                visible = bannerMessage != null,
                enter = slideInVertically(spring(dampingRatio = 0.72f, stiffness = 420f)) { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, LocalHooshinaColors.current.primary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = bannerMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { viewModel.dismissBanner() },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن پیام")
                        }
                    }
                }
            }

            if (showNoHeartsModal) {
                val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
                NoHeartsDialog(
                    nextRefillMs = userState.nextHeartRefillEpochMs,
                    nowEpochMs = nowEpochMs,
                    gems = userState.gems,
                    onGoPractice = {
                        viewModel.dismissNoHeartsModal()
                        viewModel.startPracticeSession()
                    },
                    onBuyRefill = { viewModel.buyHeartRefillQuick() },
                    onDismiss = { viewModel.dismissNoHeartsModal() },
                )
            }
        }
    }
}

@Composable
private fun HooshinaBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    NavigationBar(
        windowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
    ) {
        MainTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val iconScale by animateFloatAsState(
                targetValue = if (selected) 1.16f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 520f),
                label = "tab_icon_scale",
            )
            val icon = when (tab) {
                MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                MainTab.PRACTICE -> if (selected) Icons.Rounded.FitnessCenter else Icons.Outlined.FitnessCenter
                MainTab.LEADERBOARD -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
                MainTab.QUESTS -> if (selected) Icons.Rounded.Flag else Icons.Outlined.Flag
                MainTab.SHOP -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
                MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.titleFa,
                        modifier = Modifier.size(22.dp).scale(iconScale),
                    )
                },
                label = {
                    Text(
                        text = tab.titleFa,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LocalHooshinaColors.current.primary,
                    selectedTextColor = LocalHooshinaColors.current.primary,
                    indicatorColor = LocalHooshinaColors.current.primarySoft,
                ),
            )
        }
    }
}
