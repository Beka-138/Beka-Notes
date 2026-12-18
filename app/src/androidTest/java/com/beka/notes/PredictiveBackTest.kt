package com.beka.notes

import androidx.activity.BackEventCompat
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesTheme
import com.beka.notes.navigation.AppNavigation
import com.beka.notes.notes.R as NotesR
import com.beka.notes.settings.R as SettingsR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PredictiveBackTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun darkNotesBackgroundStaysOpaqueWhenCancellingAndCompletingPredictiveBack() {
        val activity = compose.activity
        var background = Color.Unspecified
        compose.runOnUiThread {
            // Exercise the real Hilt navigation graph without changing stored preferences.
            activity.setContent {
                Box(Modifier.fillMaxSize().background(Color.White)) {
                    BekaNotesTheme(darkTheme = true) {
                        val color = NotesTheme.colors.background
                        SideEffect { background = color }
                        AppNavigation()
                    }
                }
            }
        }

        val settings = compose.onNodeWithContentDescription(activity.getString(NotesR.string.notes_settings))
        val back = compose.onNodeWithContentDescription(activity.getString(SettingsR.string.settings_back))
        val toolbarCenter = settings.fetchSemanticsNode().boundsInRoot.center.y
        // The gutter below the toolbar is empty even when there are saved notes.
        val sampleY = toolbarCenter.toInt() + with(compose.density) { (Keyline.topBar / 2 + Keyline.gap).roundToPx() }
        settings.performClick()
        back.assertIsDisplayed()
        val initialLeft = back.fetchSemanticsNode().boundsInRoot.left
        val size = compose.onRoot().fetchSemanticsNode().size

        fun event(progress: Float) = BackEventCompat(
            touchX = size.width * progress,
            touchY = size.height / 2f,
            progress = progress,
            swipeEdge = BackEventCompat.EDGE_LEFT,
        )

        val dispatcher = compose.runOnIdle { activity.onBackPressedDispatcher }
        for (cancel in listOf(true, false)) {
            compose.runOnIdle { dispatcher.dispatchOnBackStarted(event(0f)) }
            compose.runOnIdle { dispatcher.dispatchOnBackProgressed(event(0.4f)) }

            // Require a genuine intermediate frame, not the resting Settings screen.
            val left = back.fetchSemanticsNode().boundsInRoot.left
            assertTrue("Back button at x=$left", left > initialLeft + size.width / 4 && left < size.width)
            val pixels = compose.onRoot().captureToImage().toPixelMap()
            val sample = pixels[size.width / 8, sampleY]
            assertEquals(1f, sample.alpha, 0.001f)
            assertEquals(background.red, sample.red, 2f / 255)
            assertEquals(background.green, sample.green, 2f / 255)
            assertEquals(background.blue, sample.blue, 2f / 255)

            if (cancel) {
                compose.runOnIdle { dispatcher.dispatchOnBackCancelled() }
                assertEquals(initialLeft, back.fetchSemanticsNode().boundsInRoot.left, 1f)
                settings.assertDoesNotExist()
            } else {
                compose.runOnIdle { dispatcher.onBackPressed() }
                back.assertDoesNotExist()
                settings.assertIsDisplayed()
            }
        }
    }
}
