package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sabziPrefs by preferencesDataStore(name = "sabzisetu_prefs")

data class SessionState(
    val languageChosen: Boolean = false,
    val lang: AppLang = AppLang.HI,
    val currentUserId: String? = null,
)

class SessionStore(private val context: Context) {
    private val keyLangChosen = booleanPreferencesKey("lang_chosen")
    private val keyLang = stringPreferencesKey("app_lang")
    private val keyUserId = stringPreferencesKey("current_user_id")

    val sessionFlow: Flow<SessionState> = context.sabziPrefs.data.map { prefs ->
        val langStr = prefs[keyLang] ?: AppLang.HI.name
        val lang = runCatching { AppLang.valueOf(langStr) }.getOrDefault(AppLang.HI)
        SessionState(
            languageChosen = prefs[keyLangChosen] ?: false,
            lang = lang,
            currentUserId = prefs[keyUserId],
        )
    }

    suspend fun setLanguage(lang: AppLang) {
        context.sabziPrefs.edit { prefs ->
            prefs[keyLang] = lang.name
            prefs[keyLangChosen] = true
        }
    }

    suspend fun setCurrentUser(userId: String?) {
        context.sabziPrefs.edit { prefs ->
            if (userId == null) prefs.remove(keyUserId) else prefs[keyUserId] = userId
        }
    }
}
