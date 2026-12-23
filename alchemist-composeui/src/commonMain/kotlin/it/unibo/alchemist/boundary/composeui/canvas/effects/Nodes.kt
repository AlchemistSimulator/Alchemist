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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.NodeEffect
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.FollowsValue
import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.view.theme.CanvasAccent
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_RADIUS
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Each node, as a [shape] with a [color], a [radius] and a [rotation], each fixed or following a value read from it,
 * with a key of its own. The nodes without a value that any of them follows are not drawn.
 *
 * @property shape how each node is drawn.
 * @property color the color of the nodes.
 * @property radius the radius of the nodes, in dp, with no zoom.
 * @property rotation how far the nodes are turned clockwise, in degrees.
 */
@Immutable
@Serializable
@SerialName("Nodes")
data class Nodes(
    override val name: String = "Nodes",
    override val enabled: Boolean = true,
    val shape: NodeShape = NodeShape.DISC,
    val color: ColorByValue = ColorByValue(CanvasAccent),
    val radius: NumberByValue = NumberByValue(NODE_RADIUS, lowest = NODE_RADIUS / 2, highest = NODE_RADIUS * 2),
    val rotation: NumberByValue = NumberByValue(0f, lowest = 0f, highest = FULL_TURN),
) : NodeEffect {
    init {
        require(minOf(radius.fixed, radius.lowest, radius.highest) >= 0f) { "The size of the nodes cannot be negative" }
    }

    override val nodeRequest: NodeRequest
        get() = listOfNotNull(color, radius, turning)
            .map(FollowsValue::nodeRequest)
            .fold(NodeRequest(), NodeRequest::plus)

    override val parameters: List<EffectParameter>
        get() = buildList {
            add(
                EffectParameter.Choice("Shape", shape.ordinal, NodeShape.entries.map { it.label }) {
                    copy(shape = NodeShape.entries[it])
                },
            )
            addAll(color.parameters("Color") { copy(color = it) })
            addAll(radius.parameters("Size", SIZES, ZERO_OR_MORE) { copy(radius = it) })
            turning?.let { turned ->
                addAll(turned.parameters("Rotation", ANGLES, EVERY_ANGLE) { copy(rotation = it) })
            }
        }

    // The rotation, only if it changes how the nodes look: otherwise kept, but neither shown nor read.
    private val turning: NumberByValue?
        get() = rotation.takeIf { shape.rotationMatters }

    override fun DrawScope.cornerDrawings(scene: ScreenScene, opacity: Float): List<CornerDrawing> = listOfNotNull(
        with(color) { keyDrawing(scene, opacity, "Color") },
        with(radius) { keyDrawing(scene, opacity, "Size") },
        turning?.run { keyDrawing(scene, opacity, "Rotation") },
    )

    override fun DrawScope.draw(node: NodeSnapshot, center: Offset, zoom: Float, opacity: Float) {
        val tint = color.of(node)
        val extent = radius.of(node)
        val angle = if (shape.rotationMatters) rotation.of(node) else 0f
        if (tint != null && extent != null && angle != null) {
            with(shape) {
                draw(
                    center = center,
                    radius = extent.dp.toPx() * zoom,
                    color = tint.copy(alpha = tint.alpha * opacity),
                    rotation = angle,
                )
            }
        }
    }

    override fun fittedTo(nodes: List<NodeSnapshot>): NodeEffect =
        copy(color = color.fittedTo(nodes), radius = radius.fittedTo(nodes), rotation = rotation.fittedTo(nodes))

    override fun withEnabled(enabled: Boolean): Effect = copy(enabled = enabled)

    override fun withName(name: String): Effect = copy(name = name)

    // Not private: kotlinx.serialization keeps the serializer of the class in its companion object.

    /** The limits of the settings. */
    companion object {
        private const val FULL_TURN = 360f
        private val ANGLES = 0f..FULL_TURN
        private val EVERY_ANGLE = -Float.MAX_VALUE..Float.MAX_VALUE
        private val SIZES = 0f..30f
        private val ZERO_OR_MORE = 0f..Float.MAX_VALUE
    }
}
