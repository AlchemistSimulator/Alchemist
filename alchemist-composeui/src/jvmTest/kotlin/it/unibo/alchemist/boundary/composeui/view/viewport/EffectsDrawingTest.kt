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
import it.unibo.alchemist.boundary.composeui.effect.SceneEffect
import it.unibo.alchemist.boundary.composeui.effect.ScreenScene
import it.unibo.alchemist.boundary.composeui.effect.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals

class EffectsDrawingTest {
    @Test
    fun `effects are drawn group by group, effect by effect, with the opacity of their group`() {
        val drawn = mutableListOf<String>()
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup("first", listOf(OnNodes("a", drawn), OnScene("b", drawn)), opacity = 0.5f),
                SimpleEffectGroup("hidden", listOf(OnNodes("c", drawn)), enabled = false),
                SimpleEffectGroup("last", listOf(OnScene("d", drawn, enabled = false), OnNodes("e", drawn))),
            ),
        )
        draw(effects, listOf(node(1, 0.0, 0.0) to Offset(1f, 1f), node(2, 1.0, 1.0) to Offset(2f, 2f)))
        assertEquals(listOf("a 1 0.5", "a 2 0.5", "b 1 links 0.5", "e 1 1.0", "e 2 1.0"), drawn)
    }

    @Test
    fun `the links are worked out only if an effect draws them`() {
        var found = 0
        val scene = DrawnScene(zoom = 1f) {
            found++
            emptyList()
        }
        draw(EffectConfiguration.DEFAULT, emptyList(), scene)
        assertEquals(0, found)
    }

    private class OnNodes(
        override val name: String,
        private val drawn: MutableList<String>,
        override val enabled: Boolean = true,
    ) : NodeEffect {
        override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
            drawn += "$name ${node.id} $opacity"
        }
    }

    private class OnScene(
        override val name: String,
        private val drawn: MutableList<String>,
        override val enabled: Boolean = true,
    ) : SceneEffect {
        override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
            drawn += "$name ${scene.links.size} links $opacity"
        }
    }

    private companion object {
        fun draw(
            effects: EffectConfiguration,
            nodes: List<Pair<NodeSnapshot, Offset>>,
            scene: ScreenScene = DrawnScene(zoom = 1f) { listOf(nodes.first().second to nodes.last().second) },
        ) {
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(ImageBitmap(4, 4)), Size(4f, 4f)) {
                drawEffects(effects, nodes, scene)
            }
        }
    }
}
