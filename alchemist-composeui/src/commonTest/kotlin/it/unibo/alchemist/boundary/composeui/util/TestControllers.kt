/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.demo.DemoSession
import it.unibo.alchemist.boundary.composeui.demo.DemoUiState
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

/** Controllers for the common tests. */
// runCurrent is experimental, and the only way to run the sync loop up to date without timing.
@OptIn(ExperimentalCoroutinesApi::class)
internal object TestControllers {
    /** Runs what is due now, such as the sync loop of [syncedDemo] after a change. */
    fun TestScope.catchUp() = runCurrent()

    /** A controller on the demo, kept in step with it as the UI does, until the test ends. */
    fun TestScope.syncedDemo(): ComposeUiController =
        ComposeUiController(DemoUiState.initial, ::DemoSession).also { controller ->
            backgroundScope.launch { controller.sync() }
            catchUp()
        }
}
