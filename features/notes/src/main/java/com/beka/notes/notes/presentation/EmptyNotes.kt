package com.beka.notes.notes.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.notes.R

@Composable
internal fun EmptyNotes(searching: Boolean) {
    val colors = NotesTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (searching) {
            Icon(painterResource(Icons.drawable.ic_search_24), null, Modifier.size(48.dp), tint = colors.outline)
        } else {
            Icon(painterResource(Icons.drawable.ic_empty_notes), null, tint = Color.Unspecified)
        }
        Text(
            text = stringResource(if (searching) R.string.notes_empty_search else R.string.notes_empty),
            style = NotesTheme.type.titleLarge,
            color = colors.onBackground,
        )
    }
}

@Preview
@Composable
private fun EmptyPreview() = BekaNotesTheme { EmptyNotes(false) }
