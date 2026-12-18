package com.beka.notes.settings.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.fontFamily
import com.beka.notes.domain.AppFont
import com.beka.notes.settings.R

internal fun LazyListScope.fontSection(font: AppFont, onSelect: (AppFont) -> Unit) {
    item(key = "font") {
        SettingsGroup(
            title = R.string.settings_font,
            options = AppFont.entries,
            selected = font,
            onSelect = onSelect,
            label = { option ->
                when (option) {
                    AppFont.System -> R.string.settings_font_system
                    AppFont.Manrope -> R.string.settings_font_manrope
                    AppFont.NotoSerif -> R.string.settings_font_noto_serif
                    AppFont.RobotoMono -> R.string.settings_font_roboto_mono
                }
            },
            family = { fontFamily(it) },
        )
    }
}

@Preview
@Composable
private fun FontPreview() = BekaNotesTheme {
    LazyColumn { fontSection(AppFont.Manrope) {} }
}
