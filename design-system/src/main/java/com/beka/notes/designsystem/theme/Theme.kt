package com.beka.notes.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.beka.notes.domain.AppFont

object NotesTheme {
    val colors @Composable get() = MaterialTheme.colorScheme
    val type @Composable get() = MaterialTheme.typography
    val shapes @Composable get() = MaterialTheme.shapes
}

object Keyline {
    val screen = 20.dp
    val inset = 16.dp
    val gap = 8.dp
    val control = 48.dp
    val topBar = 64.dp
    val bottomBar = 80.dp
}

object NotesMotion {
    const val Short = 160
    const val Standard = 240
    const val Navigation = 300
}

private val shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun BekaNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    font: AppFont = AppFont.Manrope,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = animatedPalette(darkTheme),
        typography = remember(font) { fontFamily(font).notesTypography() },
        shapes = shapes,
        content = content,
    )
}
