package com.beka.notes.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.beka.notes.domain.AppFont
import com.beka.notes.domain.AppLanguage
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DataStoreSettingsRepositoryTest {
    private val store = object : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            return transform(data.value).also { data.value = it }
        }
    }

    @Test
    fun freshInstallUsesDefaultsAndSavedSettingsSurviveRepositoryRecreation() = runTest {
        val repository = DataStoreSettingsRepository(store)
        assertEquals(AppSettings(), repository.settings.first())

        val selected = AppSettings(AppLanguage.English, ThemeMode.Dark, AppFont.RobotoMono)
        repository.save(selected)

        assertEquals(selected, DataStoreSettingsRepository(store).settings.first())
    }

    @Test
    fun unknownFontFallsBackWithoutLosingLanguageOrTheme() = runTest {
        store.edit {
            it[stringPreferencesKey("language")] = "en"
            it[stringPreferencesKey("theme")] = "Light"
            it[stringPreferencesKey("font")] = "Unavailable"
        }

        val restored = DataStoreSettingsRepository(store).settings.first()

        assertEquals(AppSettings(AppLanguage.English, ThemeMode.Light, AppFont.Manrope), restored)
    }
}
