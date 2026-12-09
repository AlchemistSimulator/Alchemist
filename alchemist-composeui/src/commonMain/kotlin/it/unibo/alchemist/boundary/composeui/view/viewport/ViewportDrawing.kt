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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.effect.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.effect.NodeEffect
import it.unibo.alchemist.boundary.composeui.effect.SceneEffect
import it.unibo.alchemist.boundary.composeui.effect.ScreenLink
import it.unibo.alchemist.boundary.composeui.effect.ScreenScene
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_RADIUS
import it.unibo.alchemist.boundary.composeui.view.theme.SELECTED_NODE_INNER_RADIUS
import it.unibo.alchemist.boundary.composeui.view.theme.SELECTED_NODE_RADIUS
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlin.math.max

/**
 * Draws the [effects], then a halo around each selected node, over them so that no effect hides it,
 * moving the nodes being dragged along with the pointer;
 * when cloning, the nodes stay, and translucent copies follow the pointer.
 * The halos and the copies are tinted with [accent].
 */
internal fun DrawScope.drawScene(
    nodes: List<NodeSnapshot>,
    effects: EffectConfiguration,
    frame: ViewportFrame,
    camera: ViewportCameraState,
    selectedNodeIds: Set<Int>,
    drag: ViewportDrag,
    accent: Color,
    viewportSize: IntSize,
    projection: WorldProjection?,
    textMeasurer: TextMeasurer,
    free: Rect,
) {
    val moving = drag as? ViewportDrag.MoveNodes
    val movingDelta = moving?.screenDelta(camera, viewportSize) ?: Offset.Zero
    val cloning = moving?.kind == ViewportDrag.MoveNodes.Kind.CLONE
    fun isDragged(nodeIndex: Int) = moving != null && nodes.getOrNull(nodeIndex)?.id in moving.nodeIds
    fun centerOf(nodeIndex: Int): Offset? = frame.screenPositions[nodeIndex]?.let { position ->
        if (!cloning && isDragged(nodeIndex)) position + movingDelta else position
    }
    val centers = frame.visibleNodeIndices.mapNotNull { index -> centerOf(index)?.let { nodes[index] to it } }
    val scene = DrawnScene(camera, projection, viewportSize, textMeasurer, free) {
        frame.visibleEdges.mapNotNull { edge ->
            centerOf(edge.fromIndex)?.let { start -> centerOf(edge.toIndex)?.let { end -> ScreenLink(start, end) } }
        }
    }
    drawEffects(effects, centers, scene)
    frame.visibleNodeIndices
        .filter { nodes[it].id in selectedNodeIds }
        .forEach { nodeIndex -> centerOf(nodeIndex)?.let { center -> drawSelectionHalo(center, camera.zoom, accent) } }
    if (cloning) {
        frame.visibleNodeIndices.filter(::isDragged).forEach { nodeIndex ->
            frame.screenPositions[nodeIndex]?.let { drawNodeCopy(it + movingDelta, camera.zoom, accent) }
        }
    }
}

/**
 * Draws [effects] group by group, effect by effect, each over the previous ones:
 * node effects on the [nodes], each at its center, and scene effects over [scene].
 */
internal fun DrawScope.drawEffects(
    effects: EffectConfiguration,
    nodes: List<Pair<NodeSnapshot, Offset>>,
    scene: ScreenScene,
) {
    effects.groups.forEach { group ->
        group.shown.forEach { effect ->
            when (effect) {
                is NodeEffect -> nodes.forEach { (node, center) ->
                    with(effect) { draw(node, center, scene.zoom, group.opacity) }
                }
                is SceneEffect -> with(effect) { draw(scene, group.opacity) }
            }
        }
    }
}

/** Draws the selection box, tinted with [accent]. */
internal fun DrawScope.drawSelection(rect: Rect, accent: Color) {
    drawRect(color = accent.copy(alpha = 0.14f), topLeft = rect.topLeft, size = rect.size)
    drawRect(
        color = accent.copy(alpha = 0.75f),
        topLeft = rect.topLeft,
        size = rect.size,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

private fun DrawScope.drawNodeCopy(center: Offset, zoom: Float, accent: Color) {
    drawCircle(color = accent.copy(alpha = 0.35f), radius = NODE_RADIUS.dp.toPx() * zoom, center = center)
    drawCircle(
        color = accent.copy(alpha = 0.6f),
        radius = NODE_RADIUS.dp.toPx() * zoom,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
}

/**
 * A faint disc around [center], ringed by a light line between two dark ones:
 * whatever the effects drew below, one of the two tones stands out.
 * It grows with the [zoom], as the nodes do, but never shrinks below its size with no zoom.
 */
private fun DrawScope.drawSelectionHalo(center: Offset, zoom: Float, accent: Color) {
    val scale = max(1f, zoom)
    drawCircle(
        color = accent.copy(alpha = 0.20f),
        radius = SELECTED_NODE_RADIUS.dp.toPx() * scale,
        center = center,
    )
    val ring = SELECTED_NODE_INNER_RADIUS.dp.toPx() * scale
    drawCircle(color = Color.Black, radius = ring, center = center, style = Stroke(width = 4.dp.toPx()))
    drawCircle(color = Color.White, radius = ring, center = center, style = Stroke(width = 2.dp.toPx()))
}
