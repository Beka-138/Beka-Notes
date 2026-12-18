package com.beka.notes.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.settings.BuildConfig
import com.beka.notes.settings.R

internal fun LazyListScope.settingsFooter() {
    item(key = "footer") {
        Column(
            modifier = Modifier.padding(bottom = Keyline.inset),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val centered = Modifier.fillMaxWidth().wrapContentWidth()
            SettingsLabel(
                text = stringResource(R.string.settings_version, BuildConfig.APP_VERSION, BuildConfig.APP_BUILD),
                style = NotesTheme.type.labelMedium,
                color = NotesTheme.colors.onSurfaceVariant,
                textModifier = centered,
            )
            SettingsLabel(
                text = stringResource(R.string.settings_credits),
                style = NotesTheme.type.bodySmall,
                color = NotesTheme.colors.onSurfaceVariant,
                textModifier = centered,
            )
        }
    }
}

@Preview
@Composable
private fun SettingsFooterPreview() = BekaNotesTheme {
    LazyColumn { settingsFooter() }
}
