package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.UserState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Local persistence storing the full user state as JSON under the single key "hooshina_user_v1".
 * Every read/write is wrapped in try/catch with safe fallback defaults.
 */
class UserStorage(context: Context) {

    companion object {
        private const val PREFS_NAME = "hooshina_prefs"
        const val STORAGE_KEY = "hooshina_user_v1"
        const val CURRENT_DATA_VERSION = 1
    }

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(UserState::class.java)

    fun load(): UserState {
        return try {
            val raw = prefs.getString(STORAGE_KEY, null)
            if (raw.isNullOrBlank()) {
                createDefaultState()
            } else {
                val parsed = adapter.fromJson(raw)
                migrateIfNeeded(parsed ?: createDefaultState())
            }
        } catch (_: Throwable) {
            createDefaultState()
        }
    }

    fun save(state: UserState) {
        try {
            val json = adapter.toJson(state.copy(dataVersion = CURRENT_DATA_VERSION))
            prefs.edit().putString(STORAGE_KEY, json).apply()
        } catch (_: Throwable) {
            // Keep app running safely even if storage write encounters an unexpected error
        }
    }

    fun clear() {
        try {
            prefs.edit().remove(STORAGE_KEY).apply()
        } catch (_: Throwable) {
        }
    }

    fun exportJson(state: UserState): String {
        return try {
            adapter.indent("  ").toJson(state.copy(dataVersion = CURRENT_DATA_VERSION))
        } catch (_: Throwable) {
            "{}"
        }
    }

    fun importJson(rawJson: String): UserState? {
        return try {
            val parsed = adapter.fromJson(rawJson.trim()) ?: return null
            migrateIfNeeded(parsed)
        } catch (_: Throwable) {
            null
        }
    }

    private fun createDefaultState(): UserState {
        return UserState(
            dataVersion = CURRENT_DATA_VERSION,
            dailyQuests = CurriculumRepository.generateDailyQuests(),
            league = com.example.model.LeagueState(
                tier = "برنزی",
                weekStartEpochMs = System.currentTimeMillis(),
                lastBotTickEpochMs = System.currentTimeMillis(),
                bots = CurriculumRepository.initialBotsForTier("برنزی"),
            ),
        )
    }

    private fun migrateIfNeeded(state: UserState): UserState {
        var migrated = state
        if (migrated.league.bots.isEmpty()) {
            migrated = migrated.copy(
                league = migrated.league.copy(
                    bots = CurriculumRepository.initialBotsForTier(migrated.league.tier)
                )
            )
        }
        if (migrated.dailyQuests.isEmpty()) {
            migrated = migrated.copy(
                dailyQuests = CurriculumRepository.generateDailyQuests()
            )
        }
        if (!migrated.ownedOutfits.contains("none")) {
            migrated = migrated.copy(ownedOutfits = listOf("none") + migrated.ownedOutfits)
        }
        return migrated.copy(dataVersion = CURRENT_DATA_VERSION)
    }
}
