package com.beka.notes.editor.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beka.notes.designsystem.component.NotesLayout
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.editor.store.EditorEffect
import com.beka.notes.editor.store.EditorEvent.Ui
import com.beka.notes.editor.store.EditorState
import com.beka.notes.editor.store.EditorViewModel
import com.beka.notes.presentation.ObserveEffects

@Composable
internal fun EditorScreen(viewModel: EditorViewModel, onBack: () -> Unit) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    var focusTarget by remember { mutableStateOf<Long?>(null) }

    ObserveEffects(viewModel.store.effects) { effect ->
        when (effect) {
            is EditorEffect.Focus -> focusTarget = effect.id
            EditorEffect.Close -> {
                focus.clearFocus()
                onBack()
            }
        }
    }
    BackHandler(enabled = state.saving) { viewModel.store.dispatch(Ui.Close) }
    EditorUi(state, focusTarget, { focusTarget = null }, viewModel.store::dispatch)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorUi(
    state: EditorState,
    focusTarget: Long?,
    onFocused: () -> Unit,
    onEvent: (Ui) -> Unit,
) {
    val doc = state.document
    val list = rememberLazyListState()
    val focus = LocalFocusManager.current
    LaunchedEffect(focusTarget) {
        val id = focusTarget ?: return@LaunchedEffect
        val index = doc?.blocks?.indexOfFirst { it.id == id } ?: return@LaunchedEffect
        if (index >= 0 && list.layoutInfo.visibleItemsInfo.none { it.key == id }) {
            list.animateScrollToItem(index + 1)
        }
    }

    NotesLayout(
        background = NotesTheme.colors.surface,
        topBar = { EditorTopBar(state, WindowInsets.isImeVisible, { focus.clearFocus() }, onEvent) },
        bottomBar = {
            AnimatedVisibility(doc != null) {
                if (doc != null) EditorBottomBar(doc, onEvent)
            }
        },
    ) { padding ->
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
        ) {
            if (doc != null) {
                noteMetadata(state.updatedAt, doc.blocks)
                noteBlocks(doc, focusTarget, onFocused, onEvent)
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun EditorPreview() = BekaNotesTheme {
    EditorUi(EditorState(document = previewDocument), null, {}, {})
}
