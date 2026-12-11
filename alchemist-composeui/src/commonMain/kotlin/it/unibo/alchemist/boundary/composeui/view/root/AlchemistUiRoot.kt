/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.root

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.effect.ColorMaps
import it.unibo.alchemist.boundary.composeui.effect.EffectCatalog
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.view.controls.LocalTextFocus
import it.unibo.alchemist.boundary.composeui.view.controls.TextFocus
import it.unibo.alchemist.boundary.composeui.view.effects.EffectEditorActions
import it.unibo.alchemist.boundary.composeui.view.effects.EffectFiles
import it.unibo.alchemist.boundary.composeui.view.effects.EffectsBar
import it.unibo.alchemist.boundary.composeui.view.inspector.INSPECTOR_SLIDE_MILLIS
import it.unibo.alchemist.boundary.composeui.view.inspector.InspectorPanel
import it.unibo.alchemist.boundary.composeui.view.inspector.ValueEditorOverlay
import it.unibo.alchemist.boundary.composeui.view.inspector.shownInspectorWidth
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectFileEdits
import it.unibo.alchemist.boundary.composeui.view.theme.AlchemistTheme
import it.unibo.alchemist.boundary.composeui.view.theme.Background
import it.unibo.alchemist.boundary.composeui.view.theme.HudColors
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus
import it.unibo.alchemist.boundary.composeui.view.viewport.ViewportSurface
import kotlinx.coroutines.launch

private val defaultInspectorWidth = 324.dp

/** The help button sits closer to the corner than the other panels. */
private val helpMargin = 8.dp

/**
 * Main shared screen for the simulator UI: the viewport fills the window, and the other controls float over it.
 */
@Composable
internal fun AlchemistUiRoot(
    state: AlchemistUiState,
    controller: ComposeUiController,
    catalog: EffectCatalog,
    files: EffectFiles? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val fileEdits = files?.let {
        remember(it, catalog, controller) {
            EffectFileEdits(it, catalog, controller.edits.effects, controller.edits.dialogs)
        }
    }
    val transport = controller.session.transport
    LaunchedEffect(controller) { controller.sync() }
    // The effects draw blends until the color maps are read; then, they are drawn again with the maps.
    LaunchedEffect(ColorMaps) { ColorMaps.load() }
    // The panels follow the canvas, under the effects.
    AlchemistTheme(colors = remember(state.effects) { HudColors.over(state.effects.canvasOver(Background)) }) {
        ScaledToWindow(Modifier.fillMaxSize()) {
            val textFocus = remember { TextFocus() }
            CompositionLocalProvider(
                LocalViewportFocus provides remember { FocusRequester() },
                LocalTextFocus provides textFocus,
            ) {
                state.controls.dialog?.let { ErrorDialog(it, onDismiss = controller.edits.dialogs::dismiss) }
                // The value editor is outside the Space shortcut, so that its text can have spaces.
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    var inspectorWidth by remember { mutableStateOf(defaultInspectorWidth) }
                    val inspectorRoom = maxWidth - OverlayMargin * 2
                    // Follows the inspector as it slides, so neither it nor the dock covers the corner of the viewport.
                    val inspectorShare by animateFloatAsState(
                        targetValue = if (state.inspector == null) 0f else 1f,
                        animationSpec = tween(INSPECTOR_SLIDE_MILLIS),
                    )
                    val inspectorSpace = shownInspectorWidth(inspectorWidth, inspectorRoom) + OverlayMargin
                    var barHeight by remember { mutableStateOf(0.dp) }
                    var effectsWidth by remember { mutableStateOf(0.dp) }
                    var effectsOpen by remember { mutableStateOf(false) }
                    var dockVisible by remember { mutableStateOf(true) }
                    var helpVisible by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .playPauseOnSpace(
                                controls = state.controls,
                                textFocus = textFocus,
                                onPlay = { coroutineScope.launch { transport.play() } },
                                onPause = { coroutineScope.launch { transport.pause() } },
                            ),
                    ) {
                        ViewportSurface(
                            snapshot = state.snapshot,
                            effects = state.effects,
                            summary = state.summary,
                            selectedNodeIds = state.selectedNodeIds,
                            controller = controller,
                            onToggleHelp = { helpVisible = !helpVisible },
                            onToggleControls = { dockVisible = !dockVisible },
                            onToggleEffects = { effectsOpen = !effectsOpen },
                            modifier = Modifier.fillMaxSize(),
                            cornerPadding = PaddingValues(end = inspectorSpace * inspectorShare),
                            covered = PaddingValues(
                                start = effectsWidth,
                                end = inspectorSpace * inspectorShare,
                                bottom = barHeight + helpMargin,
                            ),
                        )
                        Row(modifier = Modifier.fillMaxSize()) {
                            EffectsBar(
                                effects = state.effects,
                                actions = EffectEditorActions.of(controller.edits.effects),
                                files = fileEdits,
                                catalog = catalog,
                                open = effectsOpen,
                                onOpenChange = { open -> effectsOpen = open },
                                onWidthChanged = { width -> effectsWidth = width },
                            )
                            ControlsOverlay(
                                controls = state.controls,
                                nodeCount = state.nodeCount,
                                controller = controller,
                                dockVisible = dockVisible,
                                onToggleDock = { dockVisible = !dockVisible },
                                onBarHeightChanged = { height -> barHeight = height },
                                helpVisible = helpVisible,
                                onToggleHelp = { helpVisible = !helpVisible },
                                effectsOpen = effectsOpen,
                                onToggleEffects = { effectsOpen = !effectsOpen },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(helpMargin),
                            )
                            InspectorPanel(
                                inspector = state.inspector,
                                width = inspectorWidth,
                                availableWidth = inspectorRoom,
                                onWidthChange = { width -> inspectorWidth = width },
                                controller = controller,
                            )
                        }
                    }
                    state.valueEditor?.let { editor ->
                        // The editor sticks to the left of the inspector, so it shrinks as the inspector widens.
                        val end = if (state.inspector == null) OverlayMargin else inspectorSpace
                        ValueEditorOverlay(editor = editor, end = end, controller = controller)
                    }
                }
            }
        }
    }
}
