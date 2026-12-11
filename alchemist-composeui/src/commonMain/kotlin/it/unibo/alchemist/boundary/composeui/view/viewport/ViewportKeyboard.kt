/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

private const val NANOS_PER_SECOND = 1e9f

private val GROUP_KEYS = listOf(
    Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
)

private val NUMPAD_GROUP_KEYS = listOf(
    Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4, Key.NumPad5,
    Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9,
)

/**
 * Keyboard controls: arrows or WASD pan while held, Enter or E select the node nearest to the pointer and open it,
 * Backspace clears the selection, Delete deletes it, Ctrl+D clones it,
 * H shows or hides the shortcuts, C the controls, G the effects, 1 to 9 the first nine groups of effects,
 * and Z opens or closes the environment inspector.
 * [onPanKey] gets each pan direction as it is pressed or released; the other callbacks return whether they
 * handled the key.
 */
internal fun Modifier.viewportKeyboard(
    onPanKey: (direction: PanDirection, pressed: Boolean) -> Unit,
    onSelectNearestNode: () -> Boolean,
    onClearSelection: () -> Boolean,
    onDeleteSelection: () -> Boolean,
    onCloneSelection: () -> Boolean,
    onToggleHelp: () -> Unit,
    onToggleControls: () -> Unit,
    onToggleEffects: () -> Unit,
    onToggleGroup: (index: Int) -> Boolean,
    onToggleEnvironment: () -> Unit,
): Modifier = onPreviewKeyEvent { event ->
    val panDirection = PanDirection.of(event.key)
    val group = GROUP_KEYS.indexOf(event.key).takeIf { it >= 0 } ?: NUMPAD_GROUP_KEYS.indexOf(event.key)
    when {
        // Before the pan keys, as D also pans right.
        event.isCtrlPressed && event.key == Key.D -> event.type != KeyEventType.KeyDown || onCloneSelection()
        panDirection != null -> {
            onPanKey(panDirection, event.type == KeyEventType.KeyDown)
            true
        }
        event.type != KeyEventType.KeyDown -> false
        event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.E -> onSelectNearestNode()
        event.key == Key.Backspace -> onClearSelection()
        event.key == Key.Delete -> onDeleteSelection()
        event.key == Key.H -> {
            onToggleHelp()
            true
        }
        event.key == Key.C -> {
            onToggleControls()
            true
        }
        event.key == Key.G -> {
            onToggleEffects()
            true
        }
        event.key == Key.Z -> {
            onToggleEnvironment()
            true
        }
        group >= 0 -> onToggleGroup(group)
        else -> false
    }
}

/**
 * Pans every frame while [held] is not empty, at [speedPxPerSecond].
 * Opposite directions cancel out, and diagonals are as fast as straight pans.
 */
internal suspend fun panWhileHeld(held: Set<PanDirection>, speedPxPerSecond: Float, onPan: (Offset) -> Unit) {
    val sum = held.fold(Offset.Zero) { total, direction -> total + direction.direction }
    if (sum != Offset.Zero) {
        val velocity = sum / sum.getDistance() * speedPxPerSecond
        var lastFrame = withFrameNanos { it }
        while (currentCoroutineContext().isActive) {
            withFrameNanos { now ->
                onPan(velocity * ((now - lastFrame) / NANOS_PER_SECOND))
                lastFrame = now
            }
        }
    }
}
