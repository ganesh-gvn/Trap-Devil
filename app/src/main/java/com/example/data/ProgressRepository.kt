package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.trapDevilDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trap_devil_progress"
)

data class SavedProgress(
    val unlockedLevel: Int = 1,
    val lastPlayedLevel: Int = 1,
    val totalDeaths: Int = 0,
    val completedLevels: Set<Int> = emptySet(),
    val bestDeathsPerLevel: Map<Int, Int> = emptyMap(),
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val landscapeMode: Boolean = false
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val UNLOCKED_LEVEL = intPreferencesKey("unlocked_level")
        val LAST_PLAYED_LEVEL = intPreferencesKey("last_played_level")
        val TOTAL_DEATHS = intPreferencesKey("total_deaths")
        val COMPLETED_LEVELS = stringPreferencesKey("completed_levels")
        val BEST_DEATHS = stringPreferencesKey("best_deaths")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val BGM_ENABLED = booleanPreferencesKey("bgm_enabled")
        val LANDSCAPE_MODE = booleanPreferencesKey("landscape_mode")
    }

    val progressFlow: Flow<SavedProgress> = context.trapDevilDataStore.data
        .catch { e ->
            if (e is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            val completedStr = prefs[Keys.COMPLETED_LEVELS].orEmpty()
            val completed = completedStr.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toSet()

            val bestStr = prefs[Keys.BEST_DEATHS].orEmpty()
            val bestMap = bestStr.split(",")
                .mapNotNull { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        val lvl = parts[0].trim().toIntOrNull()
                        val deaths = parts[1].trim().toIntOrNull()
                        if (lvl != null && deaths != null) lvl to deaths else null
                    } else null
                }
                .toMap()

            SavedProgress(
                unlockedLevel = (prefs[Keys.UNLOCKED_LEVEL] ?: 1).coerceIn(1, 60),
                lastPlayedLevel = (prefs[Keys.LAST_PLAYED_LEVEL] ?: 1).coerceIn(1, 60),
                totalDeaths = (prefs[Keys.TOTAL_DEATHS] ?: 0).coerceAtLeast(0),
                completedLevels = completed,
                bestDeathsPerLevel = bestMap,
                sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
                bgmEnabled = prefs[Keys.BGM_ENABLED] ?: true,
                landscapeMode = prefs[Keys.LANDSCAPE_MODE] ?: false
            )
        }

    suspend fun recordDeath() {
        context.trapDevilDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_DEATHS] ?: 0
            prefs[Keys.TOTAL_DEATHS] = current + 1
        }
    }

    suspend fun setLastPlayedLevel(level: Int) {
        context.trapDevilDataStore.edit { prefs ->
            prefs[Keys.LAST_PLAYED_LEVEL] = level.coerceIn(1, 60)
        }
    }

    suspend fun markLevelComplete(level: Int, levelDeaths: Int) {
        context.trapDevilDataStore.edit { prefs ->
            val prevUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            val nextUnlocked = maxOf(prevUnlocked, (level + 1).coerceAtMost(60))
            prefs[Keys.UNLOCKED_LEVEL] = nextUnlocked
            prefs[Keys.LAST_PLAYED_LEVEL] = (level + 1).coerceAtMost(60)

            val completed = prefs[Keys.COMPLETED_LEVELS].orEmpty()
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            completed.add(level)
            prefs[Keys.COMPLETED_LEVELS] = completed.sorted().joinToString(",")

            val bestMap = prefs[Keys.BEST_DEATHS].orEmpty()
                .split(",")
                .mapNotNull { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        val l = parts[0].trim().toIntOrNull()
                        val d = parts[1].trim().toIntOrNull()
                        if (l != null && d != null) l to d else null
                    } else null
                }
                .toMap()
                .toMutableMap()
            val prevBest = bestMap[level]
            if (prevBest == null || levelDeaths < prevBest) {
                bestMap[level] = levelDeaths
            }
            prefs[Keys.BEST_DEATHS] = bestMap.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value}" }
        }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.trapDevilDataStore.edit { prefs ->
            prefs[Keys.SFX_ENABLED] = enabled
        }
    }

    suspend fun setBgmEnabled(enabled: Boolean) {
        context.trapDevilDataStore.edit { prefs ->
            prefs[Keys.BGM_ENABLED] = enabled
        }
    }

    suspend fun setLandscapeMode(enabled: Boolean) {
        context.trapDevilDataStore.edit { prefs ->
            prefs[Keys.LANDSCAPE_MODE] = enabled
        }
    }

    suspend fun resetAll() {
        context.trapDevilDataStore.edit { prefs ->
            val sfx = prefs[Keys.SFX_ENABLED] ?: true
            val bgm = prefs[Keys.BGM_ENABLED] ?: true
            val landscape = prefs[Keys.LANDSCAPE_MODE] ?: false
            prefs.clear()
            prefs[Keys.SFX_ENABLED] = sfx
            prefs[Keys.BGM_ENABLED] = bgm
            prefs[Keys.LANDSCAPE_MODE] = landscape
        }
    }
}
