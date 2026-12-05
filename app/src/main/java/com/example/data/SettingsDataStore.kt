package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.CustomCategoryData
import com.example.model.Player
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "barra_al_salfah_prefs")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val SMOOTH_120HZ = booleanPreferencesKey("smooth_120hz")
        val DISCUSSION_SECONDS = intPreferencesKey("discussion_seconds")
        val DRAWING_SECONDS = intPreferencesKey("drawing_seconds")
        val OUTSIDER_COUNT = intPreferencesKey("outsider_count")
        val CHAOS_MODE = booleanPreferencesKey("chaos_mode")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val FORCE_RTL = booleanPreferencesKey("force_rtl")
        val NICKNAME = stringPreferencesKey("nickname")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val LAST_ROOM_CODE = stringPreferencesKey("last_room_code")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val PLAYERS_JSON = stringPreferencesKey("players_json")
        val CUSTOM_CATEGORIES_JSON = stringPreferencesKey("custom_categories_json")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            glassTransparency = prefs[Keys.GLASS_TRANSPARENCY] ?: 0.55f,
            blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 0.75f,
            smooth120Hz = prefs[Keys.SMOOTH_120HZ] ?: true,
            discussionSeconds = prefs[Keys.DISCUSSION_SECONDS] ?: 120,
            drawingTurnSeconds = prefs[Keys.DRAWING_SECONDS] ?: 15,
            outsiderCount = prefs[Keys.OUTSIDER_COUNT] ?: 1,
            chaosMode = prefs[Keys.CHAOS_MODE] ?: false,
            soundEffects = prefs[Keys.SOUND_EFFECTS] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            forceRtl = prefs[Keys.FORCE_RTL] ?: true,
            nickname = prefs[Keys.NICKNAME] ?: "عبدالكريم",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
            lastRoomCode = prefs[Keys.LAST_ROOM_CODE] ?: "",
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
        )
    }

    val playersFlow: Flow<List<Player>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.PLAYERS_JSON]
        if (raw.isNullOrBlank()) defaultPlayers() else decodePlayers(raw)
    }

    val customCategoriesFlow: Flow<List<CustomCategoryData>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_CATEGORIES_JSON]
        if (raw.isNullOrBlank()) emptyList() else decodeCustomCategories(raw)
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { prefs ->
            val current = AppSettings(
                glassTransparency = prefs[Keys.GLASS_TRANSPARENCY] ?: 0.55f,
                blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 0.75f,
                smooth120Hz = prefs[Keys.SMOOTH_120HZ] ?: true,
                discussionSeconds = prefs[Keys.DISCUSSION_SECONDS] ?: 120,
                drawingTurnSeconds = prefs[Keys.DRAWING_SECONDS] ?: 15,
                outsiderCount = prefs[Keys.OUTSIDER_COUNT] ?: 1,
                chaosMode = prefs[Keys.CHAOS_MODE] ?: false,
                soundEffects = prefs[Keys.SOUND_EFFECTS] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                forceRtl = prefs[Keys.FORCE_RTL] ?: true,
                nickname = prefs[Keys.NICKNAME] ?: "عبدالكريم",
                languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
                lastRoomCode = prefs[Keys.LAST_ROOM_CODE] ?: "",
                autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            )
            val updated = transform(current)
            prefs[Keys.GLASS_TRANSPARENCY] = updated.glassTransparency
            prefs[Keys.BLUR_INTENSITY] = updated.blurIntensity
            prefs[Keys.SMOOTH_120HZ] = updated.smooth120Hz
            prefs[Keys.DISCUSSION_SECONDS] = updated.discussionSeconds
            prefs[Keys.DRAWING_SECONDS] = updated.drawingTurnSeconds
            prefs[Keys.OUTSIDER_COUNT] = updated.outsiderCount
            prefs[Keys.CHAOS_MODE] = updated.chaosMode
            prefs[Keys.SOUND_EFFECTS] = updated.soundEffects
            prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
            prefs[Keys.FORCE_RTL] = updated.forceRtl
            prefs[Keys.NICKNAME] = updated.nickname
            prefs[Keys.LANGUAGE_CODE] = updated.languageCode
            prefs[Keys.LAST_ROOM_CODE] = updated.lastRoomCode
            prefs[Keys.AUTO_CHECK_UPDATES] = updated.autoCheckUpdates
        }
    }

    suspend fun savePlayers(players: List<Player>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYERS_JSON] = encodePlayers(players)
        }
    }

    suspend fun saveCustomCategories(categories: List<CustomCategoryData>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_CATEGORIES_JSON] = encodeCustomCategories(categories)
        }
    }

    suspend fun resetAllData() {
        context.dataStore.edit { it.clear() }
    }

    companion object {
        fun defaultPlayers(): List<Player> = listOf(
            Player(id = "p1", name = "سالم", score = 0, colorIndex = 0),
            Player(id = "p2", name = "نورة", score = 0, colorIndex = 1),
            Player(id = "p3", name = "فيصل", score = 0, colorIndex = 2),
            Player(id = "p4", name = "ريم", score = 0, colorIndex = 3),
        )

        private fun encodePlayers(players: List<Player>): String {
            val arr = JSONArray()
            players.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("score", p.score)
                        put("colorIndex", p.colorIndex)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodePlayers(json: String): List<Player> = try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        Player(
                            id = obj.optString("id", "p_$i"),
                            name = obj.optString("name", "لاعب ${i + 1}"),
                            score = obj.optInt("score", 0),
                            colorIndex = obj.optInt("colorIndex", i % 8),
                        )
                    )
                }
            }.ifEmpty { defaultPlayers() }
        } catch (_: Exception) {
            defaultPlayers()
        }

        private fun encodeCustomCategories(list: List<CustomCategoryData>): String {
            val arr = JSONArray()
            list.forEach { cat ->
                arr.put(
                    JSONObject().apply {
                        put("id", cat.id)
                        put("title", cat.title)
                        put("words", JSONArray(cat.words))
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeCustomCategories(json: String): List<CustomCategoryData> = try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val wordsArr = obj.optJSONArray("words") ?: JSONArray()
                    val words = buildList {
                        for (j in 0 until wordsArr.length()) {
                            wordsArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                    if (words.isNotEmpty()) {
                        add(
                            CustomCategoryData(
                                id = obj.optString("id", "custom_$i"),
                                title = obj.optString("title", "قسم مخصص"),
                                words = words,
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
