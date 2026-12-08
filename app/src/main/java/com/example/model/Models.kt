package com.example.model

import com.squareup.moshi.JsonClass

enum class ExerciseType {
    MULTIPLE_CHOICE,
    IMAGE_CHOICE,
    TRUE_FALSE,
    FILL_BLANK,
    SENTENCE_BUILDER,
    MATCH_PAIRS,
    FIX_PROMPT,
    SCENARIO,
}

data class VisualChoiceOption(
    val id: String,
    val emoji: String,
    val label: String,
)

data class MatchPair(
    val id: String,
    val term: String,
    val definition: String,
)

data class Exercise(
    val id: String,
    val type: ExerciseType,
    val prompt: String,
    val hint: String = "",
    val explanation: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val visualOptions: List<VisualChoiceOption> = emptyList(),
    val correctVisualId: String = "",
    val trueFalseAnswer: Boolean = true,
    val blankSentence: String = "", // uses "____" as placeholder
    val wordBank: List<String> = emptyList(),
    val correctBlankWord: String = "",
    val orderedWords: List<String> = emptyList(),
    val matchPairs: List<MatchPair> = emptyList(),
)

data class Lesson(
    val id: String,
    val unitId: Int,
    val lessonNumber: Int, // 1..5
    val title: String,
    val subtitle: String,
    val isUnitTest: Boolean = false,
    val exercises: List<Exercise>,
)

data class GuidebookSection(
    val title: String,
    val body: String,
    val example: String,
)

data class CurriculumUnit(
    val id: Int,
    val title: String,
    val englishSubtitle: String,
    val description: String,
    val colorHex: Long,
    val accentHex: Long,
    val guidebookSummary: String,
    val guidebookSections: List<GuidebookSection>,
    val lessons: List<Lesson>,
)

data class GlossaryTerm(
    val id: String,
    val persianTerm: String,
    val englishTerm: String,
    val definition: String,
    val example: String,
    val unitId: Int,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val rewardGems: Int,
)

data class ShopItemDef(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val priceGems: Int,
    val category: String, // "powerup" or "outfit"
)

// ==================== PERSISTED STATE ("hooshina_user_v1") ====================

@JsonClass(generateAdapter = true)
data class UserProfile(
    val name: String = "دوست هوشینا",
    val avatarEmoji: String = "🤖",
    val knowledgeLevel: String = "beginner", // beginner, intermediate, advanced
    val learningReason: String = "کنجکاوی و یادگیری",
    val joinDateEpochMs: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class ActiveLessonSession(
    val lessonId: String,
    val queueExerciseIds: List<String>,
    val currentQueueIndex: Int,
    val wrongExerciseIds: List<String>,
    val mistakesCount: Int,
    val correctFirstTryCount: Int,
    val elapsedSeconds: Int,
)

@JsonClass(generateAdapter = true)
data class QuestState(
    val id: String,
    val title: String,
    val target: Int,
    val progress: Int,
    val rewardGems: Int,
    val claimed: Boolean,
)

@JsonClass(generateAdapter = true)
data class BotPlayer(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val xp: Int,
    val growthPerHour: Int,
)

@JsonClass(generateAdapter = true)
data class LeagueState(
    val tier: String = "برنزی", // برنزی، نقره‌ای، طلایی، الماسی
    val weekStartEpochMs: Long = System.currentTimeMillis(),
    val lastBotTickEpochMs: Long = System.currentTimeMillis(),
    val bots: List<BotPlayer> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class UserSettings(
    val darkMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val dailyGoalXp: Int = 20, // 10, 20, 30, 50
)

@JsonClass(generateAdapter = true)
data class MistakeRecord(
    val exerciseId: String,
    val lessonId: String,
    val wrongCount: Int = 1,
    val lastWrongEpochMs: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class UserState(
    val dataVersion: Int = 1,
    val onboardingCompleted: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val completedLessonIds: List<String> = emptyList(),
    val claimedChestUnitIds: List<Int> = emptyList(),
    val currentUnitId: Int = 1,
    val currentLessonId: String = "u1_l1",
    val totalXp: Int = 0,
    val dailyXpHistory: Map<String, Int> = emptyMap(),
    val streakCount: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDateKey: String = "",
    val hearts: Int = 5,
    val nextHeartRefillEpochMs: Long = 0L,
    val gems: Int = 50,
    val streakFreezes: Int = 0,
    val doubleXpUntilEpochMs: Long = 0L,
    val ownedOutfits: List<String> = listOf("none"),
    val equippedOutfit: String = "none",
    val unlockedAchievementIds: List<String> = emptyList(),
    val perfectLessonsCount: Int = 0,
    val maxCorrectStreak: Int = 0,
    val currentCorrectStreak: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val promptLessonsCompleted: Int = 0,
    val questsDateKey: String = "",
    val dailyQuests: List<QuestState> = emptyList(),
    val league: LeagueState = LeagueState(),
    val settings: UserSettings = UserSettings(),
    val mistakesForReview: List<MistakeRecord> = emptyList(),
    val activeLessonSession: ActiveLessonSession? = null,
)
