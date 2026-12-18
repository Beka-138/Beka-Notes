package com.beka.notes.editor.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.beka.notes.editor.presentation.EditorScreen
import com.beka.notes.editor.store.EditorViewModel
import kotlinx.serialization.Serializable

@Serializable
data class EditorRoute(val id: String, val checklist: Boolean = false) : NavKey

fun EntryProviderScope<NavKey>.editorScreen(onBack: () -> Unit) {
    entry<EditorRoute> { route ->
        val viewModel = hiltViewModel<EditorViewModel, EditorViewModel.Factory>(
            creationCallback = { it.create(route) },
        )
        EditorScreen(viewModel, onBack)
    }
}
