package com.beka.notes.designsystem.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.Keyline

// Both scrolling and focus relocation must use the visible area between the overlaid bars.
private class ListInsets(
    val density: Density,
    val horizontal: Dp,
) : PaddingValues, BringIntoViewSpec {
    var top by mutableIntStateOf(0)
    var bottom by mutableIntStateOf(0)

    override fun calculateTopPadding() = with(density) { top.toDp() }
    override fun calculateBottomPadding() = with(density) { bottom.toDp() }
    override fun calculateLeftPadding(layoutDirection: LayoutDirection) = horizontal
    override fun calculateRightPadding(layoutDirection: LayoutDirection) = horizontal

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        super.calculateScrollDistance(offset - top, size, (containerSize - top - bottom).coerceAtLeast(0f))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotesLayout(
    background: Color,
    topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    horizontal: Dp = 0.dp,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val keyboard = LocalSoftwareKeyboardController.current
    val insets = remember(density, horizontal) { ListInsets(density, horizontal) }
    Layout(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .imePadding()
            .pointerInput(keyboard) { detectTapGestures(onTap = { keyboard?.hide() }) },
        content = {
            Box { topBar() }
            Box { bottomBar() }
            Box { CompositionLocalProvider(LocalBringIntoViewSpec provides insets) { content(insets) } }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0, minWidth = 0)
        val top = measurables[0].measure(loose)
        val bottom = measurables[1].measure(loose)
        insets.top = top.height
        insets.bottom = bottom.height + Keyline.inset.roundToPx()
        val body = measurables[2].measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) {
            body.placeRelative(0, 0)
            top.placeRelative(0, 0)
            bottom.placeRelative(0, constraints.maxHeight - bottom.height)
        }
    }
}
