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
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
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
import it.unibo.alchemist.boundary.composeui.view.theme.Background
import it.unibo.alchemist.boundary.composeui.view.theme.BackgroundVariant
import it.unibo.alchemist.boundary.composeui.view.theme.CanvasAccent
import it.unibo.alchemist.boundary.composeui.view.theme.GridLine
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_RADIUS
import it.unibo.alchemist.boundary.composeui.view.theme.SELECTED_NODE_INNER_RADIUS
import it.unibo.alchemist.boundary.composeui.view.theme.SELECTED_NODE_RADIUS
import it.unibo.alchemist.boundary.modelview.NodeSnapshot

/** Fills the viewport background. */
internal fun DrawScope.drawBackdrop() {
    drawRect(brush = Brush.verticalGradient(colors = listOf(BackgroundVariant.copy(alpha = 0.55f), Background)))
}

/** Draws the background grid and, when visible, the world axes. */
internal fun DrawScope.drawGrid(camera: ViewportCameraState) {
    val origin = size.center + camera.pan
    val step = GridSpacing.of(size.width, size.height, camera.zoom).pixels
    if (step > 0f && step.isFinite()) {
        gridLines(origin.x % step - step, step, size.width).forEach { x ->
            drawLine(
                color = GridLine.copy(alpha = 0.32f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
            )
        }
        gridLines(origin.y % step - step, step, size.height).forEach { y ->
            drawLine(
                color = GridLine.copy(alpha = 0.28f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
        }
    }
    if (origin.x in 0f..size.width) {
        drawAxis(start = Offset(origin.x, 0f), end = Offset(origin.x, size.height))
    }
    if (origin.y in 0f..size.height) {
        drawAxis(start = Offset(0f, origin.y), end = Offset(size.width, origin.y))
    }
}

/**
 * Draws the halos of the selected nodes, then the [effects],
 * moving the nodes being dragged along with the pointer;
 * when cloning, the nodes stay, and translucent copies follow the pointer.
 */
internal fun DrawScope.drawScene(
    nodes: List<NodeSnapshot>,
    effects: EffectConfiguration,
    frame: ViewportFrame,
    camera: ViewportCameraState,
    selectedNodeIds: Set<Int>,
    drag: ViewportDrag,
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
    frame.visibleNodeIndices
        .filter { nodes[it].id in selectedNodeIds }
        .forEach { nodeIndex -> centerOf(nodeIndex)?.let { center -> drawSelectionHalo(center, camera.zoom) } }
    val centers = frame.visibleNodeIndices.mapNotNull { index -> centerOf(index)?.let { nodes[index] to it } }
    val scene = DrawnScene(camera, projection, viewportSize, textMeasurer, free) {
        frame.visibleEdges.mapNotNull { edge ->
            centerOf(edge.fromIndex)?.let { start -> centerOf(edge.toIndex)?.let { end -> ScreenLink(start, end) } }
        }
    }
    drawEffects(effects, centers, scene)
    if (cloning) {
        frame.visibleNodeIndices.filter(::isDragged).forEach { nodeIndex ->
            frame.screenPositions[nodeIndex]?.let { position -> drawNodeCopy(position + movingDelta, camera.zoom) }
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

/** Draws the selection box. */
internal fun DrawScope.drawSelection(rect: Rect) {
    drawRect(color = CanvasAccent.copy(alpha = 0.14f), topLeft = rect.topLeft, size = rect.size)
    drawRect(
        color = CanvasAccent.copy(alpha = 0.75f),
        topLeft = rect.topLeft,
        size = rect.size,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

private fun DrawScope.drawAxis(start: Offset, end: Offset) {
    drawLine(color = GridLine.copy(alpha = 0.7f), start = start, end = end, strokeWidth = 1.6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawNodeCopy(center: Offset, zoom: Float) {
    drawCircle(color = CanvasAccent.copy(alpha = 0.35f), radius = NODE_RADIUS.dp.toPx() * zoom, center = center)
    drawCircle(
        color = CanvasAccent.copy(alpha = 0.6f),
        radius = NODE_RADIUS.dp.toPx() * zoom,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
}

private fun DrawScope.drawSelectionHalo(center: Offset, zoom: Float) {
    drawCircle(
        color = CanvasAccent.copy(alpha = 0.20f),
        radius = SELECTED_NODE_RADIUS.dp.toPx() * zoom,
        center = center,
    )
    drawCircle(
        color = CanvasAccent,
        radius = SELECTED_NODE_INNER_RADIUS.dp.toPx() * zoom,
        center = center,
        style = Stroke(width = 2.dp.toPx() * zoom),
    )
}

private fun gridLines(start: Float, step: Float, end: Float): Sequence<Float> =
    generateSequence(start) { it + step }.takeWhile { it < end }
