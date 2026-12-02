/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

@file:Suppress("ktlint:standard:property-naming", "ktlint:standard:function-naming")

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import it.unibo.alchemist.boundary.composeui.util.DoubleInt
import it.unibo.alchemist.boundary.composeui.util.Snapshots.isSampled
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_HIT_RADIUS
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.SimulationSnapshot
import kotlin.math.floor
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

internal const val FULL_EDGE_RENDER_LIMIT = 20_000
internal const val MAX_DRAWN_EDGES_PER_FRAME = 5_000
private const val SPATIAL_INDEX_THRESHOLD = 2_000
private const val SPATIAL_INDEX_CELL_SIZE = 64f

internal fun buildViewportSceneCache(
    snapshot: SimulationSnapshot?,
    viewportSize: IntSize,
    projection: ViewportProjection?,
): ViewportSceneCache {
    val nodes = snapshot?.nodes.orEmpty()
    val sampledLinks = snapshot?.links?.isSampled == true
    if (projection == null || nodes.isEmpty() || viewportSize.width == 0 || viewportSize.height == 0) {
        return ViewportSceneCache(nodes = nodes, sampledLinks = sampledLinks)
    }
    val baseCenters = nodes.map { node -> node.toViewportPosition(viewportSize, projection) }.toImmutableList()
    val nodeIndexById = nodes.withIndex().associate { (index, node) -> node.id to index }
    val indexedEdges = snapshot?.links?.links.orEmpty().mapNotNull { link ->
        val fromIndex = nodeIndexById[link.from] ?: return@mapNotNull null
        val toIndex = nodeIndexById[link.to] ?: return@mapNotNull null
        IndexedEdge(fromIndex = fromIndex, toIndex = toIndex)
    }.toImmutableList()
    val spatialIndex = if (nodes.size >= SPATIAL_INDEX_THRESHOLD) {
        NodeSpatialIndex(baseCenters)
    } else {
        null
    }
    return ViewportSceneCache(
        nodes = nodes,
        sampledLinks = sampledLinks,
        baseCenters = baseCenters,
        indexedEdges = indexedEdges,
        spatialIndex = spatialIndex,
    )
}

internal fun buildViewportFrame(
    cache: ViewportSceneCache,
    viewportSize: IntSize,
    camera: ViewportCameraState,
    showLinks: Boolean,
): ViewportFrame {
    if (cache.baseCenters.isEmpty() || viewportSize.width == 0 || viewportSize.height == 0) {
        return ViewportFrame.empty(cache.baseCenters.size)
    }
    val visibleBaseRect = camera
        .toBase(Rect(Offset.Zero, viewportSize.toSize()), viewportSize)
        .inflate(NODE_HIT_RADIUS / camera.zoom.coerceAtLeast(1e-6f))
    val visibleNodeIndices = cache.queryNodeIndices(visibleBaseRect)
    val mutableScreenPositions = MutableList<Offset?>(cache.baseCenters.size) { null }
    visibleNodeIndices.forEach { nodeIndex ->
        mutableScreenPositions[nodeIndex] = camera.toScreen(cache.baseCenters[nodeIndex], viewportSize)
    }
    val screenPositions = mutableScreenPositions.toImmutableList()
    return ViewportFrame(
        screenPositions = screenPositions,
        visibleNodeIndices = visibleNodeIndices,
        visibleEdges = cache.visibleEdges(screenPositions, showLinks),
    )
}

/** The links to draw between nodes on screen, if [showLinks]: all of them, or a few if only a sample was sent. */
private fun ViewportSceneCache.visibleEdges(
    screenPositions: List<Offset?>,
    showLinks: Boolean,
): ImmutableList<IndexedEdge> {
    val edgeBudget = when {
        !showLinks -> 0
        sampledLinks -> MAX_DRAWN_EDGES_PER_FRAME
        else -> indexedEdges.size
    }
    return indexedEdges
        .asSequence()
        .filter { edge -> screenPositions[edge.fromIndex] != null && screenPositions[edge.toIndex] != null }
        .take(edgeBudget)
        .toImmutableList()
}

internal fun ViewportSceneCache.findHitNode(
    viewportSize: IntSize,
    camera: ViewportCameraState,
    tapOffset: Offset,
    tapThresholdPx: Float,
): NodeSnapshot? {
    if (baseCenters.isEmpty()) {
        return null
    }
    val tapInBaseSpace = camera.toBase(tapOffset, viewportSize)
    val tapRadius = tapThresholdPx / camera.zoom.coerceAtLeast(1e-6f)
    val candidateIndices = queryNodeIndices(
        Rect(
            left = tapInBaseSpace.x - tapRadius,
            top = tapInBaseSpace.y - tapRadius,
            right = tapInBaseSpace.x + tapRadius,
            bottom = tapInBaseSpace.y + tapRadius,
        ),
    )
    val bestMatch = candidateIndices
        .minByOrNull { nodeIndex -> (baseCenters[nodeIndex] - tapInBaseSpace).getDistance() }
        ?.takeIf { nodeIndex -> (baseCenters[nodeIndex] - tapInBaseSpace).getDistance() <= tapRadius }
    return bestMatch?.let(nodes::get)
}

internal fun ViewportSceneCache.findNearestNode(
    viewportSize: IntSize,
    camera: ViewportCameraState,
    position: Offset,
): NodeSnapshot? {
    val target = camera.toBase(position, viewportSize)
    return baseCenters.indices
        .minByOrNull { nodeIndex -> (baseCenters[nodeIndex] - target).getDistanceSquared() }
        ?.let(nodes::get)
}

internal fun ViewportSceneCache.selectNodes(
    viewportSize: IntSize,
    camera: ViewportCameraState,
    selectionRect: Rect,
): List<Int> {
    if (baseCenters.isEmpty()) {
        return emptyList()
    }
    val selectionInBaseSpace = camera.toBase(selectionRect, viewportSize)
    return queryNodeIndices(selectionInBaseSpace)
        .filter { nodeIndex -> selectionInBaseSpace.contains(baseCenters[nodeIndex]) }
        .map { nodeIndex -> nodes[nodeIndex].id }
}

internal data class ViewportSceneCache(
    val nodes: List<NodeSnapshot> = emptyList(),
    val sampledLinks: Boolean = false,
    val baseCenters: ImmutableList<Offset> = persistentListOf(),
    val indexedEdges: ImmutableList<IndexedEdge> = persistentListOf(),
    val spatialIndex: NodeSpatialIndex? = null,
) {
    fun queryNodeIndices(rect: Rect): ImmutableList<Int> =
        spatialIndex?.query(rect) ?: baseCenters.indices.filter { index ->
            rect.contains(baseCenters[index])
        }.toImmutableList()
}

@Immutable
internal data class ViewportFrame(
    val screenPositions: ImmutableList<Offset?>,
    val visibleNodeIndices: ImmutableList<Int>,
    val visibleEdges: ImmutableList<IndexedEdge>,
) {
    companion object {
        fun empty(nodeCount: Int): ViewportFrame = ViewportFrame(
            screenPositions = List(nodeCount) { null }.toImmutableList(),
            visibleNodeIndices = persistentListOf(),
            visibleEdges = persistentListOf(),
        )
    }
}

@Immutable
internal data class IndexedEdge(val fromIndex: Int, val toIndex: Int)

internal class NodeSpatialIndex(positions: List<Offset>) {
    private val cells = mutableMapOf<DoubleInt, MutableList<Int>>()

    init {
        positions.forEachIndexed { index, position ->
            cells.getOrPut(cellKey(position)) { mutableListOf() }.add(index)
        }
    }

    fun query(rect: Rect): ImmutableList<Int> {
        if (rect.isEmpty) {
            return persistentListOf()
        }
        val minCellX = floor(rect.left / SPATIAL_INDEX_CELL_SIZE).toInt()
        val maxCellX = floor(rect.right / SPATIAL_INDEX_CELL_SIZE).toInt()
        val minCellY = floor(rect.top / SPATIAL_INDEX_CELL_SIZE).toInt()
        val maxCellY = floor(rect.bottom / SPATIAL_INDEX_CELL_SIZE).toInt()
        val matches = mutableListOf<Int>()
        for (cellX in minCellX..maxCellX) {
            for (cellY in minCellY..maxCellY) {
                cells[DoubleInt(cellX, cellY)]?.let(matches::addAll)
            }
        }
        return matches.toImmutableList()
    }

    private fun cellKey(position: Offset): DoubleInt = DoubleInt(
        floor(position.x / SPATIAL_INDEX_CELL_SIZE).toInt(),
        floor(position.y / SPATIAL_INDEX_CELL_SIZE).toInt(),
    )
}

private fun Rect.inflate(amount: Float): Rect = Rect(
    left = left - amount,
    top = top - amount,
    right = right + amount,
    bottom = bottom + amount,
)
