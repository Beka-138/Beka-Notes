package com.beka.notes.editor.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.component.FadingBottomBar
import com.beka.notes.designsystem.component.FadingTopBar
import com.beka.notes.designsystem.component.FloatingGroup
import com.beka.notes.designsystem.component.NoteIconButton
import com.beka.notes.designsystem.component.ToolButton
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.TextStyle
import com.beka.notes.editor.R
import com.beka.notes.editor.edit.Cursor
import com.beka.notes.editor.edit.Document
import com.beka.notes.editor.edit.activeStyles
import com.beka.notes.editor.store.EditorEvent.Ui
import com.beka.notes.editor.store.EditorState

@Composable
internal fun EditorTopBar(state: EditorState, editing: Boolean, onDone: () -> Unit, onEvent: (Ui) -> Unit) {
    FadingTopBar(NotesTheme.colors.surface) {
        FloatingGroup(Modifier.align(Alignment.CenterStart)) {
            NoteIconButton(Icons.drawable.ic_back_24, stringResource(R.string.editor_back), { onEvent(Ui.Close) })
        }
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            FloatingGroup {
                NoteIconButton(
                    iconId = Icons.drawable.ic_undo_24,
                    label = stringResource(R.string.editor_undo),
                    onClick = { onEvent(Ui.Undo) },
                    enabled = state.undo.isNotEmpty(),
                )
                NoteIconButton(
                    iconId = Icons.drawable.ic_redo_24,
                    label = stringResource(R.string.editor_redo),
                    onClick = { onEvent(Ui.Redo) },
                    enabled = state.redo.isNotEmpty(),
                )
            }
            AnimatedVisibility(editing) {
                Box(Modifier.padding(start = Keyline.gap)) {
                    NoteIconButton(Icons.drawable.ic_check_24, stringResource(R.string.editor_done), onDone, filled = true)
                }
            }
        }
    }
}

@Composable
internal fun EditorBottomBar(document: Document, onEvent: (Ui) -> Unit, modifier: Modifier = Modifier) {
    val kind = document.activeBlock.kind
    val styles = document.activeStyles()
    FadingBottomBar(NotesTheme.colors.surface, modifier) {
        FloatingGroup {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ToolButton(
                    label = stringResource(R.string.editor_heading),
                    onClick = { onEvent(Ui.ChangeKind(BlockKind.Heading)) },
                    active = kind == BlockKind.Heading,
                ) {
                    Icon(painterResource(Icons.drawable.ic_heading_24), null)
                }
                ToolButton(
                    label = stringResource(R.string.editor_checklist),
                    onClick = { onEvent(Ui.ChangeKind(BlockKind.Checklist)) },
                    active = kind == BlockKind.Checklist,
                ) { Icon(painterResource(Icons.drawable.ic_checklist_24), null) }

                VerticalDivider(Modifier.padding(horizontal = 4.dp).height(22.dp), color = NotesTheme.colors.outlineVariant)
                ToolButton(
                    label = stringResource(R.string.editor_bold),
                    onClick = { onEvent(Ui.Format(TextStyle.Bold)) },
                    active = TextStyle.Bold in styles,
                ) {
                    Icon(painterResource(Icons.drawable.ic_bold_24), null)
                }
                ToolButton(
                    label = stringResource(R.string.editor_italic),
                    onClick = { onEvent(Ui.Format(TextStyle.Italic)) },
                    active = TextStyle.Italic in styles,
                ) {
                    Icon(painterResource(Icons.drawable.ic_italic_24), null)
                }
            }
        }
    }
}

@Preview
@Composable
private fun ToolsPreview() = BekaNotesTheme {
    EditorBottomBar(Document(listOf(NoteBlock(1, kind = BlockKind.Checklist)), Cursor(1, 0)), {})
}
