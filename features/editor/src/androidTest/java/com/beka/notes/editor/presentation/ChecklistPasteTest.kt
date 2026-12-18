package com.beka.notes.editor.presentation

import android.content.ClipData
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuKeys
import androidx.compose.foundation.text.contextmenu.provider.LocalTextContextMenuToolbarProvider
import androidx.compose.foundation.text.contextmenu.provider.TextContextMenuDataProvider
import androidx.compose.foundation.text.contextmenu.provider.TextContextMenuProvider
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.AndroidClipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.platform.app.InstrumentationRegistry
import com.beka.notes.editor.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class ChecklistPasteTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun chooseChecklistThenPasteFromEmptyField() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val menu = object : TextContextMenuProvider {
            var keys: List<Any>? = null
            override suspend fun showTextContextMenu(dataProvider: TextContextMenuDataProvider) {
                keys = dataProvider.data().components.map { it.key }
            }
        }
        compose.setContent {
            val system = LocalClipboard.current as AndroidClipboard
            val clipboard = remember(system) {
                object : AndroidClipboard by system {
                    override suspend fun getClipEntry() = ClipEntry(
                        ClipData.newPlainText("list", "• Хлеб\n\n- Чай\n1. Сыр\n"),
                    )
                }
            }
            CompositionLocalProvider(
                LocalClipboard provides clipboard,
                LocalTextContextMenuToolbarProvider provides menu,
            ) {
                TestEditor()
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.editor_checklist)).performClick()
        val field = compose.onNode(hasSetTextAction()).assertIsFocused()
        field.performTouchInput { longClick() }
        compose.runOnIdle {
            val keys = checkNotNull(menu.keys)
            assertFalse(TextContextMenuKeys.AutofillKey in keys)
            val manager = context.getSystemService(android.content.ClipboardManager::class.java)
            val hasText = manager.primaryClipDescription?.hasMimeType("text/*") == true
            assertEquals(hasText, TextContextMenuKeys.PasteKey in keys)
        }
        field.performSemanticsAction(SemanticsActions.PasteText)
        compose.onAllNodes(isToggleable()).assertCountEquals(3)
        compose.onNodeWithText("Хлеб").assertExists()
        compose.onNodeWithText("Чай").assertExists()
        compose.onNodeWithText("Сыр").assertIsFocused()
        compose.onNodeWithContentDescription(context.getString(R.string.editor_undo)).performClick()
        compose.onAllNodes(isToggleable()).assertCountEquals(1)
    }
}
