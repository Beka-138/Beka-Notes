package com.beka.notes.settings.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.domain.ThemeMode
import com.beka.notes.settings.R

internal fun LazyListScope.themeSection(theme: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    item(key = "theme") {
        SettingsGroup(
            title = R.string.settings_theme,
            options = ThemeMode.entries,
            selected = theme,
            onSelect = onSelect,
            label = { option ->
                when (option) {
                    ThemeMode.System -> R.string.settings_theme_system
                    ThemeMode.Light -> R.string.settings_theme_light
                    ThemeMode.Dark -> R.string.settings_theme_dark
                }
            },
        )
    }
}

@Preview
@Composable
private fun ThemePreview() = BekaNotesTheme {
    LazyColumn { themeSection(ThemeMode.System) {} }
}
