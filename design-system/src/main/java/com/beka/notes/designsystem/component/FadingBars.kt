package com.beka.notes.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.Keyline

// Draw the gradient beyond the controls so it never consumes a list gesture.
private fun Modifier.edgeFade(color: Color, top: Boolean) = drawWithCache {
    val tail = 22.dp.toPx()
    val height = size.height + tail
    val brush = Brush.verticalGradient(
        0f to color,
        0.50f to color.copy(alpha = 0.95f),
        0.72f to color.copy(alpha = 0.82f),
        1f to color.copy(alpha = 0f),
        startY = if (top) 0f else size.height,
        endY = if (top) height else -tail,
    )
    onDrawBehind {
        drawRect(brush, Offset(0f, if (top) 0f else -tail), Size(size.width, height))
    }
}

@Composable
fun FadingTopBar(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .edgeFade(color, top = true)
            .statusBarsPadding()
            .height(Keyline.topBar)
            .padding(horizontal = Keyline.inset),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun FadingBottomBar(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .edgeFade(color, top = false)
            .navigationBarsPadding()
            .height(Keyline.bottomBar)
            .padding(horizontal = Keyline.screen),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
