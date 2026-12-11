/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.controls

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.components.TransportButtonSize
import it.unibo.alchemist.boundary.composeui.view.components.componentShape
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus

private val fieldPadding = 8.dp

/**
 * A compact dock text box, with an optional [label] inside.
 * Enter submits it and hands the focus back to the viewport.
 * With a [default], the box shows it until focused, then starts editing from it,
 * and Enter or leaving the box clears the text, so that the box follows the default again.
 * While editing, an [error] turns the border red.
 * A [Dp.Unspecified] [width] leaves the width to the [modifier].
 */
@Composable
internal fun DockTextField(
    label: String?,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    width: Dp,
    default: String? = null,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val viewportFocus = LocalViewportFocus.current
    val textFocus = LocalTextFocus.current
    // Leaving the UI while focused, the box lets the shortcuts work again.
    DisposableEffect(textFocus) {
        onDispose {
            if (focused) {
                textFocus.lost()
            }
        }
    }
    val following = default != null && !focused
    val shownError = error?.takeUnless { following }
    val borderColor = when {
        shownError != null -> Hud.colors.danger
        focused -> Hud.colors.accent
        else -> Hud.colors.outline
    }
    val shown = default?.takeIf { following } ?: value
    val text = rememberTextFieldState(shown)
    val current by rememberUpdatedState(shown)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    // The text lives in the UI state: the box shows it, and passes on only what the user types.
    LaunchedEffect(shown) {
        if (text.text.toString() != shown) {
            text.setTextAndPlaceCursorAtEnd(shown)
        }
    }
    LaunchedEffect(text) {
        snapshotFlow { text.text.toString() }.collect { typed ->
            if (typed != current) {
                currentOnValueChange(typed)
            }
        }
    }
    BasicTextField(
        state = text,
        modifier = modifier
            .width(width)
            .height(TransportButtonSize)
            .semantics { shownError?.let { error(it) } }
            .onFocusChanged { focus ->
                if (focus.isFocused != focused) {
                    if (focus.isFocused) textFocus.gained() else textFocus.lost()
                    if (default != null) {
                        onValueChange(if (focus.isFocused) default else "")
                    }
                }
                focused = focus.isFocused
            }
            .onPreviewKeyEvent {
                val isEnter = it.key == Key.Enter || it.key == Key.NumPadEnter
                if (it.type == KeyEventType.KeyUp && isEnter) {
                    onSubmit()
                    viewportFocus.requestFocus()
                    true
                } else {
                    false
                }
            },
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = Hud.colors.text,
            fontFamily = FontFamily.Monospace,
        ),
        cursorBrush = SolidColor(Hud.colors.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        decorator = TextFieldDecorator { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 1.dp, color = borderColor, shape = componentShape)
                    .padding(horizontal = fieldPadding),
                horizontalArrangement = Arrangement.spacedBy(fieldPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                label?.let { Text(text = it, style = MaterialTheme.typography.labelSmall, color = Hud.colors.accent) }
                Box(modifier = Modifier.weight(1f)) { innerTextField() }
            }
        },
    )
}
