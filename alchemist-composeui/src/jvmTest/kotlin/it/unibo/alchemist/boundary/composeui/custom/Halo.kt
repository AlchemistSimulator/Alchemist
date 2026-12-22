/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.custom

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.NodeEffect
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlinx.serialization.Serializable

/**
 * A ring of [color] around each node, [radius] dp wide: an effect written by a user of the UI, with its public API.
 */
@Serializable
data class Halo(
    override val name: String = "Halo",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = Color.Gray,
    val radius: Float = 12f,
) : NodeEffect {
    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Color", color) { copy(color = it) },
            EffectParameter.Number("Radius", radius, 0f..40f) { copy(radius = it) },
        )

    override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
        drawCircle(
            color = color.copy(alpha = color.alpha * opacity),
            radius = radius.dp.toPx() * zoom,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)
}
