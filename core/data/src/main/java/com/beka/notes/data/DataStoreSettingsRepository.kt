package com.beka.notes.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.beka.notes.domain.AppFont
import com.beka.notes.domain.AppLanguage
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.SettingsRepository
import com.beka.notes.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class DataStoreSettingsRepository(
    private val store: DataStore<Preferences>,
) : SettingsRepository {
    private val languageKey = stringPreferencesKey("language")
    private val themeKey = stringPreferencesKey("theme")
    private val fontKey = stringPreferencesKey("font")
    private val defaults = AppSettings()

    override val settings: Flow<AppSettings> = store.data.map { preferences ->
        AppSettings(
            language = AppLanguage.entries.find { it.tag == preferences[languageKey] } ?: defaults.language,
            theme = ThemeMode.entries.find { it.name == preferences[themeKey] } ?: defaults.theme,
            font = AppFont.entries.find { it.name == preferences[fontKey] } ?: defaults.font,
        )
    }

    override suspend fun save(settings: AppSettings) {
        store.edit { preferences ->
            preferences[languageKey] = settings.language.tag
            preferences[themeKey] = settings.theme.name
            preferences[fontKey] = settings.font.name
        }
    }
}
