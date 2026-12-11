/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.root

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import it.unibo.alchemist.boundary.composeui.model.SimulationControlsState
import it.unibo.alchemist.boundary.composeui.view.controls.DockTextField
import it.unibo.alchemist.boundary.composeui.view.controls.LocalTextFocus
import it.unibo.alchemist.boundary.composeui.view.controls.TextFocus
import it.unibo.alchemist.boundary.composeui.view.viewport.LocalViewportFocus
import it.unibo.alchemist.boundary.modelview.SimulationStatus
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PlayPauseShortcutTest {
    @Test
    fun `space reaches a text box, and plays the simulation elsewhere`() = runComposeUiTest {
        var plays = 0
        var spaces = 0
        var typed by mutableStateOf("")
        setContent {
            val textFocus = remember { TextFocus() }
            val viewportFocus = remember { FocusRequester() }
            LaunchedEffect(viewportFocus) { viewportFocus.requestFocus() }
            CompositionLocalProvider(LocalViewportFocus provides viewportFocus, LocalTextFocus provides textFocus) {
                Column(
                    modifier = Modifier.playPauseOnSpace(
                        controls = SimulationControlsState(status = SimulationStatus.PAUSED),
                        textFocus = textFocus,
                        onPlay = { plays++ },
                        onPause = {},
                    ),
                ) {
                    DockTextField(
                        label = null,
                        value = typed,
                        error = null,
                        onValueChange = { typed = it },
                        onSubmit = {},
                        width = 120.dp,
                        // The test sends keys, not typed characters: it counts the spaces the box gets.
                        modifier = Modifier.testTag("box").onPreviewKeyEvent { event ->
                            if (event.key == Key.Spacebar && event.type == KeyEventType.KeyDown) {
                                spaces++
                            }
                            false
                        },
                    )
                    Box(
                        modifier = Modifier.focusRequester(viewportFocus).focusable().testTag("viewport"),
                    )
                }
            }
        }
        waitForIdle()
        onRoot().performKeyInput { pressKey(Key.Spacebar) }
        waitForIdle()
        assertEquals(1, plays)
        onNodeWithTag("box").performClick()
        onNodeWithTag("box").performKeyInput { pressKey(Key.Spacebar) }
        waitForIdle()
        assertEquals(1, plays)
        assertEquals(1, spaces)
    }
}
