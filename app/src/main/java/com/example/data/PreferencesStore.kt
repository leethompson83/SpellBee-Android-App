package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.spellBeeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "spellbee_prefs"
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val SLOW_SPEECH_MODE = booleanPreferencesKey("slow_speech_mode")
        val HAS_SEEDED_STARTERS = booleanPreferencesKey("has_seeded_starters")
        val BOARD_THEME_ID = stringPreferencesKey("board_theme_id")
    }

    val hasPinSet: Flow<Boolean> = context.spellBeeDataStore.data.map { prefs ->
        !prefs[Keys.PARENT_PIN_HASH].isNullOrEmpty()
    }

    val isSlowSpeech: Flow<Boolean> = context.spellBeeDataStore.data.map { prefs ->
        prefs[Keys.SLOW_SPEECH_MODE] ?: false
    }

    val boardThemeId: Flow<String> = context.spellBeeDataStore.data.map { prefs ->
        prefs[Keys.BOARD_THEME_ID] ?: BoardTheme.SUNNY_MEADOW.id
    }

    suspend fun savePin(pin: String) {
        val hash = sha256(pin)
        context.spellBeeDataStore.edit { prefs ->
            prefs[Keys.PARENT_PIN_HASH] = hash
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val savedHash = context.spellBeeDataStore.data.first()[Keys.PARENT_PIN_HASH]
            ?: return false
        return savedHash == sha256(pin)
    }

    suspend fun setSlowSpeech(enabled: Boolean) {
        context.spellBeeDataStore.edit { prefs ->
            prefs[Keys.SLOW_SPEECH_MODE] = enabled
        }
    }

    suspend fun setBoardThemeId(themeId: String) {
        context.spellBeeDataStore.edit { prefs ->
            prefs[Keys.BOARD_THEME_ID] = themeId
        }
    }

    suspend fun hasSeededStarters(): Boolean {
        return context.spellBeeDataStore.data.first()[Keys.HAS_SEEDED_STARTERS] ?: false
    }

    suspend fun markStartersSeeded() {
        context.spellBeeDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_STARTERS] = true
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("spellbee_pin_v1:$input".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
