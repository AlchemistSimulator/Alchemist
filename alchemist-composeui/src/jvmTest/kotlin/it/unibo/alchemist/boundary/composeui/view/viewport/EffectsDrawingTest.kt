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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.NodeEffect
import it.unibo.alchemist.boundary.composeui.canvas.SceneEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenCorner
import it.unibo.alchemist.boundary.composeui.canvas.ScreenLink
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.TrailPoint
import it.unibo.alchemist.boundary.composeui.canvas.effects.PlainLinks
import it.unibo.alchemist.boundary.composeui.canvas.effects.Trajectories
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.stateOf
import it.unibo.alchemist.boundary.composeui.view.theme.CanvasAccent
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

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
    fun `what the effects draw in a corner is stacked there, past the controls in that corner`() {
        val placed = mutableMapOf<String, Offset>()
        val effects = EffectConfiguration(
            listOf(
                SimpleEffectGroup(
                    "keys",
                    listOf(
                        InCorner("a", ScreenCorner.TOP_RIGHT, placed),
                        InCorner("b", ScreenCorner.BOTTOM_LEFT, placed, shift = Offset(5f, 5f)),
                    ),
                ),
                SimpleEffectGroup("more", listOf(InCorner("c", ScreenCorner.TOP_RIGHT, placed))),
            ),
        )
        val scene = DrawnScene(
            ViewportCameraState(),
            null,
            IntSize(100, 100),
            textMeasurer,
            Rect(0f, 0f, 100f, 100f),
            clearances = mapOf(ScreenCorner.TOP_RIGHT to 30f),
        ) { emptyList() }
        draw(effects, emptyList(), scene)
        // A margin of 16 around each drawing, 20 wide and 10 tall.
        assertEquals(mapOf("a" to Offset(64f, 46f), "c" to Offset(64f, 72f), "b" to Offset(21f, 69f)), placed)
    }

    @Test
    fun `the links are worked out only if an effect draws them`() {
        var found = 0
        val scene = sceneOf {
            found++
            emptyList()
        }
        val default = EffectConfiguration.DEFAULT
        val links = default.groups[0].effects.indexOfFirst { it is PlainLinks }
        draw(default.withGroup(0) { it.withEffect(links, PlainLinks(enabled = false)) }, emptyList(), scene)
        assertEquals(0, found)
    }

    @Test
    fun `the distance between screen points is measured in the world, through the camera and the projection`() {
        assertEquals(2.0, projectedScene().distance(Offset(10f, 10f), Offset(50f, 10f)))
    }

    @Test
    fun `a world position goes on screen through the projection and the camera, and back`() {
        val scene = projectedScene()
        val screen = checkNotNull(scene.toScreen(listOf(3.0, -4.0)))
        assertEquals(Offset(115f, 135f), screen)
        val world = checkNotNull(scene.toWorld(screen))
        assertEquals(3.0, world[0], absoluteTolerance = 1e-6)
        assertEquals(-4.0, world[1], absoluteTolerance = 1e-6)
    }

    @Test
    fun `there is no distance nor position until the viewport shows the world`() {
        val scene = sceneOf { emptyList() }
        assertNull(scene.distance(Offset.Zero, Offset(1f, 1f)))
        assertNull(scene.toScreen(listOf(0.0, 0.0)))
        assertNull(scene.toWorld(Offset.Zero))
    }

    @Test
    fun `the halo of a selected node shows both a light and a dark line, whatever the effects draw below`() {
        for (effects in listOf(EffectConfiguration.DEFAULT, filled(Color.White), filled(Color.Black))) {
            val ring = haloPixels(effects)
            assertTrue(ring.any { it.luminance() > LIGHT } && ring.any { it.luminance() < DARK }, "$ring")
        }
    }

    @Test
    fun `trajectories 0 wide are not drawn, and thinner ones are drawn thinner`() {
        fun inked(width: Float): Int {
            val trajectories = Trajectories(width = NumberByValue(width), fade = false)
            val trail = listOf(0.0, 1.0).map { TrailPoint(it, NodeSnapshot(id = 0, coordinates = listOf(it * 6, 0.0))) }
            val scene = DrawnScene(
                ViewportCameraState(),
                EuclideanProjection(worldCenterX = 0.0, worldCenterY = 0.0, pixelsPerUnit = 2f),
                IntSize(SIDE, SIDE),
                textMeasurer,
                Rect(0f, 0f, SIDE.toFloat(), SIDE.toFloat()),
                time = 1.0,
                trails = mapOf(0 to trail),
            ) { emptyList() }
            val image = ImageBitmap(SIDE, SIDE)
            val side = SIDE.toFloat()
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(side, side)) {
                val effects = EffectConfiguration(listOf(SimpleEffectGroup("Trails", listOf(trajectories))))
                drawEffects(effects, emptyList(), scene)
            }
            val pixels = image.toPixelMap()
            return (0 until SIDE).sumOf { x -> (0 until SIDE).count { y -> pixels[x, y].alpha > 0f } }
        }
        assertEquals(0, inked(0f))
        assertTrue(inked(0.5f) in 1 until inked(3f))
    }

    private data class Fill(
        val color: Color,
        override val name: String = "Fill",
        override val enabled: Boolean = true,
    ) : SceneEffect {
        override fun DrawScope.draw(scene: ScreenScene, opacity: Float) = drawRect(color)

        override fun withEnabled(enabled: Boolean) = copy(enabled = enabled)

        override fun withName(name: String) = copy(name = name)
    }

    /** Draws a 20×10 box in [corner], moved by [shift], noting where it went in [placed]. */
    private class InCorner(
        override val name: String,
        private val corner: ScreenCorner,
        private val placed: MutableMap<String, Offset>,
        private val shift: Offset = Offset.Zero,
        override val enabled: Boolean = true,
    ) : SceneEffect {
        override fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float) =
            listOf(CornerDrawing(corner, Size(20f, 10f), shift) { placed[name] = it })

        override fun DrawScope.draw(scene: ScreenScene, opacity: Float) = Unit

        override fun withEnabled(enabled: Boolean) = InCorner(name, corner, placed, shift, enabled)

        override fun withName(name: String) = InCorner(name, corner, placed, shift, enabled)
    }

    private class OnNodes(
        override val name: String,
        private val drawn: MutableList<String>,
        override val enabled: Boolean = true,
    ) : NodeEffect {
        override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
            drawn += "$name ${node.id} $opacity"
        }

        override fun withEnabled(enabled: Boolean) = OnNodes(name, drawn, enabled)

        override fun withName(name: String) = OnNodes(name, drawn, enabled)
    }

    private class OnScene(
        override val name: String,
        private val drawn: MutableList<String>,
        override val enabled: Boolean = true,
    ) : SceneEffect {
        override fun DrawScope.draw(scene: ScreenScene, opacity: Float) {
            drawn += "$name ${scene.links.size} links $opacity"
        }

        override fun withEnabled(enabled: Boolean) = OnScene(name, drawn, enabled)

        override fun withName(name: String) = OnScene(name, drawn, enabled)
    }

    private companion object {
        const val DARK = 0.2f
        const val LIGHT = 0.8f
        const val SIDE = 64

        // A fixed locale, so that the tests do not depend on the machine running them.
        val textMeasurer = TextMeasurer(createFontFamilyResolver(), LocaleList("en"), Density(1f), LayoutDirection.Ltr)

        fun draw(
            effects: EffectConfiguration,
            nodes: List<Pair<NodeSnapshot, Offset>>,
            scene: ScreenScene = sceneOf { listOf(ScreenLink(nodes.first().second, nodes.last().second)) },
        ) {
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(ImageBitmap(4, 4)), Size(4f, 4f)) {
                drawEffects(effects, nodes, scene)
            }
        }

        /** Effects filling the scene with [color]. */
        fun filled(color: Color) = EffectConfiguration(listOf(SimpleEffectGroup("Fill", listOf(Fill(color)))))

        /** The pixels from the center of a selected node rightwards, through its halo, drawn over [effects]. */
        fun haloPixels(effects: EffectConfiguration): List<Color> {
            val size = IntSize(SIDE, SIDE)
            val snapshot = stateOf(node(1, 0.0, 0.0)).snapshot
            val nodes = checkNotNull(snapshot).nodes
            val projection = EuclideanProjection.fitting(nodes, size)
            val camera = ViewportCameraState()
            val frame = buildViewportFrame(buildViewportSceneCache(snapshot, size, projection), size, camera)
            val image = ImageBitmap(SIDE, SIDE)
            val side = SIDE.toFloat()
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(side, side)) {
                drawScene(
                    nodes = nodes,
                    effects = effects,
                    frame = frame,
                    camera = camera,
                    selectedNodeIds = setOf(1),
                    drag = ViewportDrag.None,
                    accent = CanvasAccent,
                    viewportSize = size,
                    projection = projection,
                    textMeasurer = textMeasurer,
                    free = Rect(0f, 0f, side, side),
                )
            }
            val center = checkNotNull(frame.screenPositions[0])
            val pixels = image.toPixelMap()
            return (center.x.toInt() until SIDE).map { x -> pixels[x, center.y.toInt()] }
        }

        /** A 100×100 scene, panned by 5 and zoomed by 2, showing 10 pixels per world unit. */
        fun projectedScene() = DrawnScene(
            ViewportCameraState(pan = Offset(5f, 5f), zoom = 2f),
            EuclideanProjection(worldCenterX = 0.0, worldCenterY = 0.0, pixelsPerUnit = 10f),
            IntSize(100, 100),
            textMeasurer,
            Rect(0f, 0f, 100f, 100f),
        ) { emptyList() }

        /** A scene with no projection, whose links are [findLinks]. */
        fun sceneOf(findLinks: () -> List<ScreenLink>) = DrawnScene(
            ViewportCameraState(),
            null,
            IntSize(4, 4),
            textMeasurer,
            Rect(0f, 0f, 4f, 4f),
            findLinks = findLinks,
        )
    }
}
