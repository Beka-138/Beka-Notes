package com.beka.notes.settings.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.domain.AppFont
import com.beka.notes.domain.AppLanguage
import com.beka.notes.domain.AppSettings
import com.beka.notes.domain.SettingsRepository
import com.beka.notes.domain.ThemeMode
import com.beka.notes.settings.BuildConfig
import com.beka.notes.settings.store.SettingsViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsLanguageTest {
    @get:Rule val compose = createComposeRule()

    private val saved = MutableStateFlow(AppSettings())
    private var writes = 0

    private fun open(
        initial: AppSettings = AppSettings(),
        modifier: Modifier = Modifier,
        beforeSave: suspend () -> Unit = {},
        onBack: () -> Unit = {},
    ) {
        saved.value = initial
        val repository = object : SettingsRepository {
            override val settings = saved
            override suspend fun save(settings: AppSettings) {
                writes++
                beforeSave()
                saved.value = settings
            }
        }
        compose.setContent {
            val model = viewModel { SettingsViewModel(repository) }
            val settings by saved.collectAsState()
            DeviceConfigurationOverride(DeviceConfigurationOverride.Locales(LocaleList(settings.language.tag))) {
                BekaNotesTheme(font = settings.font, darkTheme = settings.theme == ThemeMode.Dark) {
                    Box(modifier) { SettingsScreen(onBack, model) }
                }
            }
        }
        compose.onNodeWithText("English").assertIsDisplayed()
    }

    @Test
    fun footerAtEndShowsTheBuildAndLocalizedCredits() {
        open(modifier = Modifier.height(380.dp))
        val list = compose.onNode(hasScrollAction())
        val version = "Beka Notes ${BuildConfig.APP_VERSION} · "
        list.performScrollToNode(hasText("Собрано из «а ещё сделай…»"))
        compose.onNodeWithText(version + "сборка ${BuildConfig.APP_BUILD}").assertIsDisplayed()
        list.performScrollToNode(hasText("English"))
        compose.onNodeWithText("English").performClick()
        list.performScrollToNode(hasText("Built one “just one more thing” at a time."))
        compose.onNodeWithText(version + "build ${BuildConfig.APP_BUILD}").assertIsDisplayed()
    }

    @Test
    fun languagesUpdateTheVisibleStringsAndRadioSelectionInPlace() {
        open()
        compose.onNodeWithText("Русский").assertIsSelected()
        compose.onNodeWithText("English").performClick().assertIsSelected()
        compose.onNodeWithText("Русский").assertIsNotSelected()
        compose.onNodeWithText("Language").assertIsDisplayed()
        compose.onNodeWithText("Theme").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back to notes").assertIsDisplayed()
        compose.onNodeWithText("Настройки").assertDoesNotExist()

        compose.onNodeWithText("Русский").performClick().assertIsSelected()
        compose.onNodeWithText("English").assertIsNotSelected()
        compose.onNodeWithText("Язык").assertIsDisplayed()
        compose.onNodeWithText("Тема").assertIsDisplayed()
        compose.onNodeWithContentDescription("К заметкам").assertIsDisplayed()
        compose.onNodeWithText("Settings").assertDoesNotExist()
    }

    @Test
    fun bothTitlesStayCenteredDuringTheFadeAndAfterTheWiderTextDisappears() {
        open()
        val center = bounds("Настройки").center
        fun assertCentered(title: String) {
            val current = bounds(title).center
            assertEquals(title, center.x, current.x, 1f)
            assertEquals(title, center.y, current.y, 1f)
        }

        compose.mainClock.autoAdvance = false
        for (language in listOf("English", "Русский")) {
            compose.onNodeWithText(language).performClick()
            compose.mainClock.advanceTimeBy(NotesMotion.Standard / 2L)
            assertCentered("Настройки")
            assertCentered("Settings")
            compose.mainClock.advanceTimeBy(NotesMotion.Standard.toLong())
            assertCentered(if (language == "English") "Settings" else "Настройки")
        }
    }

    @Test
    fun changingLanguageAfterScrollingPreservesTheRowAndSectionPositions() {
        open(modifier = Modifier.height(380.dp))
        val beforeScroll = bounds("English")
        val shift = with(compose.density) { 16.dp.toPx() }
        compose.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, shift) }
        val row = bounds("English")
        val section = bounds("Тема").topLeft
        assertTrue(row.top < beforeScroll.top)

        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("English").performClick()
        repeat(4) {
            compose.mainClock.advanceTimeBy(NotesMotion.Standard / 3L)
            assertEquals(row, bounds("English"))
            assertEquals(section, bounds("Theme").topLeft)
        }
    }

    @Test
    fun repeatedReversalsBeforeTheFadeEndsLeaveOnlyTheLatestTranslation() {
        open()
        compose.mainClock.autoAdvance = false
        for (language in listOf("English", "Русский", "English")) {
            compose.onNodeWithText(language).performClick()
            compose.mainClock.advanceTimeBy(NotesMotion.Standard / 3L)
            compose.onNodeWithText(language).assertIsSelected()
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Settings").assertIsDisplayed()
        compose.onNodeWithText("Настройки").assertDoesNotExist()
        compose.onNodeWithText("Язык").assertDoesNotExist()
        compose.onNodeWithText("Русский").assertIsNotSelected()
        assertEquals(AppLanguage.English, saved.value.language)
    }

    @Test
    fun reselectingTheCurrentLanguageDoesNotWriteAndSwitchingPreservesOtherPreferences() {
        val initial = AppSettings(AppLanguage.English, ThemeMode.Dark, AppFont.NotoSerif)
        open(initial)
        compose.onNodeWithText("English").performClick()
        compose.runOnIdle { assertEquals(0, writes) }
        compose.onNodeWithText("Русский").performClick()
        compose.onNodeWithText("Тёмная").assertIsSelected()
        compose.runOnIdle {
            assertEquals(initial.copy(language = AppLanguage.Russian), saved.value)
            assertEquals(1, writes)
        }
    }

    @Test
    fun backDuringALanguageSaveWaitsForTheWrite() {
        val release = CompletableDeferred<Unit>()
        val departures = mutableListOf<AppLanguage>()
        open(beforeSave = { release.await() }, onBack = { departures += saved.value.language })
        compose.onNodeWithText("English").performClick()
        compose.onNodeWithContentDescription("К заметкам").performClick()
        compose.runOnIdle {
            assertTrue(departures.isEmpty())
            release.complete(Unit)
        }
        compose.runOnIdle { assertEquals(listOf(AppLanguage.English), departures) }
    }

    private fun bounds(text: String) =
        compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
}
