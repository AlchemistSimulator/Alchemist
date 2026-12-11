/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.root

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.session.NoOpSession
import it.unibo.alchemist.boundary.composeui.view.app
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EffectsButtonTest {
    @Test
    fun `the ✦ button of the dock opens and closes the effect groups, as the bar at the edge does`() =
        runComposeUiTest {
            setContent { app(ComposeUiController(AlchemistUiState()) { NoOpSession }) }
            onNodeWithContentDescription("Show the effects (G)").performClick()
            onNodeWithText("Effect groups").assertExists()
            onNodeWithContentDescription("Hide the effects (G)").performClick()
            onNodeWithText("Effect groups").assertDoesNotExist()
            onNodeWithContentDescription("Show the effect groups").assertExists()
        }

    @Test
    fun `G opens and closes the effect groups`() = runComposeUiTest {
        setContent { app(ComposeUiController(AlchemistUiState()) { NoOpSession }) }
        onRoot().performKeyInput { pressKey(Key.G) }
        onNodeWithText("Effect groups").assertExists()
        onRoot().performKeyInput { pressKey(Key.G) }
        onNodeWithText("Effect groups").assertDoesNotExist()
    }

    @Test
    fun `Z opens and closes the environment inspector`() = runComposeUiTest {
        val controller = ComposeUiController(AlchemistUiState()) { NoOpSession }
        setContent { app(controller) }
        onRoot().performKeyInput { pressKey(Key.Z) }
        waitForIdle()
        assertTrue(controller.store.state.environmentOpen)
        onRoot().performKeyInput { pressKey(Key.Z) }
        waitForIdle()
        assertFalse(controller.store.state.environmentOpen)
    }

    @Test
    fun `the number keys hide and show the group they count to, if there is one`() = runComposeUiTest {
        val controller = ComposeUiController(AlchemistUiState()) { NoOpSession }
        setContent { app(controller) }
        fun enabled() = controller.store.state.effects.groups.map { it.enabled }
        val before = enabled()
        onRoot().performKeyInput { pressKey(Key.One) }
        assertEquals(listOf(!before.first()) + before.drop(1), enabled())
        onRoot().performKeyInput { pressKey(Key.NumPad1) }
        assertEquals(before, enabled())
        onRoot().performKeyInput { pressKey(Key.Nine) }
        assertEquals(before, enabled())
    }
}
