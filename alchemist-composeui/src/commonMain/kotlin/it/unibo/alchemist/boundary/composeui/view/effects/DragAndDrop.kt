/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.components.TransportButtonSize
import it.unibo.alchemist.boundary.composeui.view.components.componentShape
import it.unibo.alchemist.boundary.composeui.view.theme.Hud

/**
 * The ⠿ handle of [name], at [place], dragged through [drag] and dropped to [onDrop];
 * Ctrl or Alt held while dropping copies it.
 */
@Composable
internal fun <T : Any> DragHandle(
    name: String,
    place: T,
    drag: DragState<T>,
    onDrop: (from: T, to: T, copy: Boolean) -> Unit,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val current by rememberUpdatedState(place)
    val drop by rememberUpdatedState(onDrop)
    Box(
        modifier = Modifier
            .size(TransportButtonSize / 2, TransportButtonSize)
            .semantics { contentDescription = "Drag $name to move it, with Ctrl or Alt to copy it" }
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(drag) {
                awaitPointerEventScope {
                    while (true) {
                        val modifiers = awaitPointerEvent(PointerEventPass.Initial).keyboardModifiers
                        drag.copying = modifiers.isCtrlPressed || modifiers.isAltPressed
                    }
                }
            }
            .pointerInput(drag) {
                detectDragGestures(
                    onDragStart = { drag.start(current, origin + it) },
                    onDragEnd = { drag.drop(drop) },
                    onDragCancel = drag::cancel,
                ) { change, amount ->
                    change.consume()
                    drag.moveBy(amount)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "⠿", style = MaterialTheme.typography.titleSmall, color = Hud.colors.textSecondary)
    }
}

/** The [content] on which dropping through [drag] puts what is dropped at [place]; outlined while it would. */
@Composable
internal fun <T : Any> DropTarget(
    place: T,
    drag: DragState<T>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val key = remember { Any() }
    var bounds by remember { mutableStateOf<Rect?>(null) }
    DisposableEffect(drag, place, bounds) {
        bounds?.let { drag.place(key, place, it) }
        onDispose { drag.forget(key) }
    }
    Box(
        modifier = modifier
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .border(
                width = 1.dp,
                color = if (drag.hovered === key) Hud.colors.highlight else Color.Transparent,
                shape = componentShape,
            ),
        content = content,
    )
}
