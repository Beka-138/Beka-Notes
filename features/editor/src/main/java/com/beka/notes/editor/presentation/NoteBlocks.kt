package com.beka.notes.editor.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.component.NoteCheck
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.domain.BlockKind
import com.beka.notes.domain.NoteBlock
import com.beka.notes.editor.R
import com.beka.notes.editor.edit.Cursor
import com.beka.notes.editor.edit.Document
import com.beka.notes.editor.store.EditorEvent.Ui

// The list accounts for both overlaid bars. The field's own scroller has no overlays.
private val FieldScrollSpec = object : BringIntoViewSpec {}

@OptIn(ExperimentalFoundationApi::class)
internal fun LazyListScope.noteBlocks(
    doc: Document,
    focusTarget: Long?,
    onFocused: () -> Unit,
    onEvent: (Ui) -> Unit,
) {
    items(doc.blocks, key = NoteBlock::id, contentType = { "block" }) { block ->
        CompositionLocalProvider(LocalBringIntoViewSpec provides FieldScrollSpec) {
            BlockRow(
                block = block,
                cursor = doc.cursor.takeIf { it.id == block.id },
                requestFocus = block.id == focusTarget,
                onFocused = onFocused,
                onEvent = onEvent,
                modifier = Modifier.animateItem(placementSpec = tween(NotesMotion.Navigation)),
            )
        }
    }
}

@Composable
private fun BlockRow(
    block: NoteBlock,
    cursor: Cursor?,
    requestFocus: Boolean,
    onFocused: () -> Unit,
    onEvent: (Ui) -> Unit,
    modifier: Modifier = Modifier,
) {
    val task = block.kind == BlockKind.Checklist
    val type = NotesTheme.type
    val level by animateFloatAsState(
        when (block.kind) {
            BlockKind.Title -> 2f
            BlockKind.Heading -> 1f
            else -> 0f
        },
        tween(NotesMotion.Standard),
        label = "paragraph style",
    )
    val style = if (level > 1f) {
        lerp(type.headlineSmall, type.headlineLarge, level - 1f)
    } else {
        lerp(type.bodyLarge, type.headlineSmall, level)
    }
    val tint by animateColorAsState(
        if (block.checked) NotesTheme.colors.onSurfaceVariant else NotesTheme.colors.onSurface,
        label = "completed",
    )
    val label = stringResource(
        when (block.kind) {
            BlockKind.Title -> R.string.editor_title
            BlockKind.Heading -> R.string.editor_heading
            BlockKind.Checklist -> R.string.editor_task
            BlockKind.Text -> R.string.editor_text
        },
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(start = 10.dp, end = Keyline.screen),
    ) {
        AnimatedVisibility(
            visible = task,
            enter = expandHorizontally() + fadeIn(),
            exit = shrinkHorizontally() + fadeOut(),
        ) {
            NoteCheck(
                checked = block.checked,
                label = stringResource(R.string.editor_check, block.text.ifBlank { label }),
                onToggle = { onEvent(Ui.ToggleCheck(block.id)) },
            )
        }
        val vertical by animateDpAsState(
            when (block.kind) {
                BlockKind.Title -> 5.dp
                BlockKind.Heading -> 8.dp
                BlockKind.Checklist -> 12.dp
                BlockKind.Text -> 3.dp
            },
            tween(NotesMotion.Standard),
            label = "paragraph spacing",
        )
        val indent by animateDpAsState(if (task) 0.dp else 12.dp, label = "indent")
        BlockInput(
            modifier = Modifier.weight(1f).padding(start = indent),
            block = block,
            cursor = cursor,
            requestFocus = requestFocus,
            onFocused = onFocused,
            onEvent = onEvent,
            style = style.copy(color = tint),
            decoration = { input ->
                Box(Modifier.fillMaxWidth().padding(vertical = vertical)) {
                    if (block.text.isEmpty() && (block.kind != BlockKind.Text || cursor != null)) {
                        Text(label, style = style, color = NotesTheme.colors.outline)
                    }
                    input()
                }
            },
        )
    }
}

internal val previewDocument = Document(
    blocks = listOf(
        NoteBlock(0, "Поездка на Байкал", BlockKind.Title),
        NoteBlock(1, "Выехать из Иркутска в субботу утром."),
        NoteBlock(2, "Что взять", BlockKind.Heading),
        NoteBlock(3, "Термос и чай", BlockKind.Checklist),
        NoteBlock(4, "Фотоаппарат", BlockKind.Checklist),
        NoteBlock(5, "Тёплые перчатки", BlockKind.Checklist, checked = true),
    ),
    cursor = Cursor(3, 0),
)

@Preview
@Composable
private fun BlocksPreview() = BekaNotesTheme {
    LazyColumn { noteBlocks(previewDocument, null, {}, {}) }
}
