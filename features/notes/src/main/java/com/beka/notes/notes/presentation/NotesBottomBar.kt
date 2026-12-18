package com.beka.notes.notes.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.component.FadingBottomBar
import com.beka.notes.designsystem.component.FloatingGroup
import com.beka.notes.designsystem.component.NoteIconButton
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.notes.R
import com.beka.notes.notes.store.NotesEvent.Ui

@Composable
internal fun NotesBottomBar(query: String, onEvent: (Ui) -> Unit, modifier: Modifier = Modifier) {
    val colors = NotesTheme.colors
    val focus = LocalFocusManager.current
    FadingBottomBar(colors.background, modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingGroup(Modifier.weight(1f).height(54.dp)) {
                BasicTextField(
                    value = query,
                    onValueChange = { onEvent(Ui.Search(it)) },
                    modifier = Modifier.weight(1f),
                    textStyle = NotesTheme.type.bodyLarge.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                    decorationBox = { input ->
                        Row(
                            modifier = Modifier.height(54.dp).padding(start = Keyline.inset, end = Keyline.gap),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Keyline.gap),
                        ) {
                            Icon(painterResource(Icons.drawable.ic_search_24), null, Modifier.size(21.dp), tint = colors.onSurfaceVariant)
                            Box(modifier = Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        stringResource(R.string.notes_search),
                                        style = NotesTheme.type.bodyLarge,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                input()
                            }
                        }
                    },
                )
                AnimatedVisibility(query.isNotEmpty()) {
                    NoteIconButton(Icons.drawable.ic_close_24, stringResource(R.string.notes_clear), { onEvent(Ui.Search("")) })
                }
            }
            NoteIconButton(
                iconId = Icons.drawable.ic_compose_24,
                label = stringResource(R.string.notes_new),
                onClick = { onEvent(Ui.New(false)) },
                modifier = Modifier.size(56.dp),
                filled = true,
            )
        }
    }
}

@Preview
@Composable
private fun BarPreview() = BekaNotesTheme { NotesBottomBar("", {}) }
