package com.beka.notes.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.designsystem.theme.NotesTheme

@Composable
fun FloatingGroup(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .shadow(10.dp, CircleShape, ambientColor = Color(0x30232A30), spotColor = Color(0x26232A30))
            .background(NotesTheme.colors.surface.copy(alpha = 0.96f), CircleShape)
            .border(0.7.dp, NotesTheme.colors.outlineVariant.copy(alpha = 0.75f), CircleShape),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun ToolButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean? = null,
    filled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.89f else 1f, label = "press")
    val colors = NotesTheme.colors
    val fill by animateColorAsState(
        when {
            filled -> colors.tertiary
            active == true -> colors.primaryContainer
            pressed -> colors.surfaceVariant
            else -> Color.Transparent
        },
        tween(NotesMotion.Short),
        label = "button background",
    )
    val tint by animateColorAsState(
        when {
            !enabled -> colors.onSurface.copy(alpha = 0.28f)
            filled -> colors.onTertiary
            active == true -> colors.primary
            else -> colors.onSurface
        },
        tween(NotesMotion.Short),
        label = "icon",
    )
    Box(
        modifier = modifier
            .size(Keyline.control)
            .semantics {
                contentDescription = label
                if (active != null) selected = active
            }
            .clip(CircleShape)
            .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .background(fill, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides tint, content = content)
    }
}

@Composable
fun NoteIconButton(
    @DrawableRes iconId: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
) {
    ToolButton(label, onClick, modifier, enabled = enabled, filled = filled) {
        Icon(painter = painterResource(iconId), contentDescription = null)
    }
}
