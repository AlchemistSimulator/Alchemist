/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.viewport

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.canvas.ScreenCorner
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.model.Labeled
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import it.unibo.alchemist.boundary.composeui.view.theme.Background
import it.unibo.alchemist.boundary.composeui.view.theme.Hud
import it.unibo.alchemist.boundary.composeui.view.theme.NODE_HIT_RADIUS
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin
import it.unibo.alchemist.boundary.composeui.view.theme.SELECTED_NODE_RADIUS
import it.unibo.alchemist.boundary.modelview.Snapshot
import kotlinx.coroutines.launch

private const val KEYBOARD_PAN_SPEED_PX_PER_SECOND = 900f

private val dragThreshold = 6.dp
private val actionButtonWidth = 56.dp
private val actionButtonHeight = 24.dp
private val actionGap = 6.dp

/** How far Ctrl+D puts the copies from the originals, down and right. */
private val cloneShift = 24.dp

/**
 * The simulation viewport: draws [snapshot] through [effects],
 * and handles camera, selection and node dragging.
 * The environment button sits in the top-right corner, moved inwards by [cornerPadding].
 * The other controls cover the edges of the viewport by [covered]: the effects fixed on screen and the summary
 * keep clear of them.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ViewportSurface(
    snapshot: Snapshot?,
    effects: EffectConfiguration,
    summary: List<Labeled<*>>,
    selectedNodeIds: List<Int>,
    controller: ComposeUiController,
    onToggleHelp: () -> Unit,
    onToggleControls: () -> Unit,
    onToggleEffects: () -> Unit,
    modifier: Modifier = Modifier,
    cornerPadding: PaddingValues = PaddingValues(0.dp),
    covered: PaddingValues = PaddingValues(0.dp),
) {
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var camera by remember { mutableStateOf(ViewportCameraState()) }
    var fixedProjection by remember { mutableStateOf<WorldProjection?>(null) }
    var drag by remember { mutableStateOf<ViewportDrag>(ViewportDrag.None) }
    var pointer by remember { mutableStateOf<Offset?>(null) }
    var heldPans by remember { mutableStateOf(emptySet<PanDirection>()) }
    val focusRequester = LocalViewportFocus.current
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
    val nodes = snapshot?.nodes.orEmpty()
    val candidateProjection = remember(nodes, viewportSize) { EuclideanProjection.fitting(nodes, viewportSize) }
    val projection = fixedProjection ?: candidateProjection
    LaunchedEffect(candidateProjection) {
        if (fixedProjection == null && candidateProjection != null) {
            fixedProjection = candidateProjection
        }
    }
    val sceneCache = remember(snapshot, viewportSize, projection) {
        buildViewportSceneCache(snapshot, viewportSize, projection)
    }
    val viewportFrame = remember(sceneCache, viewportSize, camera) {
        buildViewportFrame(sceneCache, viewportSize, camera)
    }
    val regionInView = remember(projection, camera, viewportSize) { projection?.regionInView(camera, viewportSize) }
    LaunchedEffect(regionInView) { regionInView?.let(controller.edits.viewport::show) }
    val selectedNodeIdSet = remember(selectedNodeIds) { selectedNodeIds.toHashSet() }
    val density = LocalDensity.current
    // Effects draw outside composition, so they cannot create their own.
    val textMeasurer = rememberTextMeasurer()
    val layoutDirection = LocalLayoutDirection.current
    val free = with(density) {
        Rect(
            left = covered.calculateLeftPadding(layoutDirection).toPx(),
            top = covered.calculateTopPadding().toPx(),
            right = viewportSize.width - covered.calculateRightPadding(layoutDirection).toPx(),
            bottom = viewportSize.height - covered.calculateBottomPadding().toPx(),
        )
    }
    // How far down the controls in the top corners reach, so that the drawings of the effects keep below them.
    var chromeBottom by remember { mutableStateOf(0f) }
    var environmentButtonBottom by remember { mutableStateOf(0f) }
    val clearances = mapOf(
        ScreenCorner.TOP_LEFT to (chromeBottom - free.top).coerceAtLeast(0f),
        ScreenCorner.TOP_RIGHT to (environmentButtonBottom - free.top).coerceAtLeast(0f),
    )
    val trailRecorder = remember { TrailRecorder() }
    // Recorded before drawing, so that the trails reach the snapshot drawn.
    val trails = remember(snapshot, effects.lookBack, effects.sampleSpacing) {
        trailRecorder.record(snapshot, effects.lookBack, effects.sampleSpacing)
        trailRecorder.trails
    }
    val dragThresholdPx = with(density) { dragThreshold.toPx() }
    val selectionActions = remember(nodes, viewportFrame, selectedNodeIdSet, density) {
        with(density) {
            SelectionActions.of(
                nodeCenters = nodes.indices
                    .filter { nodes[it].id in selectedNodeIdSet }
                    .mapNotNull(viewportFrame.screenPositions::getOrNull),
                margin = SELECTED_NODE_RADIUS.dp.toPx() * camera.zoom,
                buttonSize = Size(actionButtonWidth.toPx(), actionButtonHeight.toPx()),
                gap = actionGap.toPx(),
            )
        }
    }
    // The buttons show while the pointer is over the selection, and stay while Delete is held.
    val shownActions = selectionActions?.takeIf { actions ->
        (drag == ViewportDrag.None || drag is ViewportDrag.DeleteNodes) &&
            pointer?.let(actions.hoverArea::contains) == true
    }
    val gestures = ViewportGestures(
        sceneCache = sceneCache,
        viewportSize = viewportSize,
        camera = camera,
        projection = projection,
        selectedNodeIds = selectedNodeIdSet,
        tapThresholdPx = with(density) { NODE_HIT_RADIUS.dp.toPx() },
        dragThresholdPx = dragThresholdPx,
        selectionActions = shownActions,
    )
    val selectionRect = (drag as? ViewportDrag.Select)?.takeIf { it.length >= dragThresholdPx }?.rect
    val coroutineScope = rememberCoroutineScope()
    val send: (ViewportAction) -> Unit = { action -> coroutineScope.launch { controller.action() } }
    val clearSelection = { selectedNodeIds.isNotEmpty().also { if (it) send { edits.selection.clear() } } }
    val selectNearestNode = {
        pointer?.let(gestures::nearestNode)?.also { node -> send { edits.selection.select(listOf(node.id)) } } != null
    }
    val pan = { delta: Offset -> camera = camera.panBy(delta) }
    LaunchedEffect(heldPans) { panWhileHeld(heldPans, KEYBOARD_PAN_SPEED_PX_PER_SECOND, pan) }
    val accent = Hud.colors.canvasAccent
    Surface(
        modifier = modifier,
        color = Background,
        contentColor = Hud.colors.onCanvas,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coordinates -> viewportSize = coordinates.size }
                    .focusRequester(focusRequester)
                    .onFocusChanged { focus -> if (!focus.isFocused) heldPans = emptySet() }
                    .focusable()
                    .viewportSemantics(
                        nodeCount = snapshot?.nodeCount ?: 0,
                        showLinks = snapshot?.links != null,
                        selectedNodeCount = selectedNodeIds.size,
                        zoom = camera.zoom,
                        onClearSelection = clearSelection,
                        onZoomIn = { camera = camera.zoomIn(viewportSize) },
                        onZoomOut = { camera = camera.zoomOut(viewportSize) },
                        onPan = pan,
                    )
                    .viewportKeyboard(
                        onPanKey = { direction, pressed ->
                            heldPans = if (pressed) heldPans + direction else heldPans - direction
                        },
                        onSelectNearestNode = selectNearestNode,
                        onClearSelection = clearSelection,
                        onDeleteSelection = { gestures.deleteSelection()?.also(send) != null },
                        onCloneSelection = {
                            val shift = with(density) { cloneShift.toPx() }
                            gestures.cloneSelection(Offset(shift, shift))?.also(send) != null
                        },
                        onToggleHelp = onToggleHelp,
                        onToggleControls = onToggleControls,
                        onToggleEffects = onToggleEffects,
                        onToggleGroup = { index ->
                            (index < effects.groups.size).also { exists ->
                                if (exists) controller.edits.effects.groups.toggle(index)
                            }
                        },
                        onToggleEnvironment = controller.edits.selection::toggleEnvironment,
                    )
                    .onPointerEvent(PointerEventType.Press) { event ->
                        focusRequester.requestFocus()
                        event.changes.firstOrNull()?.let { change ->
                            drag = gestures.press(
                                position = change.position,
                                secondaryPressed = event.buttons.isSecondaryPressed,
                                ctrlPressed = event.keyboardModifiers.isCtrlPressed,
                                shiftPressed = event.keyboardModifiers.isShiftPressed,
                            )
                        }
                    }
                    .onPointerEvent(PointerEventType.Move) { event ->
                        event.changes.firstOrNull()?.let { change ->
                            pointer = change.position
                            val secondaryPressed = event.buttons.isSecondaryPressed
                            val lastPan = (drag as? ViewportDrag.Pan)?.last
                            if (secondaryPressed && lastPan != null) {
                                pan(change.position - lastPan)
                            }
                            drag = drag.movedTo(change.position, secondaryPressed)
                        }
                    }
                    .onPointerEvent(PointerEventType.Exit) { pointer = null }
                    .onPointerEvent(PointerEventType.Release) {
                        gestures.release(drag)?.let(send)
                        drag = ViewportDrag.None
                    }
                    .onPointerEvent(PointerEventType.Scroll) { event ->
                        event.changes.firstOrNull()
                            ?.takeIf { it.scrollDelta != Offset.Zero }
                            ?.let { change ->
                                camera =
                                    camera.zoomBy(viewportSize, change.position, change.scrollDelta.y)
                            }
                    },
            ) {
                drawScene(
                    nodes = nodes,
                    effects = effects,
                    frame = viewportFrame,
                    camera = camera,
                    selectedNodeIds = selectedNodeIdSet,
                    drag = drag,
                    accent = accent,
                    viewportSize = viewportSize,
                    projection = projection,
                    textMeasurer = textMeasurer,
                    free = free,
                    time = snapshot?.time,
                    trails = trails,
                    clearances = clearances,
                )
                selectionRect?.let { drawSelection(it, accent) }
            }
            shownActions?.let { SelectionActionsOverlay(it) }
            ViewportChrome(
                snapshot = snapshot,
                summary = summary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = covered.calculateLeftPadding(layoutDirection))
                    .padding(OverlayMargin)
                    .onGloballyPositioned { chromeBottom = it.boundsInParent().bottom },
            )
            InspectEnvironmentButton(
                onClick = controller.edits.selection::toggleEnvironment,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(cornerPadding)
                    .padding(OverlayMargin)
                    .onGloballyPositioned { environmentButtonBottom = it.boundsInParent().bottom },
            )
        }
    }
}
