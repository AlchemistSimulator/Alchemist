/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.inspector

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import it.unibo.alchemist.boundary.composeui.model.ValueEditorState
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus

/** How much of the window the value editor takes, in each direction. */
private const val EDITOR_SHARE = 0.6f

/**
 * The large [editor], [end] away from the right edge so that it sticks to the left of the inspector.
 * Edits go to the simulation of [controller]; closing it gives the focus back to the viewport.
 */
@Composable
internal fun ValueEditorOverlay(editor: ValueEditorState, end: Dp, controller: ComposeUiController) {
    val viewportFocus = LocalViewportFocus.current
    Box(modifier = Modifier.fillMaxSize().padding(end = end)) {
        ValueEditor(
            editor = editor,
            onEdit = { text -> controller.session.nodes.setConcentration(editor.nodeIds, editor.molecule, text) },
            onClose = {
                controller.edits.selection.closeValueEditor()
                viewportFocus.requestFocus()
            },
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxWidth(EDITOR_SHARE).fillMaxHeight(EDITOR_SHARE),
        )
    }
}
