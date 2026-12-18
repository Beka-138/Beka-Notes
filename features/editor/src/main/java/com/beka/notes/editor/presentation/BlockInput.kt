package com.beka.notes.editor.presentation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuKeys
import androidx.compose.foundation.text.contextmenu.modifier.filterTextContextMenuComponents
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.domain.NoteBlock
import com.beka.notes.domain.TextStyle as Mark
import com.beka.notes.editor.edit.Cursor
import com.beka.notes.editor.store.EditorEvent.Ui
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun BlockInput(
    block: NoteBlock,
    cursor: Cursor?,
    requestFocus: Boolean,
    onFocused: () -> Unit,
    onEvent: (Ui) -> Unit,
    style: TextStyle,
    modifier: Modifier = Modifier,
    decoration: @Composable (@Composable () -> Unit) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var ime by remember { mutableStateOf(TextFieldValue(block.text)) }
    val selection = cursor?.let { TextRange(it.start, it.end) } ?: ime.selection
    val value = TextFieldValue(
        text = block.text,
        selection = selection,
        composition = ime.composition.takeIf { focused && ime.text == block.text && ime.selection == selection },
    )
    val transformation = remember(block.spans) {
        VisualTransformation { original ->
            val styled = buildAnnotatedString {
                append(original)
                block.spans.forEach { span ->
                    val mark = when (span.style) {
                        Mark.Bold -> SpanStyle(fontWeight = FontWeight.Bold)
                        Mark.Italic -> SpanStyle(fontStyle = FontStyle.Italic)
                    }
                    addStyle(mark, span.start, span.end)
                }
            }
            TransformedText(styled, OffsetMapping.Identity)
        }
    }

    val reveal = remember { BringIntoViewRequester() }
    if (focused) RevealAboveKeyboard(reveal)

    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            focus.requestFocus()
            keyboard?.show()
            onFocused()
        }
    }
    BasicTextField(
        value = value,
        onValueChange = { changed ->
            ime = changed
            val range = changed.selection
            if (changed.text != block.text) {
                onEvent(Ui.Edit(block.id, changed.text, range.start, range.end))
            } else if (range != value.selection) {
                onEvent(Ui.Select(block.id, range.start, range.end))
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(reveal)
            .filterTextContextMenuComponents { it.key != TextContextMenuKeys.AutofillKey }
            .focusRequester(focus)
            .onFocusChanged {
                focused = it.isFocused
                if (focused && cursor == null) {
                    onEvent(Ui.Select(block.id, value.selection.start, value.selection.end))
                }
            }
            .onPreviewKeyEvent {
                if (it.key == Key.Backspace && it.type == KeyEventType.KeyDown && value.selection == TextRange.Zero) {
                    onEvent(Ui.Backspace)
                    true
                } else false
            },
        textStyle = style,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        visualTransformation = transformation,
        cursorBrush = SolidColor(NotesTheme.colors.primary),
        decorationBox = decoration,
    )
}

// BasicTextField can stop once the caret is visible. After IME resize, reveal the
// entire decorated field. Leaving focus cancels the request, including a pending frame.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RevealAboveKeyboard(requester: BringIntoViewRequester) {
    val density = LocalDensity.current
    val ime = WindowInsets.ime
    val target = WindowInsets.imeAnimationTarget
    LaunchedEffect(requester, density, ime, target) {
        snapshotFlow {
            val height = ime.getBottom(density)
            height.takeIf { it > 0 && it == target.getBottom(density) }
        }.collectLatest { height ->
            if (height != null) {
                withFrameNanos { }
                requester.bringIntoView()
            }
        }
    }
}
