/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * What an effect draws in a [corner] of the viewport, such as a key or a scale bar:
 * the drawings in the same corner are stacked, so that none covers another, nor the controls in that corner.
 *
 * @property corner the corner.
 * @property size how large the drawing is, in pixels.
 * @property shift how far the drawing is moved from where the stack puts it, inwards, in pixels.
 * @property draw draws it, given where its top-left corner goes.
 */
class CornerDrawing(
    val corner: ScreenCorner,
    val size: Size,
    val shift: Offset = Offset.Zero,
    val draw: DrawScope.(topLeft: Offset) -> Unit,
)
