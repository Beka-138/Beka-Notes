package com.beka.notes.notes.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beka.notes.designsystem.component.FadingTopBar
import com.beka.notes.designsystem.component.FloatingGroup
import com.beka.notes.designsystem.component.NoteIconButton
import com.beka.notes.designsystem.component.NotesLayout
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.notes.R
import com.beka.notes.notes.store.NotesEffect
import com.beka.notes.notes.store.NotesEvent.Ui
import com.beka.notes.notes.store.NotesState
import com.beka.notes.notes.store.NotesViewModel
import com.beka.notes.notes.store.sections
import com.beka.notes.presentation.ObserveEffects
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun NotesScreen(
    onOpen: (String?, Boolean) -> Unit,
    onSettings: () -> Unit,
    viewModel: NotesViewModel = hiltViewModel(),
) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val focus = LocalFocusManager.current
    ObserveEffects(viewModel.store.effects) {
        focus.clearFocus()
        when (it) {
            is NotesEffect.Editor -> onOpen(it.id, it.checklist)
            NotesEffect.Settings -> onSettings()
        }
    }
    NotesUi(state) { event ->
        // NavDisplay keeps the list clickable during transitions while ObserveEffects is paused.
        if (event is Ui.Search || lifecycle.currentState == Lifecycle.State.RESUMED) {
            viewModel.store.dispatch(event)
        }
    }
}

@Composable
private fun NotesUi(state: NotesState, onEvent: (Ui) -> Unit) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val locale = LocalConfiguration.current.locales[0]
    val sections = remember(state, zone, today, locale) { state.sections(today, zone, locale) }
    val list = rememberLazyListState()
    val colors = NotesTheme.colors
    val collapsed by remember {
        derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 32 }
    }
    val titleScale by animateFloatAsState(if (collapsed) 0.72f else 1f, label = "title")

    LaunchedEffect(state.query) {
        if (state.query.isNotEmpty()) list.animateScrollToItem(0)
    }
    NotesLayout(
        background = colors.background,
        horizontal = Keyline.screen,
        topBar = {
            FadingTopBar(colors.background) {
                Text(
                    text = stringResource(R.string.notes_title),
                    modifier = Modifier.align(Alignment.CenterStart).graphicsLayer {
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                        scaleX = titleScale
                        scaleY = titleScale
                    },
                    style = NotesTheme.type.displaySmall,
                    color = colors.onBackground,
                )
                FloatingGroup(Modifier.align(Alignment.CenterEnd)) {
                    NoteIconButton(
                        Icons.drawable.ic_checklist_24,
                        stringResource(R.string.notes_checklist),
                        { onEvent(Ui.New(true)) },
                    )
                    NoteIconButton(
                        Icons.drawable.ic_settings_24,
                        stringResource(R.string.notes_settings),
                        { onEvent(Ui.Settings) },
                    )
                }
            }
        },
        bottomBar = { NotesBottomBar(state.query, onEvent) },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = list,
                contentPadding = padding,
            ) {
                sections.forEach { (period, rows) ->
                    noteSection(period, rows) { onEvent(Ui.Open(it)) }
                }
            }
            AnimatedVisibility(state.notes != null && sections.isEmpty(), Modifier.align(Alignment.Center)) {
                AnimatedContent(state.query.isNotBlank(), label = "empty search") { searching ->
                    EmptyNotes(searching)
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun EmptyPreview() = BekaNotesTheme { NotesUi(NotesState(notes = emptyList())) {} }
