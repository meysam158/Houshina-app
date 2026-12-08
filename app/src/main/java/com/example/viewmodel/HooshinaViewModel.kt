package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.CurriculumRepository
import com.example.data.UserStorage
import com.example.model.ActiveLessonSession
import com.example.model.BotPlayer
import com.example.model.CurriculumUnit
import com.example.model.Exercise
import com.example.model.Lesson
import com.example.model.MistakeRecord
import com.example.model.UserProfile
import com.example.model.UserState
import com.example.util.todayDateKey
import com.example.util.toPersianDigits
import com.example.util.yesterdayDateKey
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Onboarding : AppScreen
    data object PlacementTest : AppScreen
    data object MainTabs : AppScreen
    data class LessonRunner(val lessonId: String, val isPractice: Boolean = false) : AppScreen
    data class LessonComplete(val summary: LessonCompleteSummary) : AppScreen
    data class UnitGuidebook(val unitId: Int) : AppScreen
    data object Glossary : AppScreen
    data object Settings : AppScreen
}

enum class MainTab(val titleFa: String) {
    HOME("خانه"),
    PRACTICE("تمرین"),
    LEADERBOARD("رتبه‌بندی"),
    QUESTS("مأموریت‌ها"),
    SHOP("فروشگاه"),
    PROFILE("پروفایل"),
}

data class LessonCompleteSummary(
    val lessonTitle: String,
    val isPractice: Boolean,
    val xpEarned: Int,
    val gemsEarned: Int,
    val accuracyPercent: Int,
    val elapsedSeconds: Int,
    val isPerfect: Boolean,
    val leveledUpFrom: Int?,
    val leveledUpTo: Int?,
    val newlyUnlockedAchievements: List<String>,
    val heartRestored: Boolean = false,
)

data class LeaderboardEntry(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val xp: Int,
    val isCurrentUser: Boolean,
    val rank: Int,
)

class HooshinaViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val MAX_HEARTS = 5
        const val HEART_REFILL_MS = 30 * 60 * 1000L // 30 minutes
        const val DOUBLE_XP_DURATION_MS = 15 * 60 * 1000L // 15 minutes
        const val WEEK_MS = 7L * 24L * 60L * 60L * 1000L
    }

    private val storage = UserStorage(application)

    private val _userState = MutableStateFlow(storage.load())
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _showNoHeartsModal = MutableStateFlow(false)
    val showNoHeartsModal: StateFlow<Boolean> = _showNoHeartsModal.asStateFlow()

    private val _nowEpochMs = MutableStateFlow(System.currentTimeMillis())
    val nowEpochMs: StateFlow<Long> = _nowEpochMs.asStateFlow()

    // Practice session exercises (not persisted to activeLessonSession since practice is quick & heart-free)
    private val _practiceExercises = MutableStateFlow<List<Exercise>>(emptyList())
    val practiceExercises: StateFlow<List<Exercise>> = _practiceExercises.asStateFlow()

    init {
        refreshTimeDependentState(isInitialLaunch = true)
        SoundEngine.init(application)
        SoundEngine.isEnabled = _userState.value.settings.soundEnabled
        startClockTicker()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowEpochMs.value = System.currentTimeMillis()
                refreshTimeDependentState(isInitialLaunch = false)
            }
        }
    }

    fun finishSplash() {
        val state = _userState.value
        _screen.value = if (state.onboardingCompleted) AppScreen.MainTabs else AppScreen.Onboarding
    }

    fun selectTab(tab: MainTab) {
        SoundEngine.playTap()
        _selectedTab.value = tab
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    fun dismissNoHeartsModal() {
        _showNoHeartsModal.value = false
    }

    fun openGuidebook(unitId: Int) {
        SoundEngine.playTap()
        _screen.value = AppScreen.UnitGuidebook(unitId)
    }

    fun openGlossary() {
        SoundEngine.playTap()
        _screen.value = AppScreen.Glossary
    }

    fun openSettings() {
        SoundEngine.playTap()
        _screen.value = AppScreen.Settings
    }

    fun navigateBackToMain() {
        SoundEngine.playTap()
        _screen.value = AppScreen.MainTabs
    }

    // ==================== TIME, STREAK, HEARTS, QUESTS & LEAGUE ====================

    private fun refreshTimeDependentState(isInitialLaunch: Boolean) {
        val now = System.currentTimeMillis()
        var current = _userState.value
        var changed = false

        // 1. Heart refills (1 heart every 30 minutes)
        if (current.hearts < MAX_HEARTS) {
            if (current.nextHeartRefillEpochMs <= 0L) {
                current = current.copy(nextHeartRefillEpochMs = now + HEART_REFILL_MS)
                changed = true
            } else if (now >= current.nextHeartRefillEpochMs) {
                val overdue = now - current.nextHeartRefillEpochMs
                val gained = 1 + (overdue / HEART_REFILL_MS).toInt()
                val newHearts = (current.hearts + gained).coerceAtMost(MAX_HEARTS)
                val newRefill = if (newHearts >= MAX_HEARTS) {
                    0L
                } else {
                    val remainder = overdue % HEART_REFILL_MS
                    now + (HEART_REFILL_MS - remainder)
                }
                current = current.copy(hearts = newHearts, nextHeartRefillEpochMs = newRefill)
                changed = true
            }
        } else if (current.nextHeartRefillEpochMs != 0L) {
            current = current.copy(nextHeartRefillEpochMs = 0L)
            changed = true
        }

        // 2. Daily quests reset on new calendar date
        val today = todayDateKey(now)
        if (current.questsDateKey != today) {
            current = current.copy(
                questsDateKey = today,
                dailyQuests = CurriculumRepository.generateDailyQuests(),
            )
            changed = true
        }

        // 3. Streak check on launch/date change
        if (current.streakCount > 0 && current.lastActiveDateKey.isNotEmpty()) {
            val yesterday = yesterdayDateKey(now)
            if (current.lastActiveDateKey != today && current.lastActiveDateKey != yesterday) {
                val twoDaysAgo = com.example.util.offsetDateKey(-2, now)
                if (current.lastActiveDateKey == twoDaysAgo && current.streakFreezes > 0) {
                    current = current.copy(
                        streakFreezes = current.streakFreezes - 1,
                        lastActiveDateKey = yesterday,
                    )
                    if (isInitialLaunch) {
                        _bannerMessage.value =
                            "محافظ استریک شعله ${toPersianDigits(current.streakCount)} روزه تو را حفظ کرد! 🧊🔥"
                    }
                    changed = true
                } else {
                    current = current.copy(streakCount = 0)
                    changed = true
                }
            }
        }

        // 4. League bots realistic hourly growth & weekly promotion
        val league = current.league
        val elapsedHours = ((now - league.lastBotTickEpochMs) / (60L * 60L * 1000L)).toInt()
        if (elapsedHours > 0) {
            val cappedHours = elapsedHours.coerceAtMost(48)
            val updatedBots = league.bots.mapIndexed { idx, bot ->
                val jitter = if ((idx + cappedHours) % 3 == 0) 1 else 0
                bot.copy(xp = bot.xp + (bot.growthPerHour + jitter) * cappedHours)
            }
            current = current.copy(
                league = league.copy(
                    bots = updatedBots,
                    lastBotTickEpochMs = now,
                )
            )
            changed = true
        }

        if (now - current.league.weekStartEpochMs >= WEEK_MS) {
            val ranking = computeLeaderboardFor(current)
            val userRank = ranking.firstOrNull { it.isCurrentUser }?.rank ?: 21
            val currentTier = current.league.tier
            val nextTier = if (userRank <= 5) {
                when (currentTier) {
                    "برنزی" -> "نقره‌ای"
                    "نقره‌ای" -> "طلایی"
                    "طلایی" -> "الماسی"
                    else -> "الماسی"
                }
            } else {
                currentTier
            }
            val promoGems = if (userRank <= 5) 35 else 10
            current = current.copy(
                gems = current.gems + promoGems,
                league = current.league.copy(
                    tier = nextTier,
                    weekStartEpochMs = now,
                    lastBotTickEpochMs = now,
                    bots = CurriculumRepository.initialBotsForTier(nextTier),
                ),
            )
            if (isInitialLaunch) {
                _bannerMessage.value = if (userRank <= 5) {
                    "تبریک! هفته پیش رتبه ${toPersianDigits(userRank)} شدی و به لیگ $nextTier صعود کردی! (+${toPersianDigits(promoGems)} الماس)"
                } else {
                    "هفته جدید لیگ $nextTier شروع شد! (+${toPersianDigits(promoGems)} الماس)"
                }
            }
            changed = true
        }

        if (changed) {
            updateAndSave { current }
        }
    }

    // ==================== ONBOARDING & PLACEMENT TEST ====================

    fun completeOnboarding(
        name: String,
        knowledgeLevel: String,
        learningReason: String,
        dailyGoalXp: Int,
        takePlacementTest: Boolean,
    ) {
        val cleanName = name.trim().ifEmpty { "یادگیرنده باهوش" }
        updateAndSave { state ->
            state.copy(
                onboardingCompleted = true,
                profile = state.profile.copy(
                    name = cleanName,
                    knowledgeLevel = knowledgeLevel,
                    learningReason = learningReason,
                    joinDateEpochMs = System.currentTimeMillis(),
                ),
                settings = state.settings.copy(dailyGoalXp = dailyGoalXp),
            )
        }
        if (takePlacementTest) {
            _screen.value = AppScreen.PlacementTest
        } else {
            _screen.value = AppScreen.MainTabs
        }
    }

    fun finishPlacementTest(correctCount: Int) {
        val unitsToSkip = when {
            correctCount >= 7 -> 3
            correctCount >= 5 -> 2
            correctCount >= 3 -> 1
            else -> 0
        }
        if (unitsToSkip > 0) {
            val skippedLessons = CurriculumRepository.allUnits
                .filter { it.id <= unitsToSkip }
                .flatMap { it.lessons }
                .map { it.id }
            val nextUnitId = unitsToSkip + 1
            val nextLessonId = "u${nextUnitId}_l1"
            val bonusXp = unitsToSkip * 40
            val bonusGems = unitsToSkip * 20
            updateAndSave { state ->
                state.copy(
                    completedLessonIds = (state.completedLessonIds + skippedLessons).distinct(),
                    currentUnitId = nextUnitId,
                    currentLessonId = nextLessonId,
                    totalXp = state.totalXp + bonusXp,
                    gems = state.gems + bonusGems,
                )
            }
            SoundEngine.playLevelUp()
            _bannerMessage.value =
                "عالی بود! با آزمون تعیین سطح ${toPersianDigits(unitsToSkip)} فصل اول برات باز شد و ${toPersianDigits(bonusGems)} الماس گرفتی!"
        } else {
            _bannerMessage.value = "شروع عالی! بیا از فصل اول با هم پایه رو محکم بسازیم."
        }
        _screen.value = AppScreen.MainTabs
    }

    // ==================== LESSON & EXERCISE ENGINE ====================

    fun startOrResumeLesson(lessonId: String, forceRestart: Boolean = false) {
        val state = _userState.value
        if (state.hearts <= 0) {
            SoundEngine.playWrong()
            _showNoHeartsModal.value = true
            return
        }
        val existing = state.activeLessonSession
        if (!forceRestart && existing != null && existing.lessonId == lessonId) {
            SoundEngine.playTap()
            _screen.value = AppScreen.LessonRunner(lessonId, isPractice = false)
            return
        }
        val lesson = CurriculumRepository.getLesson(lessonId) ?: return
        val shuffledIds = lesson.exercises.shuffled().map { it.id }
        val newSession = ActiveLessonSession(
            lessonId = lessonId,
            queueExerciseIds = shuffledIds,
            currentQueueIndex = 0,
            wrongExerciseIds = emptyList(),
            mistakesCount = 0,
            correctFirstTryCount = 0,
            elapsedSeconds = 0,
        )
        updateAndSave { it.copy(activeLessonSession = newSession) }
        SoundEngine.playTap()
        _screen.value = AppScreen.LessonRunner(lessonId, isPractice = false)
    }

    fun startPracticeSession() {
        val state = _userState.value
        val mistakeExercises = state.mistakesForReview
            .mapNotNull { CurriculumRepository.getExercise(it.exerciseId) }
        val completedPool = CurriculumRepository.allLessons
            .filter { it.id in state.completedLessonIds }
            .flatMap { it.exercises }
            .ifEmpty { CurriculumRepository.allUnits.first().lessons.first().exercises }
        val combined = (mistakeExercises + completedPool.shuffled())
            .distinctBy { it.id }
            .take(8)
        _practiceExercises.value = combined
        SoundEngine.playTap()
        _screen.value = AppScreen.LessonRunner("practice", isPractice = true)
    }

    fun recordAnswerInLesson(
        lessonId: String,
        exercise: Exercise,
        isCorrect: Boolean,
        elapsedDeltaSec: Int,
    ) {
        val nextStreak = if (isCorrect) _userState.value.currentCorrectStreak + 1 else 0
        if (isCorrect) SoundEngine.playCorrect(nextStreak) else SoundEngine.playWrong()

        updateAndSave { state ->
            val session = state.activeLessonSession
            val now = System.currentTimeMillis()

            // Update correct streak & quest
            val newStreak = if (isCorrect) state.currentCorrectStreak + 1 else 0
            val newMaxStreak = maxOf(state.maxCorrectStreak, newStreak)
            val updatedQuests = state.dailyQuests.map { q ->
                if (q.id == "q_streak_answers") {
                    q.copy(progress = maxOf(q.progress, newStreak).coerceAtMost(q.target))
                } else q
            }

            // Update mistakes list
            val updatedMistakes = if (isCorrect) {
                state.mistakesForReview.filterNot { it.exerciseId == exercise.id }
            } else {
                val existing = state.mistakesForReview.find { it.exerciseId == exercise.id }
                if (existing != null) {
                    state.mistakesForReview.map {
                        if (it.exerciseId == exercise.id) it.copy(wrongCount = it.wrongCount + 1, lastWrongEpochMs = now)
                        else it
                    }
                } else {
                    state.mistakesForReview + MistakeRecord(
                        exerciseId = exercise.id,
                        lessonId = lessonId,
                        wrongCount = 1,
                        lastWrongEpochMs = now,
                    )
                }
            }

            // Hearts update on wrong answer
            val newHearts = if (isCorrect) state.hearts else (state.hearts - 1).coerceAtLeast(0)
            val newRefill = when {
                newHearts >= MAX_HEARTS -> 0L
                state.nextHeartRefillEpochMs > 0L -> state.nextHeartRefillEpochMs
                else -> now + HEART_REFILL_MS
            }

            // Session update: re-ask wrong answers at the end of the lesson!
            val updatedSession = if (session != null && session.lessonId == lessonId) {
                val alreadyRequeued = exercise.id in session.wrongExerciseIds
                val newQueue = if (!isCorrect && !alreadyRequeued) {
                    session.queueExerciseIds + exercise.id
                } else {
                    session.queueExerciseIds
                }
                val newWrongIds = if (!isCorrect && !alreadyRequeued) {
                    session.wrongExerciseIds + exercise.id
                } else {
                    session.wrongExerciseIds
                }
                val isFirstAttempt = exercise.id !in session.wrongExerciseIds
                session.copy(
                    queueExerciseIds = newQueue,
                    wrongExerciseIds = newWrongIds,
                    mistakesCount = session.mistakesCount + if (isCorrect) 0 else 1,
                    correctFirstTryCount = session.correctFirstTryCount + if (isCorrect && isFirstAttempt) 1 else 0,
                    elapsedSeconds = session.elapsedSeconds + elapsedDeltaSec,
                )
            } else session

            state.copy(
                hearts = newHearts,
                nextHeartRefillEpochMs = newRefill,
                currentCorrectStreak = newStreak,
                maxCorrectStreak = newMaxStreak,
                totalCorrectAnswers = state.totalCorrectAnswers + if (isCorrect) 1 else 0,
                dailyQuests = updatedQuests,
                mistakesForReview = updatedMistakes,
                activeLessonSession = updatedSession,
            )
        }
    }

    fun recordPracticeAnswer(exercise: Exercise, isCorrect: Boolean) {
        val nextStreak = if (isCorrect) _userState.value.currentCorrectStreak + 1 else 0
        if (isCorrect) SoundEngine.playCorrect(nextStreak) else SoundEngine.playWrong()
        updateAndSave { state ->
            val updatedMistakes = if (isCorrect) {
                state.mistakesForReview.filterNot { it.exerciseId == exercise.id }
            } else state.mistakesForReview
            val newStreak = if (isCorrect) state.currentCorrectStreak + 1 else 0
            val updatedQuests = state.dailyQuests.map { q ->
                if (q.id == "q_streak_answers") {
                    q.copy(progress = maxOf(q.progress, newStreak).coerceAtMost(q.target))
                } else q
            }
            state.copy(
                mistakesForReview = updatedMistakes,
                currentCorrectStreak = newStreak,
                maxCorrectStreak = maxOf(state.maxCorrectStreak, newStreak),
                totalCorrectAnswers = state.totalCorrectAnswers + if (isCorrect) 1 else 0,
                dailyQuests = updatedQuests,
            )
        }
    }

    fun advanceLessonQueueOrFinish() {
        val state = _userState.value
        if (state.hearts <= 0) {
            updateAndSave { it.copy(activeLessonSession = null) }
            _showNoHeartsModal.value = true
            _screen.value = AppScreen.MainTabs
            return
        }
        val session = state.activeLessonSession ?: return
        val nextIndex = session.currentQueueIndex + 1
        if (nextIndex < session.queueExerciseIds.size) {
            updateAndSave {
                it.copy(activeLessonSession = session.copy(currentQueueIndex = nextIndex))
            }
        } else {
            finishLesson(session)
        }
    }

    fun abortLesson(clearProgress: Boolean = false) {
        SoundEngine.playTap()
        if (clearProgress) {
            updateAndSave { it.copy(activeLessonSession = null) }
        }
        _screen.value = AppScreen.MainTabs
    }

    private fun finishLesson(session: ActiveLessonSession) {
        val lesson = CurriculumRepository.getLesson(session.lessonId) ?: return
        val now = System.currentTimeMillis()
        val today = todayDateKey(now)
        val yesterday = yesterdayDateKey(now)
        val state = _userState.value

        val isPerfect = session.mistakesCount == 0
        val baseXp = if (lesson.isUnitTest) 15 else 10
        val perfectBonus = if (isPerfect) 5 else 0
        val multiplier = if (state.doubleXpUntilEpochMs > now) 2 else 1
        val earnedXp = (baseXp + perfectBonus) * multiplier
        val earnedGems = if (lesson.isUnitTest) 10 else 5

        val totalUnique = lesson.exercises.size.coerceAtLeast(1)
        val accuracy = ((session.correctFirstTryCount.toFloat() / totalUnique) * 100f)
            .toInt()
            .coerceIn(0, 100)

        val oldLevel = levelForXp(state.totalXp)
        val newTotalXp = state.totalXp + earnedXp
        val newLevel = levelForXp(newTotalXp)

        val newCompleted = (state.completedLessonIds + lesson.id).distinct()
        val nextLessonId = CurriculumRepository.getNextLessonId(newCompleted.toSet())
        val nextUnitId = CurriculumRepository.getUnitIdForLesson(nextLessonId)

        val newStreak = when (state.lastActiveDateKey) {
            today -> if (state.streakCount == 0) 1 else state.streakCount
            yesterday -> state.streakCount + 1
            else -> 1
        }
        val newBestStreak = maxOf(state.bestStreak, newStreak)

        val updatedDailyHistory = state.dailyXpHistory.toMutableMap().apply {
            this[today] = (this[today] ?: 0) + earnedXp
        }

        val updatedQuests = state.dailyQuests.map { q ->
            when (q.id) {
                "q_lessons" -> q.copy(progress = (q.progress + 1).coerceAtMost(q.target))
                "q_xp" -> q.copy(progress = (q.progress + earnedXp).coerceAtMost(q.target))
                else -> q
            }
        }

        val isUnit6 = lesson.unitId == 6
        val newPromptCount = if (isUnit6 && lesson.id !in state.completedLessonIds) {
            state.promptLessonsCompleted + 1
        } else {
            state.promptLessonsCompleted
        }

        var nextState = state.copy(
            completedLessonIds = newCompleted,
            currentLessonId = nextLessonId,
            currentUnitId = nextUnitId,
            totalXp = newTotalXp,
            dailyXpHistory = updatedDailyHistory,
            streakCount = newStreak,
            bestStreak = newBestStreak,
            lastActiveDateKey = today,
            gems = state.gems + earnedGems,
            perfectLessonsCount = state.perfectLessonsCount + if (isPerfect) 1 else 0,
            promptLessonsCompleted = newPromptCount,
            dailyQuests = updatedQuests,
            activeLessonSession = null,
        )

        val (evaluatedState, unlockedTitles) = evaluateAchievements(nextState)
        nextState = evaluatedState
        updateAndSave { nextState }

        if (newLevel > oldLevel) SoundEngine.playLevelUp() else SoundEngine.playLessonComplete()

        _screen.value = AppScreen.LessonComplete(
            LessonCompleteSummary(
                lessonTitle = lesson.title,
                isPractice = false,
                xpEarned = earnedXp,
                gemsEarned = earnedGems,
                accuracyPercent = accuracy,
                elapsedSeconds = session.elapsedSeconds.coerceAtLeast(15),
                isPerfect = isPerfect,
                leveledUpFrom = if (newLevel > oldLevel) oldLevel else null,
                leveledUpTo = if (newLevel > oldLevel) newLevel else null,
                newlyUnlockedAchievements = unlockedTitles,
            )
        )
    }

    fun finishPracticeSession(correctCount: Int, totalCount: Int, elapsedSeconds: Int) {
        val now = System.currentTimeMillis()
        val today = todayDateKey(now)
        val state = _userState.value

        val multiplier = if (state.doubleXpUntilEpochMs > now) 2 else 1
        val earnedXp = 10 * multiplier
        val earnedGems = 3
        val heartRestored = state.hearts < MAX_HEARTS
        val newHearts = (state.hearts + 1).coerceAtMost(MAX_HEARTS)
        val newRefill = if (newHearts >= MAX_HEARTS) 0L else state.nextHeartRefillEpochMs

        val oldLevel = levelForXp(state.totalXp)
        val newTotalXp = state.totalXp + earnedXp
        val newLevel = levelForXp(newTotalXp)

        val updatedDailyHistory = state.dailyXpHistory.toMutableMap().apply {
            this[today] = (this[today] ?: 0) + earnedXp
        }
        val updatedQuests = state.dailyQuests.map { q ->
            if (q.id == "q_xp") q.copy(progress = (q.progress + earnedXp).coerceAtMost(q.target))
            else q
        }

        var nextState = state.copy(
            hearts = newHearts,
            nextHeartRefillEpochMs = newRefill,
            totalXp = newTotalXp,
            gems = state.gems + earnedGems,
            dailyXpHistory = updatedDailyHistory,
            dailyQuests = updatedQuests,
        )
        val (evaluated, unlockedTitles) = evaluateAchievements(nextState)
        nextState = evaluated
        updateAndSave { nextState }

        if (newLevel > oldLevel) SoundEngine.playLevelUp() else SoundEngine.playLessonComplete()
        val acc = ((correctCount.toFloat() / totalCount.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 100)
        _screen.value = AppScreen.LessonComplete(
            LessonCompleteSummary(
                lessonTitle = "تمرین تقویتی و بازیابی قلب",
                isPractice = true,
                xpEarned = earnedXp,
                gemsEarned = earnedGems,
                accuracyPercent = acc,
                elapsedSeconds = elapsedSeconds.coerceAtLeast(10),
                isPerfect = correctCount == totalCount,
                leveledUpFrom = if (newLevel > oldLevel) oldLevel else null,
                leveledUpTo = if (newLevel > oldLevel) newLevel else null,
                newlyUnlockedAchievements = unlockedTitles,
                heartRestored = heartRestored,
            )
        )
    }

    // ==================== CHESTS, QUESTS, SHOP & ACHIEVEMENTS ====================

    fun openTreasureChest(unitId: Int) {
        val state = _userState.value
        if (unitId in state.claimedChestUnitIds) return
        SoundEngine.playChestOpen()
        val bonusGems = 25
        var nextState = state.copy(
            claimedChestUnitIds = state.claimedChestUnitIds + unitId,
            gems = state.gems + bonusGems,
        )
        val (evaluated, unlocked) = evaluateAchievements(nextState)
        nextState = evaluated
        updateAndSave { nextState }
        val extra = if (unlocked.isNotEmpty()) " و نشان «${unlocked.first()}» باز شد!" else ""
        _bannerMessage.value = "صندوقچه گنج فصل ${toPersianDigits(unitId)} باز شد! +${toPersianDigits(bonusGems)} الماس 💎$extra"
    }

    fun claimQuestReward(questId: String) {
        val state = _userState.value
        val quest = state.dailyQuests.find { it.id == questId } ?: return
        if (quest.claimed || quest.progress < quest.target) return
        SoundEngine.playChestOpen()
        updateAndSave { s ->
            s.copy(
                gems = s.gems + quest.rewardGems,
                dailyQuests = s.dailyQuests.map {
                    if (it.id == questId) it.copy(claimed = true) else it
                },
            )
        }
        _bannerMessage.value = "جایزه مأموریت دریافت شد: +${toPersianDigits(quest.rewardGems)} الماس! 💎"
    }

    fun buyShopItem(itemId: String) {
        val item = CurriculumRepository.shopItems.find { it.id == itemId } ?: return
        val state = _userState.value
        if (item.category == "outfit" && item.id in state.ownedOutfits) {
            SoundEngine.playTap()
            updateAndSave { it.copy(equippedOutfit = item.id) }
            _bannerMessage.value = "${item.title} برای هوشی پوشیده شد!"
            return
        }
        if (item.id == "heart_refill" && state.hearts >= MAX_HEARTS) {
            _bannerMessage.value = "قلب‌های تو همین الان هم کاملاً پر هستند! ❤️"
            return
        }
        if (state.gems < item.priceGems) {
            SoundEngine.playWrong()
            _bannerMessage.value = "الماس کافی نداری! با تکمیل درس‌ها و صندوقچه‌ها الماس جمع کن."
            return
        }
        SoundEngine.playChestOpen()
        var nextState = when (item.id) {
            "streak_freeze" -> state.copy(
                gems = state.gems - item.priceGems,
                streakFreezes = state.streakFreezes + 1,
            )
            "heart_refill" -> state.copy(
                gems = state.gems - item.priceGems,
                hearts = MAX_HEARTS,
                nextHeartRefillEpochMs = 0L,
            )
            "double_xp" -> state.copy(
                gems = state.gems - item.priceGems,
                doubleXpUntilEpochMs = System.currentTimeMillis() + DOUBLE_XP_DURATION_MS,
            )
            else -> state.copy(
                gems = state.gems - item.priceGems,
                ownedOutfits = (state.ownedOutfits + item.id).distinct(),
                equippedOutfit = item.id,
            )
        }
        val (evaluated, _) = evaluateAchievements(nextState)
        nextState = evaluated
        updateAndSave { nextState }
        _bannerMessage.value = "خرید «${item.title}» با موفقیت انجام شد! ✨"
    }

    fun buyHeartRefillQuick() {
        val state = _userState.value
        if (state.gems < 25) {
            SoundEngine.playWrong()
            _bannerMessage.value = "الماس کافی نیست (۲۵ الماس لازم است). از «تمرین» برای گرفتن قلب رایگان استفاده کن!"
            return
        }
        SoundEngine.playChestOpen()
        updateAndSave {
            it.copy(
                gems = it.gems - 25,
                hearts = MAX_HEARTS,
                nextHeartRefillEpochMs = 0L,
            )
        }
        _showNoHeartsModal.value = false
        _bannerMessage.value = "همه ۵ قلب با موفقیت پر شدند! ❤️"
    }

    fun equipOutfit(outfitId: String) {
        if (outfitId in _userState.value.ownedOutfits) {
            SoundEngine.playTap()
            updateAndSave { it.copy(equippedOutfit = outfitId) }
        }
    }

    private fun evaluateAchievements(state: UserState): Pair<UserState, List<String>> {
        val newlyUnlockedIds = mutableListOf<String>()
        val newlyUnlockedTitles = mutableListOf<String>()
        var bonusGems = 0

        for (def in CurriculumRepository.achievements) {
            if (def.id in state.unlockedAchievementIds) continue
            val progress = achievementProgress(state, def.id)
            if (progress >= def.target) {
                newlyUnlockedIds += def.id
                newlyUnlockedTitles += def.title
                bonusGems += def.rewardGems
            }
        }
        if (newlyUnlockedIds.isEmpty()) return state to emptyList()
        val updated = state.copy(
            unlockedAchievementIds = state.unlockedAchievementIds + newlyUnlockedIds,
            gems = state.gems + bonusGems,
        )
        return updated to newlyUnlockedTitles
    }

    fun achievementProgress(state: UserState, achievementId: String): Int {
        return when (achievementId) {
            "first_step" -> state.completedLessonIds.size
            "streak_3" -> state.bestStreak
            "streak_7" -> state.bestStreak
            "no_mistake" -> state.perfectLessonsCount
            "xp_100" -> state.totalXp
            "xp_500" -> state.totalXp
            "xp_1000" -> state.totalXp
            "prompt_master" -> state.promptLessonsCompleted
            "treasure_hunter" -> state.claimedChestUnitIds.size
            "unit_finisher" -> state.completedLessonIds.size
            "fashion_hoshi" -> (state.ownedOutfits.size - 1).coerceAtLeast(0)
            "scholar_all" -> state.completedLessonIds.size
            else -> 0
        }
    }

    // ==================== PROFILE, SETTINGS & EXPORT/IMPORT ====================

    fun updateProfileInfo(name: String, avatarEmoji: String) {
        val trimmed = name.trim().ifEmpty { "دوست هوشینا" }
        updateAndSave {
            it.copy(profile = it.profile.copy(name = trimmed, avatarEmoji = avatarEmoji))
        }
        _bannerMessage.value = "پروفایل با موفقیت به‌روزرسانی شد!"
    }

    fun setDarkMode(enabled: Boolean) {
        SoundEngine.playTap()
        updateAndSave { it.copy(settings = it.settings.copy(darkMode = enabled)) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        SoundEngine.isEnabled = enabled
        if (enabled) SoundEngine.playTap()
        updateAndSave { it.copy(settings = it.settings.copy(soundEnabled = enabled)) }
    }

    fun setDailyGoal(goalXp: Int) {
        SoundEngine.playTap()
        updateAndSave { it.copy(settings = it.settings.copy(dailyGoalXp = goalXp)) }
    }

    fun exportProgressJson(): String = storage.exportJson(_userState.value)

    fun importProgressJson(rawJson: String): Boolean {
        val imported = storage.importJson(rawJson) ?: return false
        SoundEngine.isEnabled = imported.settings.soundEnabled
        _userState.value = imported
        storage.save(imported)
        refreshTimeDependentState(isInitialLaunch = false)
        _bannerMessage.value = "پیشرفت با موفقیت بازیابی شد! 🎉"
        return true
    }

    fun resetAllProgress() {
        storage.clear()
        val fresh = storage.load()
        SoundEngine.isEnabled = fresh.settings.soundEnabled
        _userState.value = fresh
        storage.save(fresh)
        _selectedTab.value = MainTab.HOME
        _screen.value = AppScreen.Onboarding
    }

    // ==================== HELPERS ====================

    fun computeLeaderboard(): List<LeaderboardEntry> = computeLeaderboardFor(_userState.value)

    private fun computeLeaderboardFor(state: UserState): List<LeaderboardEntry> {
        val combined = state.league.bots.map {
            LeaderboardEntry(
                id = it.id,
                name = it.name,
                avatarEmoji = it.avatarEmoji,
                xp = it.xp,
                isCurrentUser = false,
                rank = 0,
            )
        } + LeaderboardEntry(
            id = "current_user",
            name = state.profile.name,
            avatarEmoji = state.profile.avatarEmoji,
            xp = state.totalXp,
            isCurrentUser = true,
            rank = 0,
        )
        return combined
            .sortedWith(compareByDescending<LeaderboardEntry> { it.xp }.thenByDescending { it.isCurrentUser })
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }

    fun levelForXp(xp: Int): Int {
        // Progressive curve: L1:0, L2:40, L3:100, L4:180, L5:280...
        var level = 1
        var threshold = 40
        var step = 60
        while (xp >= threshold) {
            level++
            threshold += step
            step += 25
        }
        return level
    }

    fun xpRangeForLevel(level: Int): Pair<Int, Int> {
        if (level <= 1) return 0 to 40
        var cur = 1
        var start = 0
        var end = 40
        var step = 60
        while (cur < level) {
            start = end
            end += step
            step += 25
            cur++
        }
        return start to end
    }

    fun isUnitUnlocked(unit: CurriculumUnit, state: UserState): Boolean {
        if (unit.id == 1) return true
        val prevUnit = CurriculumRepository.getUnit(unit.id - 1) ?: return true
        return prevUnit.lessons.last().id in state.completedLessonIds
    }

    fun isLessonUnlocked(lesson: Lesson, state: UserState): Boolean {
        if (lesson.id in state.completedLessonIds) return true
        if (lesson.id == state.currentLessonId) return true
        val unit = CurriculumRepository.getUnit(lesson.unitId) ?: return false
        if (!isUnitUnlocked(unit, state)) return false
        if (lesson.lessonNumber == 1) return true
        val prevLesson = unit.lessons.find { it.lessonNumber == lesson.lessonNumber - 1 } ?: return true
        return prevLesson.id in state.completedLessonIds
    }

    private inline fun updateAndSave(transform: (UserState) -> UserState) {
        _userState.update { old ->
            val updated = transform(old)
            storage.save(updated)
            updated
        }
    }
}
