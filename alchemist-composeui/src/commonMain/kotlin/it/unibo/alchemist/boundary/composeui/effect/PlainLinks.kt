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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.view.theme.LINK_STROKE_WIDTH
import it.unibo.alchemist.boundary.modelview.SnapshotRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Each link as a line of one [color].
 *
 * @property width the width of the lines, in dp, whatever the zoom.
 * @property maxLinks how many links the snapshots carry at most, a stable sample if there are more.
 */
@Immutable
@Serializable
@SerialName("PlainLinks")
internal data class PlainLinks(
    override val name: String = "Plain links",
    override val enabled: Boolean = true,
    @Serializable(with = ColorSerializer::class)
    val color: Color = Color(0x6BCED4DA),
    val width: Float = LINK_STROKE_WIDTH,
    val maxLinks: Int = DEFAULT_MAX_LINKS,
) : SceneEffect {
    init {
        require(width >= 0f) { "The width of the links cannot be negative: $width" }
        require(maxLinks >= 0) { "The links drawn cannot be negative: $maxLinks" }
    }

    override val request: SnapshotRequest
        get() = SnapshotRequest(maxLinks = maxLinks)

    override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
        val tint = color.copy(alpha = color.alpha * opacity)
        val pixels = width.dp.toPx()
        scene.links.forEach { (start, end) ->
            drawLine(color = tint, start = start, end = end, strokeWidth = pixels, cap = StrokeCap.Round)
        }
    }

    companion object {
        private const val DEFAULT_MAX_LINKS = 20_000
    }
}
