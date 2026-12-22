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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.coloring.ColorSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The background of the canvas, from [top] to [bottom]: flat if they are the same color.
 *
 * @property top the color at the top.
 * @property bottom the color at the bottom.
 */
@Immutable
@Serializable
@SerialName("Backdrop")
data class Backdrop(
    override val name: String = "Background",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val top: Color = DEFAULT_TOP,
    @Serializable(with = ColorSerializer::class)
    val bottom: Color = DEFAULT_BOTTOM,
) : SceneEffect {
    /** The color halfway between [top] and [bottom]. */
    override val backdrop: Color get() = lerp(top, bottom, HALFWAY)

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.Paint("Top", top) { copy(top = it) },
            EffectParameter.Paint("Bottom", bottom) { copy(bottom = it) },
        )

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        drawRect(brush = Brush.verticalGradient(listOf(top, bottom).map { it.copy(alpha = it.alpha * opacity) }))
    }

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    /** The defaults. */
    companion object {
        private const val HALFWAY = 0.5f

        /** The default color at the top, light. */
        val DEFAULT_TOP = Color(0xFFF0F2F4)

        /** The default color at the bottom, light. */
        val DEFAULT_BOTTOM = Color(0xFFF8F9FA)
    }
}
