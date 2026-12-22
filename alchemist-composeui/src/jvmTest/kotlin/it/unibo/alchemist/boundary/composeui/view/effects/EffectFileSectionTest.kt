/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.effects

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.util.MemoryEffectFiles
import it.unibo.alchemist.boundary.composeui.view.state.ComposeUiStateStore
import it.unibo.alchemist.boundary.composeui.view.state.edits.DialogEdits
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectEdits
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectFileEdits
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EffectFileSectionTest {
    private val store = ComposeUiStateStore(AlchemistUiState())
    private val files = MemoryEffectFiles(suggestion = "suggested.json")
    private val edits = EffectFileEdits(files, EffectCatalog.BUILT_IN, EffectEdits(store), DialogEdits(store))

    @Test
    fun `the effects are saved to the path suggested, or to the one typed`() = runComposeUiTest {
        setContent { EffectFileSection(edits) }
        onNode(hasSetTextAction()).assertTextContains("suggested.json")
        onNodeWithContentDescription("Save the effects to the file").performClick()
        onNode(hasSetTextAction()).performTextReplacement("typed.json")
        onNodeWithContentDescription("Save the effects to the file").performClick()
        waitForIdle()
        assertEquals(setOf("suggested.json", "typed.json"), files.saved.keys)
    }

    @Test
    fun `the effects are loaded from the file chosen`() = runComposeUiTest {
        val grid = EffectConfiguration(listOf(SimpleEffectGroup("Grid only", listOf(Grid()))))
        files.saved["chosen.json"] = EffectCatalog.BUILT_IN.write(grid)
        files.picked = "chosen.json"
        setContent { EffectFileSection(edits) }
        onNodeWithContentDescription("Choose the effects file").performClick()
        onNode(hasSetTextAction()).assertTextContains("chosen.json")
        onNodeWithContentDescription("Load the effects from the file").performClick()
        waitForIdle()
        assertEquals(grid, store.state.effects)
    }
}
