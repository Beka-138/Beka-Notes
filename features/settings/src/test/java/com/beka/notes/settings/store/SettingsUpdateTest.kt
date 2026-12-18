package com.beka.notes.settings.store

import com.beka.notes.domain.AppFont
import com.beka.notes.domain.AppLanguage
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.ThemeMode
import com.beka.notes.settings.store.SettingsEvent.Internal
import com.beka.notes.settings.store.SettingsEvent.Ui
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUpdateTest {
    private val reducer = SettingsUpdate()

    @Test
    fun selectingAnExistingPreferenceDoesNotSave() {
        val settings = AppSettings(AppLanguage.English, ThemeMode.Dark, AppFont.NotoSerif)
        val loaded = reducer.update(SettingsState(), Internal.Loaded(settings))

        assertEquals(settings, loaded.state.settings)
        assertTrue(reducer.update(loaded.state, Ui.Language(settings.language)).commands.isEmpty())
        assertTrue(reducer.update(loaded.state, Ui.Theme(settings.theme)).commands.isEmpty())
        assertTrue(reducer.update(loaded.state, Ui.Font(settings.font)).commands.isEmpty())
        assertEquals(listOf(SettingsEffect.Close), reducer.update(loaded.state, Ui.Close).effects)
    }

    @Test
    fun quickChangesSaveOneCompleteSnapshotAndBackWaitsForItsWrite() {
        val initial = SettingsState(settings = AppSettings())
        val language = reducer.update(initial, Ui.Language(AppLanguage.English))
        val theme = reducer.update(language.state, Ui.Theme(ThemeMode.Dark))
        val font = reducer.update(theme.state, Ui.Font(AppFont.RobotoMono))
        val latest = AppSettings(AppLanguage.English, ThemeMode.Dark, AppFont.RobotoMono)

        assertEquals(latest, font.state.settings)
        assertEquals(listOf(SettingsCommand.Save(3, latest)), font.commands)

        val waiting = reducer.update(font.state, Ui.Close)
        assertTrue(waiting.effects.isEmpty())
        assertTrue(waiting.state.closing)
        val stale = reducer.update(waiting.state, Internal.Saved(1))
        assertEquals(waiting.state, stale.state)
        assertTrue(stale.effects.isEmpty())
        val saved = reducer.update(stale.state, Internal.Saved(3))
        assertFalse(saved.state.saving)
        assertEquals(listOf(SettingsEffect.Close), saved.effects)
    }
}
