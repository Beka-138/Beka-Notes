package com.beka.notes.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.editor.navigation.EditorRoute
import com.beka.notes.editor.navigation.editorScreen
import com.beka.notes.notes.navigation.NotesRoute
import com.beka.notes.notes.navigation.notesScreen
import com.beka.notes.settings.navigation.SettingsRoute
import com.beka.notes.settings.navigation.settingsScreen
import java.util.UUID

private val slide = tween<IntOffset>(NotesMotion.Navigation)
private val fade = tween<Float>(NotesMotion.Navigation)
private val push = slideInHorizontally(slide) { it } togetherWith
        (slideOutHorizontally(slide) { -it / 3 } + fadeOut(fade, 0.85f))
private val pop = (slideInHorizontally(slide) { -it / 3 } + fadeIn(fade, 0.85f)) togetherWith
        slideOutHorizontally(slide) { it }

@Composable
internal fun AppNavigation() {
    val stack = rememberNavBackStack(NotesRoute)
    val back = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    NavDisplay(
        modifier = Modifier.fillMaxSize().background(NotesTheme.colors.background),
        backStack = stack,
        onBack = back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>(),
        ),
        transitionSpec = { push },
        popTransitionSpec = { pop },
        predictivePopTransitionSpec = { pop },
        entryProvider = entryProvider {
            notesScreen(onSettings = {
                if (stack.last() == NotesRoute) stack.add(SettingsRoute)
            }) { id, checklist ->
                if (stack.last() == NotesRoute) {
                    stack.add(EditorRoute(id ?: UUID.randomUUID().toString(), checklist))
                }
            }
            editorScreen(onBack = back)
            settingsScreen(onBack = back)
        },
    )
}
