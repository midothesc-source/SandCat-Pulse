package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LearnerStats
import com.example.model.MistakeRecord
import com.example.model.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Calendar
import java.util.Locale

private val Context.sandcatDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sandcat_trainer_prefs"
)

data class PersistedAppData(
    val themePreset: ThemePreset = ThemePreset.BLACK_GOLD,
    val stats: LearnerStats = LearnerStats(),
    val mistakes: List<MistakeRecord> = emptyList(),
    val isVipUnlocked: Boolean = false,
    val autoPronounceEnabled: Boolean = false,
)

object ProgressBackupCodec {

    private const val BACKUP_APP_ID = "SandCat Pulse"
    private const val BACKUP_VERSION = 1

    fun encodeToJson(data: PersistedAppData): String {
        val root = JSONObject().apply {
            put("app", BACKUP_APP_ID)
            put("version", BACKUP_VERSION)
            put("themePreset", data.themePreset.storageKey)
            put("autoPronounceEnabled", data.autoPronounceEnabled)
            put("vipUnlocked", data.isVipUnlocked)
            put(
                "stats",
                JSONObject().apply {
                    put("xp", data.stats.xp)
                    put("streakDays", data.stats.streakDays)
                    put("totalAnswered", data.stats.totalAnswered)
                    put("totalCorrect", data.stats.totalCorrect)
                    put("lastCompletedDate", data.stats.lastCompletedDate)
                },
            )
            val mistakesArray = JSONArray()
            data.mistakes.forEach { m ->
                mistakesArray.put(
                    JSONObject().apply {
                        put("scenarioId", m.scenarioId)
                        put("chosenOptionId", m.chosenOptionId)
                        put("chosenToneTag", m.chosenToneTag)
                        put("timestampMillis", m.timestampMillis)
                        put("isResolved", m.isResolved)
                    }
                )
            }
            put("mistakes", mistakesArray)
        }
        return root.toString(2)
    }

    fun decodeFromJson(rawJson: String): Result<PersistedAppData> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.startsWith("{") && trimmed.endsWith("}")) { "Invalid JSON object" }
            val root = JSONObject(trimmed)

            val statsObj = root.optJSONObject("stats")
                ?: throw IllegalArgumentException("Missing stats object")

            val xp = statsObj.optInt("xp", 0).coerceAtLeast(0)
            val streakDays = statsObj.optInt("streakDays", 0).coerceAtLeast(0)
            val totalAnswered = statsObj.optInt("totalAnswered", 0).coerceAtLeast(0)
            val totalCorrect = statsObj.optInt("totalCorrect", 0)
                .coerceAtLeast(0)
                .coerceAtMost(totalAnswered)
            val lastDate = statsObj.optString("lastCompletedDate", "")

            val mistakesList = mutableListOf<MistakeRecord>()
            val mistakesArr = root.optJSONArray("mistakes")
            if (mistakesArr != null) {
                for (i in 0 until mistakesArr.length()) {
                    val obj = mistakesArr.optJSONObject(i) ?: continue
                    val scenarioId = obj.optString("scenarioId", "").trim()
                    if (scenarioId.isEmpty() || ScenarioDataset.byId(scenarioId) == null) continue
                    val chosenOptionId = obj.optString("chosenOptionId", "b").trim()
                    val toneTag = obj.optString("chosenToneTag", "").trim()
                    val ts = obj.optLong("timestampMillis", System.currentTimeMillis())
                    val resolved = obj.optBoolean("isResolved", false)
                    mistakesList.add(
                        MistakeRecord(
                            scenarioId = scenarioId,
                            chosenOptionId = chosenOptionId,
                            chosenToneTag = toneTag,
                            timestampMillis = ts,
                            isResolved = resolved,
                        )
                    )
                }
            }

            PersistedAppData(
                themePreset = ThemePreset.fromStorageKey(root.optString("themePreset", "")),
                stats = LearnerStats(
                    xp = xp,
                    streakDays = streakDays,
                    totalAnswered = totalAnswered,
                    totalCorrect = totalCorrect,
                    lastCompletedDate = lastDate,
                ),
                mistakes = mistakesList,
                isVipUnlocked = root.optBoolean("vipUnlocked", false),
                autoPronounceEnabled = root.optBoolean("autoPronounceEnabled", false),
            )
        }
    }
}

class ThemeRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("selected_theme_preset")
        val TOTAL_XP = intPreferencesKey("learner_total_xp")
        val STREAK_DAYS = intPreferencesKey("learner_streak_days")
        val TOTAL_ANSWERED = intPreferencesKey("learner_total_answered")
        val TOTAL_CORRECT = intPreferencesKey("learner_total_correct")
        val LAST_COMPLETED_DATE = stringPreferencesKey("learner_last_completed_date")
        val MISTAKES_SERIALIZED = stringPreferencesKey("learner_mistakes_v1")
        val VIP_UNLOCKED = booleanPreferencesKey("vip_pack_unlocked")
        val AUTO_PRONOUNCE = booleanPreferencesKey("auto_pronounce_replies")
    }

    val appData: Flow<PersistedAppData> = context.sandcatDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PersistedAppData(
                themePreset = ThemePreset.fromStorageKey(prefs[Keys.THEME_PRESET]),
                stats = LearnerStats(
                    xp = prefs[Keys.TOTAL_XP] ?: 0,
                    streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
                    totalAnswered = prefs[Keys.TOTAL_ANSWERED] ?: 0,
                    totalCorrect = prefs[Keys.TOTAL_CORRECT] ?: 0,
                    lastCompletedDate = prefs[Keys.LAST_COMPLETED_DATE].orEmpty(),
                ),
                mistakes = deserializeMistakes(prefs[Keys.MISTAKES_SERIALIZED]),
                isVipUnlocked = prefs[Keys.VIP_UNLOCKED] ?: false,
                autoPronounceEnabled = prefs[Keys.AUTO_PRONOUNCE] ?: false,
            )
        }

    suspend fun saveTheme(preset: ThemePreset) {
        context.sandcatDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.storageKey
        }
    }

    suspend fun setAutoPronounce(enabled: Boolean) {
        context.sandcatDataStore.edit { prefs ->
            prefs[Keys.AUTO_PRONOUNCE] = enabled
        }
    }

    suspend fun recordAnswer(
        scenarioId: String,
        chosenOptionId: String,
        chosenToneTag: String,
        isCorrect: Boolean,
        xpAwarded: Int,
    ) {
        context.sandcatDataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + xpAwarded
            prefs[Keys.TOTAL_ANSWERED] = (prefs[Keys.TOTAL_ANSWERED] ?: 0) + 1
            if (isCorrect) {
                prefs[Keys.TOTAL_CORRECT] = (prefs[Keys.TOTAL_CORRECT] ?: 0) + 1
            }

            val existing = deserializeMistakes(prefs[Keys.MISTAKES_SERIALIZED]).toMutableList()
            val prevIndex = existing.indexOfFirst { it.scenarioId == scenarioId }

            if (!isCorrect) {
                if (prevIndex >= 0) existing.removeAt(prevIndex)
                existing.add(
                    0,
                    MistakeRecord(
                        scenarioId = scenarioId,
                        chosenOptionId = chosenOptionId,
                        chosenToneTag = chosenToneTag,
                        timestampMillis = System.currentTimeMillis(),
                        isResolved = false,
                    ),
                )
            } else if (prevIndex >= 0) {
                val previous = existing[prevIndex]
                existing[prevIndex] = previous.copy(
                    isResolved = true,
                    timestampMillis = System.currentTimeMillis(),
                )
            }
            prefs[Keys.MISTAKES_SERIALIZED] = serializeMistakes(existing)
        }
    }

    suspend fun clearResolvedMistakes() {
        context.sandcatDataStore.edit { prefs ->
            val remaining = deserializeMistakes(prefs[Keys.MISTAKES_SERIALIZED])
                .filterNot { it.isResolved }
            prefs[Keys.MISTAKES_SERIALIZED] = serializeMistakes(remaining)
        }
    }

    suspend fun recordDrillCompletion() {
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        context.sandcatDataStore.edit { prefs ->
            val lastDate = prefs[Keys.LAST_COMPLETED_DATE].orEmpty()
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val updatedStreak = when {
                lastDate == today -> if (currentStreak == 0) 1 else currentStreak
                lastDate == yesterday -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.STREAK_DAYS] = updatedStreak
            prefs[Keys.LAST_COMPLETED_DATE] = today
        }
    }

    suspend fun setVipUnlocked(unlocked: Boolean) {
        context.sandcatDataStore.edit { prefs ->
            prefs[Keys.VIP_UNLOCKED] = unlocked
        }
    }

    suspend fun exportBackupJson(): String {
        val current = appData.first()
        return ProgressBackupCodec.encodeToJson(current)
    }

    suspend fun importBackupJson(rawJson: String): Result<PersistedAppData> {
        val decoded = ProgressBackupCodec.decodeFromJson(rawJson)
        decoded.onSuccess { restored ->
            context.sandcatDataStore.edit { prefs ->
                prefs[Keys.THEME_PRESET] = restored.themePreset.storageKey
                prefs[Keys.TOTAL_XP] = restored.stats.xp
                prefs[Keys.STREAK_DAYS] = restored.stats.streakDays
                prefs[Keys.TOTAL_ANSWERED] = restored.stats.totalAnswered
                prefs[Keys.TOTAL_CORRECT] = restored.stats.totalCorrect
                prefs[Keys.LAST_COMPLETED_DATE] = restored.stats.lastCompletedDate
                prefs[Keys.MISTAKES_SERIALIZED] = serializeMistakes(restored.mistakes)
                prefs[Keys.VIP_UNLOCKED] = restored.isVipUnlocked
                prefs[Keys.AUTO_PRONOUNCE] = restored.autoPronounceEnabled
            }
        }
        return decoded
    }

    suspend fun resetAllData(alsoResetTheme: Boolean) {
        context.sandcatDataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = 0
            prefs[Keys.STREAK_DAYS] = 0
            prefs[Keys.TOTAL_ANSWERED] = 0
            prefs[Keys.TOTAL_CORRECT] = 0
            prefs[Keys.LAST_COMPLETED_DATE] = ""
            prefs[Keys.MISTAKES_SERIALIZED] = ""
            prefs[Keys.VIP_UNLOCKED] = false
            prefs[Keys.AUTO_PRONOUNCE] = false
            if (alsoResetTheme) {
                prefs[Keys.THEME_PRESET] = ThemePreset.BLACK_GOLD.storageKey
            }
        }
    }

    private fun todayDateKey(): String = formatCalendar(Calendar.getInstance())

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatCalendar(cal)
    }

    private fun formatCalendar(cal: Calendar): String {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    private fun serializeMistakes(list: List<MistakeRecord>): String {
        return list.joinToString("\n") { item ->
            val safeTag = item.chosenToneTag.replace("|", " ").replace("\n", " ")
            "${item.scenarioId}|${item.chosenOptionId}|$safeTag|${item.timestampMillis}|${item.isResolved}"
        }
    }

    private fun deserializeMistakes(raw: String?): List<MistakeRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 4) return@mapNotNull null
                val timestamp = parts[3].toLongOrNull() ?: 0L
                val isResolved = parts.getOrNull(4)?.toBooleanStrictOrNull() ?: false
                MistakeRecord(
                    scenarioId = parts[0],
                    chosenOptionId = parts[1],
                    chosenToneTag = parts[2],
                    timestampMillis = timestamp,
                    isResolved = isResolved,
                )
            }
            .toList()
    }
}
