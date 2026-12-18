package com.beka.notes.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.R
import com.beka.notes.designsystem.theme.BekaNotesTheme
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.designsystem.theme.NotesTheme

@Composable
fun NoteCheck(checked: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = NotesTheme.colors
    val progress by animateFloatAsState(if (checked) 1f else 0f, tween(NotesMotion.Standard), label = "check")
    val border by animateColorAsState(if (checked) colors.tertiary else colors.outline, label = "ring")
    Box(
        modifier = modifier
            .size(Keyline.control)
            .semantics { contentDescription = label }
            .toggleable(checked, role = Role.Checkbox) { onToggle() },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(24.dp).border(1.7.dp, border, CircleShape))
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = progress
                    scaleY = progress
                    alpha = progress
                }
                .background(colors.tertiary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_check_24), null, Modifier.size(19.dp), tint = colors.onTertiary)
        }
    }
}

@Preview
@Composable
private fun CheckPreview() = BekaNotesTheme { NoteCheck(true, "Пункт", {}) }
