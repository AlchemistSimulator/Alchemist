/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.inspector

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import it.unibo.alchemist.boundary.composeui.model.InspectorState
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import it.unibo.alchemist.boundary.composeui.view.theme.OverlayMargin
import kotlinx.coroutines.launch

/** How long the inspector takes to slide in or out. */
internal const val INSPECTOR_SLIDE_MILLIS = 320

private const val INSPECTOR_FADE_MILLIS = 200

/**
 * The [inspector] sliding in from the right edge, [width] wide out of [availableWidth];
 * while it slides out, it keeps showing what it showed last.
 * Edits go to the simulation of [controller]; a refused value shows a dialog.
 */
@Composable
internal fun InspectorPanel(
    inspector: InspectorState?,
    width: Dp,
    availableWidth: Dp,
    onWidthChange: (Dp) -> Unit,
    controller: ComposeUiController,
) {
    val coroutineScope = rememberCoroutineScope()
    val nodes = controller.session.nodes
    var displayed by remember { mutableStateOf(inspector) }
    inspector?.let { displayed = it }
    AnimatedVisibility(
        visible = inspector != null,
        enter = expandHorizontally(tween(INSPECTOR_SLIDE_MILLIS)) + fadeIn(tween(INSPECTOR_FADE_MILLIS)),
        exit = shrinkHorizontally(tween(INSPECTOR_SLIDE_MILLIS)) + fadeOut(tween(INSPECTOR_FADE_MILLIS)),
    ) {
        displayed?.let { shown ->
            ResizableInspector(
                inspector = shown,
                width = width,
                availableWidth = availableWidth,
                onWidthChange = onWidthChange,
                actions = InspectorActions(
                    onDismiss = controller.edits.selection::dismissInspector,
                    onConcentrationSet = { nodeIds, molecule, value ->
                        coroutineScope.launch {
                            nodes.setConcentration(nodeIds, molecule, value).onFailure {
                                controller.edits.dialogs.show(
                                    "Invalid edit",
                                    it.message ?: "The simulation refused the change: $it",
                                )
                            }
                        }
                    },
                    onMoleculeRemoved = { nodeIds, molecule ->
                        coroutineScope.launch { nodes.removeMolecule(nodeIds, molecule) }
                    },
                    onValueEditorToggled = controller.edits.selection::toggleValueEditor,
                ),
                modifier = Modifier.padding(OverlayMargin).fillMaxHeight(),
            )
        }
    }
}
