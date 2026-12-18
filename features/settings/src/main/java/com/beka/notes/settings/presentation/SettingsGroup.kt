package com.beka.notes.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.beka.notes.designsystem.R as Icons
import com.beka.notes.designsystem.theme.Keyline
import com.beka.notes.designsystem.theme.NotesMotion
import com.beka.notes.designsystem.theme.NotesTheme

@Composable
internal fun <T> SettingsGroup(
    @StringRes title: Int,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> Int,
    family: @Composable (T) -> FontFamily? = { null },
) {
    val colors = NotesTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(Keyline.gap)) {
        SettingsLabel(
            text = stringResource(title),
            style = NotesTheme.type.titleMedium,
            color = colors.onBackground,
            modifier = Modifier.padding(start = 2.dp).semantics { heading() },
        )
        Column(
            modifier = Modifier
                .clip(NotesTheme.shapes.medium)
                .background(colors.surface)
                .selectableGroup(),
        ) {
            options.forEachIndexed { index, option ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = Keyline.inset),
                        thickness = 0.6.dp,
                        color = colors.outlineVariant,
                    )
                }
                OptionRow(
                    label = stringResource(label(option)),
                    selected = option == selected,
                    family = family(option),
                    onClick = { onSelect(option) },
                )
            }
        }
    }
}

@Composable
private fun OptionRow(label: String, selected: Boolean, family: FontFamily?, onClick: () -> Unit) {
    val progress = animateFloatAsState(if (selected) 1f else 0f, tween(NotesMotion.Standard), label = "selection")
    val style = NotesTheme.type.bodyLarge
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Keyline.control)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Keyline.inset, vertical = Keyline.gap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Keyline.gap),
    ) {
        SettingsLabel(
            text = label,
            style = style.copy(fontFamily = family ?: style.fontFamily),
            color = NotesTheme.colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = painterResource(Icons.drawable.ic_check_24),
            contentDescription = null,
            tint = NotesTheme.colors.tertiary,
            modifier = Modifier.graphicsLayer {
                alpha = progress.value
                scaleX = progress.value
                scaleY = progress.value
            },
        )
    }
}

@Composable
internal fun SettingsLabel(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = text to style.fontFamily,
        modifier = modifier,
        animationSpec = tween(NotesMotion.Standard),
        label = "settings label",
    ) { (value, family) ->
        Text(
            text = value,
            modifier = textModifier,
            style = style.copy(fontFamily = family),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
