/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.canvas.coloring.HsvColor
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.viewport.clickableKeepingShortcuts

private const val FULL_TURN = 360f
private const val HUE_STOPS = 6

private val fieldWidth = 168.dp
private val fieldHeight = 120.dp
private val stripWidth = 16.dp
private val basicSwatchSize = 16.dp
private val chooserSpacing = 6.dp
private val markerRadius = 5.dp
private val checkLight = Color(0xFFCCCCCC)

/** The hues, left to right, around the color wheel. */
private val hues = (0..HUE_STOPS).map { Color.hsv(it * FULL_TURN / HUE_STOPS, 1f, 1f) }

/** The colors offered with a click, as in the basic colors of a desktop color chooser. */
private val basicColors = listOf(
    Color.White, Color(0xFFC0C0C0), Color(0xFF808080), Color.Black,
    Color(0xFFFF0000), Color(0xFF800000), Color(0xFFFFFF00), Color(0xFF808000),
    Color(0xFF00FF00), Color(0xFF008000), Color(0xFF00FFFF), Color(0xFF008080),
    Color(0xFF0000FF), Color(0xFF000080), Color(0xFFFF00FF), Color(0xFF800080),
)

/**
 * A chooser of [color], applied to [onChange] as it changes: the hue goes left to right and the saturation
 * top to bottom in the field, the strips beside it set the value and the alpha, and the basic colors below are
 * picked with a click.
 */
@Composable
internal fun ColorChooser(color: Color, onChange: (Color) -> Unit) {
    var chosen by remember { mutableStateOf(HsvColor.of(color)) }
    // A color set elsewhere, as typed in its code, replaces the one chosen here.
    val shown = if (chosen.toColor() == color) chosen else HsvColor.of(color)
    val choose: (HsvColor) -> Unit = {
        chosen = it
        onChange(it.toColor())
    }
    Column(verticalArrangement = Arrangement.spacedBy(chooserSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(chooserSpacing)) {
            PickArea(
                description = "Hue and saturation",
                width = fieldWidth,
                onPick = { x, y -> choose(shown.copy(hue = x * FULL_TURN, saturation = 1 - y)) },
            ) {
                drawHueSaturation(shown)
            }
            PickArea(
                description = "Value",
                width = stripWidth,
                onPick = { _, y -> choose(shown.copy(value = 1 - y)) },
            ) {
                drawRect(Brush.verticalGradient(listOf(shown.copy(value = 1f, alpha = 1f).toColor(), Color.Black)))
                drawLevel(1 - shown.value)
            }
            PickArea(
                description = "Alpha",
                width = stripWidth,
                onPick = { _, y -> choose(shown.copy(alpha = 1 - y)) },
            ) {
                drawChecks()
                val opaque = shown.copy(alpha = 1f).toColor()
                drawRect(Brush.verticalGradient(listOf(opaque, opaque.copy(alpha = 0f))))
                drawLevel(1 - shown.alpha)
            }
        }
        basicColors.chunked(basicColors.size / 2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(chooserSpacing)) {
                row.forEach { basic ->
                    Box(
                        modifier = Modifier
                            .size(basicSwatchSize)
                            .background(basic)
                            .border(width = 1.dp, color = Hud.colors.outline)
                            .clickableKeepingShortcuts(
                                onClickLabel = "Choose ${ColorSerializer.format(basic)}",
                                onClick = { choose(HsvColor.of(basic.copy(alpha = shown.alpha))) },
                            ),
                    )
                }
            }
        }
    }
}

/** A [width] wide area drawn by [draw], passing where it is pressed or dragged to [onPick], as fractions of it. */
@Composable
private fun PickArea(
    description: String,
    width: Dp,
    onPick: (x: Float, y: Float) -> Unit,
    draw: DrawScope.() -> Unit,
) {
    val pick by rememberUpdatedState(onPick)
    Canvas(
        modifier = Modifier
            .size(width, fieldHeight)
            .border(width = 1.dp, color = Hud.colors.outline)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                val at: (Offset) -> Unit = { position ->
                    pick(
                        (position.x / size.width).coerceIn(0f, 1f),
                        (position.y / size.height).coerceIn(0f, 1f),
                    )
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    at(down.position)
                    drag(down.id) { change ->
                        change.consume()
                        at(change.position)
                    }
                }
            },
        onDraw = draw,
    )
}

/** The hues left to right, losing saturation top to bottom, darkened to the value of [color]. */
private fun DrawScope.drawHueSaturation(color: HsvColor) {
    drawRect(Brush.horizontalGradient(hues))
    drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0f), Color.White)))
    drawRect(Color.Black.copy(alpha = 1 - color.value))
    val marker = Offset(color.hue / FULL_TURN * size.width, (1 - color.saturation) * size.height)
    drawCircle(Color.Black, radius = markerRadius.toPx(), center = marker, style = Stroke(width = 3.dp.toPx()))
    drawCircle(Color.White, radius = markerRadius.toPx(), center = marker, style = Stroke(width = 1.dp.toPx()))
}

/** A line across the strip, [fraction] of the way down. */
private fun DrawScope.drawLevel(fraction: Float) {
    val y = fraction * size.height
    drawLine(Color.Black, Offset(0f, y), Offset(size.width, y), strokeWidth = 3.dp.toPx())
    drawLine(Color.White, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
}

/** A checkerboard, which shows through the translucent colors. */
private fun DrawScope.drawChecks() {
    val side = size.width / 2
    drawRect(Color.White)
    for (row in 0..(size.height / side).toInt()) {
        // Each row has two squares: the light one is on the left in the even rows, on the right in the odd ones.
        drawRect(checkLight, topLeft = Offset(row % 2 * side, row * side), size = Size(side, side))
    }
}
