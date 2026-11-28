package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.example.model.PlatformHistoryEntry
import com.example.model.PlatformType
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.bahanaDataStore: DataStore<Preferences> by preferencesDataStore(name = "bahanabaazi_prefs")

data class BahanaUserPrefs(
    val favourites: List<ExcuseCardData> = emptyList(),
    val recentHistory: List<ExcuseCardData> = emptyList(),
    val platformHistory: List<PlatformHistoryEntry> = emptyList(),
    val soundEffectsEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultLanguage: BahanaLanguage = BahanaLanguage.HINGLISH
)

class BahanaPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVOURITES_JSON = stringPreferencesKey("favourites_json")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val PLATFORM_HISTORY_JSON = stringPreferencesKey("platform_history_json")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
    }

    val prefsFlow: Flow<BahanaUserPrefs> = context.bahanaDataStore.data.map { prefs ->
        BahanaUserPrefs(
            favourites = decodeExcuseList(prefs[Keys.FAVOURITES_JSON]),
            recentHistory = decodeExcuseList(prefs[Keys.HISTORY_JSON]),
            platformHistory = decodePlatformHistory(prefs[Keys.PLATFORM_HISTORY_JSON]),
            soundEffectsEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            themeMode = ThemeMode.entries.firstOrNull { it.id == prefs[Keys.THEME_MODE] }
                ?: ThemeMode.SYSTEM,
            defaultLanguage = BahanaLanguage.entries.firstOrNull {
                it.id == prefs[Keys.DEFAULT_LANGUAGE]
            } ?: BahanaLanguage.HINGLISH
        )
    }

    suspend fun toggleFavourite(card: ExcuseCardData) {
        context.bahanaDataStore.edit { prefs ->
            val current = decodeExcuseList(prefs[Keys.FAVOURITES_JSON]).toMutableList()
            val existingIndex = current.indexOfFirst {
                it.id == card.id || (it.title == card.title && it.excuseText == card.excuseText)
            }
            if (existingIndex >= 0) {
                current.removeAt(existingIndex)
            } else {
                current.add(0, card)
            }
            prefs[Keys.FAVOURITES_JSON] = encodeExcuseList(current.take(60))
        }
    }

    suspend fun addToHistory(cards: List<ExcuseCardData>) {
        if (cards.isEmpty()) return
        context.bahanaDataStore.edit { prefs ->
            val current = decodeExcuseList(prefs[Keys.HISTORY_JSON]).toMutableList()
            val merged = (cards + current)
                .distinctBy { "${it.title}::${it.excuseText}" }
                .take(35)
            prefs[Keys.HISTORY_JSON] = encodeExcuseList(merged)
        }
    }

    suspend fun clearHistory() {
        context.bahanaDataStore.edit { prefs ->
            prefs.remove(Keys.HISTORY_JSON)
        }
    }

    suspend fun addPlatformHistoryEntry(entry: PlatformHistoryEntry) {
        context.bahanaDataStore.edit { prefs ->
            val current = decodePlatformHistory(prefs[Keys.PLATFORM_HISTORY_JSON]).toMutableList()
            // Keep per-platform history clean without duplicate back-to-back entries
            current.removeAll { it.platform == entry.platform && it.detail == entry.detail }
            current.add(0, entry)
            // Keep up to 25 entries per platform so one platform never evicts another
            val pruned = PlatformType.entries.flatMap { platform ->
                current.filter { it.platform == platform }.take(25)
            }.sortedByDescending { it.timestampMs }
            prefs[Keys.PLATFORM_HISTORY_JSON] = encodePlatformHistory(pruned)
        }
    }

    suspend fun clearPlatformHistory(platform: PlatformType?) {
        context.bahanaDataStore.edit { prefs ->
            if (platform == null) {
                prefs.remove(Keys.PLATFORM_HISTORY_JSON)
            } else {
                val filtered = decodePlatformHistory(prefs[Keys.PLATFORM_HISTORY_JSON])
                    .filter { it.platform != platform }
                prefs[Keys.PLATFORM_HISTORY_JSON] = encodePlatformHistory(filtered)
            }
        }
    }

    suspend fun removePlatformHistoryEntry(entryId: String) {
        context.bahanaDataStore.edit { prefs ->
            val filtered = decodePlatformHistory(prefs[Keys.PLATFORM_HISTORY_JSON])
                .filterNot { it.id == entryId }
            prefs[Keys.PLATFORM_HISTORY_JSON] = encodePlatformHistory(filtered)
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.bahanaDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.bahanaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }

    suspend fun setDefaultLanguage(language: BahanaLanguage) {
        context.bahanaDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_LANGUAGE] = language.id
        }
    }

    private fun encodeExcuseList(items: List<ExcuseCardData>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("excuseText", item.excuseText)
                    put("comedyMechanism", item.comedyMechanism)
                    put("situationTitle", item.situationTitle)
                    put("dramaLevel", item.dramaLevel.id)
                    put("personality", item.personality.id)
                    put("language", item.language.id)
                    put("isHonestMode", item.isHonestMode)
                    put("isAiGenerated", item.isAiGenerated)
                    put("createdAtEpochMs", item.createdAtEpochMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeExcuseList(raw: String?): List<ExcuseCardData> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val drama = DramaLevel.entries.firstOrNull { it.id == obj.optString("dramaLevel") }
                    ?: DramaLevel.DRAMATIC
                val personality = BahanaPersonality.entries.firstOrNull {
                    it.id == obj.optString("personality")
                } ?: BahanaPersonality.BOLLYWOOD_HERO
                val language = BahanaLanguage.entries.firstOrNull {
                    it.id == obj.optString("language")
                } ?: BahanaLanguage.HINGLISH

                ExcuseCardData(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    excuseText = obj.optString("excuseText"),
                    comedyMechanism = obj.optString("comedyMechanism", "Desi Twist"),
                    situationTitle = obj.optString("situationTitle"),
                    dramaLevel = drama,
                    personality = personality,
                    language = language,
                    isHonestMode = obj.optBoolean("isHonestMode", false),
                    isAiGenerated = obj.optBoolean("isAiGenerated", true),
                    createdAtEpochMs = obj.optLong("createdAtEpochMs", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodePlatformHistory(items: List<PlatformHistoryEntry>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("platform", item.platform.id)
                    put("title", item.title)
                    put("detail", item.detail)
                    put("timestampMs", item.timestampMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePlatformHistory(raw: String?): List<PlatformHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val platform = PlatformType.entries.firstOrNull { it.id == obj.optString("platform") }
                    ?: return@mapNotNull null
                PlatformHistoryEntry(
                    id = obj.optString("id"),
                    platform = platform,
                    title = obj.optString("title"),
                    detail = obj.optString("detail"),
                    timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
