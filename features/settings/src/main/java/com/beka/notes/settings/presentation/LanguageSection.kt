package com.beka.notes.settings.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.domain.AppLanguage
import com.beka.notes.settings.R

internal fun LazyListScope.languageSection(language: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    item(key = "language") {
        SettingsGroup(
            title = R.string.settings_language,
            options = AppLanguage.entries,
            selected = language,
            onSelect = onSelect,
            label = { option ->
                when (option) {
                    AppLanguage.Russian -> R.string.settings_language_ru
                    AppLanguage.English -> R.string.settings_language_en
                }
            },
        )
    }
}

@Preview
@Composable
private fun LanguagePreview() = BekaNotesTheme {
    LazyColumn { languageSection(AppLanguage.Russian) {} }
}
