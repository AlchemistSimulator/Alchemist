/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.demo.DemoSession
import it.unibo.alchemist.boundary.composeui.demo.DemoUiState
import it.unibo.alchemist.boundary.composeui.view.effects.EffectFiles
import it.unibo.alchemist.boundary.composeui.view.root.AlchemistUiRoot
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController

/**
 * Application entry point, rendered consistently across supported platforms, offering the effects of [catalog],
 * saved and loaded through [files], if given.
 */
@Composable
internal fun app(
    controller: ComposeUiController = remember { ComposeUiController(DemoUiState.initial, ::DemoSession) },
    catalog: EffectCatalog = EffectCatalog.DISCOVERED,
    files: EffectFiles? = null,
) {
    val state by controller.store.stateFlow.collectAsState()
    AlchemistUiRoot(
        state = state,
        controller = controller,
        catalog = catalog,
        files = files,
    )
}
