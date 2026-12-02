/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import it.unibo.alchemist.boundary.composeui.effect.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.effect.NodeEffect
import it.unibo.alchemist.boundary.composeui.effect.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals

class NodeEffectsDrawingTest {
    @Test
    fun `effects are drawn group by group, effect by effect, with the opacity of their group`() {
        val drawn = mutableListOf<Triple<String, Int, Float>>()
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup("first", listOf(Recording("a", drawn), Recording("b", drawn)), opacity = 0.5f),
                SimpleEffectGroup("hidden", listOf(Recording("c", drawn)), enabled = false),
                SimpleEffectGroup("last", listOf(Recording("d", drawn, enabled = false), Recording("e", drawn))),
            ),
        )
        draw(effects, listOf(node(1, 0.0, 0.0) to Offset(1f, 1f), node(2, 1.0, 1.0) to Offset(2f, 2f)))
        assertEquals(
            listOf(
                Triple("a", 1, 0.5f),
                Triple("a", 2, 0.5f),
                Triple("b", 1, 0.5f),
                Triple("b", 2, 0.5f),
                Triple("e", 1, 1f),
                Triple("e", 2, 1f),
            ),
            drawn,
        )
    }

    private class Recording(
        override val name: String,
        private val drawn: MutableList<Triple<String, Int, Float>>,
        override val enabled: Boolean = true,
    ) : NodeEffect {
        override val values: Set<String>
            get() = emptySet()

        override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
            drawn += Triple(name, node.id, opacity)
        }
    }

    private companion object {
        fun draw(effects: EffectConfiguration, nodes: List<Pair<NodeSnapshot, Offset>>) {
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(ImageBitmap(4, 4)), Size(4f, 4f)) {
                drawNodeEffects(effects, nodes, zoom = 1f)
            }
        }
    }
}
