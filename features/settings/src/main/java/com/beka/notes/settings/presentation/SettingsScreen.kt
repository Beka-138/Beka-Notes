package com.beka.notes.settings.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.component.FadingTopBar
import com.beka.notes.designsystem.component.FloatingGroup
import com.beka.notes.designsystem.component.NoteIconButton
import com.beka.notes.designsystem.component.NotesLayout
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.domain.AppSettings
import com.beka.notes.presentation.ObserveEffects
import com.beka.notes.settings.R
import com.beka.notes.settings.store.SettingsEffect
import com.beka.notes.settings.store.SettingsEvent.Ui
import com.beka.notes.settings.store.SettingsViewModel

@Composable
internal fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    ObserveEffects(viewModel.store.effects) { effect ->
        when (effect) {
            SettingsEffect.Close -> onBack()
        }
    }
    BackHandler(enabled = state.saving) { viewModel.store.dispatch(Ui.Close) }
    SettingsUi(state.settings, viewModel.store::dispatch)
}

@Composable
private fun SettingsUi(settings: AppSettings?, onEvent: (Ui) -> Unit) {
    val colors = NotesTheme.colors
    NotesLayout(
        background = colors.background,
        horizontal = Keyline.screen,
        topBar = {
            FadingTopBar(colors.background) {
                FloatingGroup(Modifier.align(Alignment.CenterStart)) {
                    NoteIconButton(Icons.drawable.ic_back_24, stringResource(R.string.settings_back), { onEvent(Ui.Close) })
                }
                SettingsLabel(
                    text = stringResource(R.string.settings_title),
                    style = NotesTheme.type.titleLarge,
                    color = colors.onBackground,
                    modifier = Modifier.padding(horizontal = Keyline.control),
                    // Center each translation independently while both are visible in Crossfade.
                    textModifier = Modifier.fillMaxWidth().wrapContentWidth(),
                )
            }
        },
        bottomBar = { Spacer(Modifier.navigationBarsPadding()) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(Keyline.screen),
        ) {
            if (settings != null) {
                languageSection(settings.language) { onEvent(Ui.Language(it)) }
                themeSection(settings.theme) { onEvent(Ui.Theme(it)) }
                fontSection(settings.font) { onEvent(Ui.Font(it)) }
                settingsFooter()
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SettingsPreview() = BekaNotesTheme { SettingsUi(AppSettings()) {} }
