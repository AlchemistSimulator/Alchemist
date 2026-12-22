/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import it.unibo.alchemist.boundary.composeui.view.theme.Cyan
import it.unibo.alchemist.boundary.composeui.view.theme.LINK_STROKE_WIDTH
import it.unibo.alchemist.boundary.modelview.NodeRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Each link as a line of one [color].
 *
 * @property color the color of the lines.
 * @property width the width of the lines, in dp, whatever the zoom.
 */
@Immutable
@Serializable
@SerialName("PlainLinks")
data class PlainLinks(
    override val name: String = "Plain links",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = DEFAULT_LINK_COLOR,
    val width: Float = LINK_STROKE_WIDTH,
) : SceneEffect {
    init {
        require(width >= 0f) { "The width of the links cannot be negative: $width" }
    }

    override val nodeRequest: NodeRequest
        get() = NodeRequest(links = true)

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Color", color) { copy(color = it) },
            EffectParameter.Number("Width", width, WIDTHS) { copy(width = it) },
        )

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        val tint = color.copy(alpha = color.alpha * opacity)
        val pixels = width.dp.toPx()
        if (pixels > 0f) { // A stroke 0 wide would be drawn one pixel wide.
            scene.links.forEach { link ->
                drawLine(color = tint, start = link.start, end = link.end, strokeWidth = pixels, cap = StrokeCap.Round)
            }
        }
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** The defaults. */
    companion object {
        /** The default color of the links. */
        val DEFAULT_LINK_COLOR = Cyan.copy(alpha = 0.4f)

        private val WIDTHS = 0f..10f
    }
}
