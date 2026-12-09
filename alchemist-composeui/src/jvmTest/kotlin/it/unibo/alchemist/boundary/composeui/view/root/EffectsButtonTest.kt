/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.root

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.session.NoOpSession
import it.unibo.alchemist.boundary.composeui.view.app
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class EffectsButtonTest {
    @Test
    fun `the ✦ button of the dock opens and closes the effect groups, as the bar at the edge does`() =
        runComposeUiTest {
            setContent { app(ComposeUiController(AlchemistUiState()) { NoOpSession }) }
            onNodeWithContentDescription("Show the effects").performClick()
            onNodeWithText("Effect groups").assertExists()
            onNodeWithContentDescription("Hide the effects").performClick()
            onNodeWithText("Effect groups").assertDoesNotExist()
            onNodeWithContentDescription("Show the effect groups").assertExists()
        }
}
