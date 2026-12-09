/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.theme.CanvasAccent
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_RADIUS
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.math.max
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Each node as a dot of one [color], fading from its center.
 *
 * @property color the color of the dots.
 * @property radius the radius of the dot, in dp, with no zoom.
 */
@Immutable
@Serializable
@SerialName("PlainNodes")
data class PlainNodes(
    override val name: String = "Plain nodes",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = DEFAULT_NODE_COLOR,
    val radius: Float = NODE_RADIUS,
) : NodeEffect {
    init {
        require(radius >= 0f) { "The radius of the nodes cannot be negative: $radius" }
    }

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Color", color) { copy(color = it) },
            EffectParameter.Number("Radius", radius, RADII) { copy(radius = it) },
        )

    override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
        val tint = color.copy(alpha = color.alpha * opacity)
        val pixels = radius.dp.toPx() * zoom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint, tint.copy(alpha = tint.alpha * FADED_ALPHA)),
                center = center,
                radius = max(1f, pixels * FADE_REACH),
            ),
            radius = pixels,
            center = center,
        )
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** The defaults. */
    companion object {
        /** The opacity of the rim of the gradient, relative to its center. */
        private const val FADED_ALPHA = 0.45f

        /** How far the gradient reaches, in radii: past the dot, so the dot fades only a little. */
        private const val FADE_REACH = 2.5f

        private val DEFAULT_NODE_COLOR = CanvasAccent

        private val RADII = 0f..30f
    }
}
