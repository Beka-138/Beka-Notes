package com.beka.notes.editor.presentation

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.domain.Note
import com.beka.notes.domain.NotesRepository
import com.beka.notes.editor.navigation.EditorRoute
import com.beka.notes.editor.store.EditorViewModel
import kotlinx.coroutines.flow.emptyFlow

// Use the same edge-to-edge window and adjustResize policy as MainActivity.
@Suppress("DEPRECATION")
internal fun ComponentActivity.prepareEditorWindow() {
    enableEdgeToEdge()
    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
}

@Composable
internal fun TestEditor(note: Note? = null, checklist: Boolean = false) {
    val model = viewModel {
        EditorViewModel(EditorRoute(note?.id ?: "test", checklist), object : NotesRepository {
            override fun observeNotes() = emptyFlow<List<Note>>()
            override suspend fun getNote(id: String) = note
            override suspend fun save(note: Note) = Unit
        })
    }
    BekaNotesTheme { EditorScreen(model, onBack = {}) }
}
