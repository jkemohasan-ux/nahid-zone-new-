package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nahidZonePrefs by preferencesDataStore(name = "nahid_zone_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyLang = stringPreferencesKey("preferred_language")

    val languageFlow: Flow<AppLanguage?> = context.nahidZonePrefs.data.map { prefs ->
        prefs[keyLang]?.let { AppLanguage.fromRaw(it) }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.nahidZonePrefs.edit { prefs ->
            prefs[keyLang] = language.code
        }
    }
}
