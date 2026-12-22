/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.view.state

import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.util.MemoryEffectFiles
import it.unibo.alchemist.boundary.composeui.view.state.edits.DialogEdits
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectEdits
import it.unibo.alchemist.boundary.composeui.view.state.edits.EffectFileEdits
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class EffectFileEditsTest {
    private val store = ComposeUiStateStore(AlchemistUiState())
    private val files = MemoryEffectFiles()
    private val edits = EffectFileEdits(files, EffectCatalog.BUILT_IN, EffectEdits(store), DialogEdits(store))

    @Test
    fun `the effects saved are loaded back`() = runTest {
        val grid = EffectConfiguration(listOf(SimpleEffectGroup("Grid only", listOf(Grid()))))
        store.update { it.copy(effects = grid) }
        edits.save("mine.json")
        store.update { it.copy(effects = EffectConfiguration.DEFAULT) }
        edits.load("mine.json")
        assertEquals(grid, store.state.effects)
        assertNull(store.state.controls.dialog)
    }

    @Test
    fun `effects that cannot be read are told, and those drawn stay`() = runTest {
        files.saved["broken.json"] =
            """{ "version": 1, "groups": [ { "name": "G", "effects": [ { "effectType": "Nothing like this" } ] } ] }"""
        edits.load("broken.json")
        assertEquals(EffectConfiguration.DEFAULT, store.state.effects)
        assertEquals("Effects not loaded", store.state.controls.dialog?.title)
    }

    @Test
    fun `a file that cannot be read is told, and the effects drawn stay`() = runTest {
        edits.load("missing.json")
        assertEquals(EffectConfiguration.DEFAULT, store.state.effects)
        assertEquals("missing.json", store.state.controls.dialog?.message)
    }

    @Test
    fun `effects that cannot be written are told`() = runTest {
        files.failure = "The disk is full"
        edits.save("mine.json")
        assertEquals("Effects not saved", store.state.controls.dialog?.title)
        assertEquals("The disk is full", store.state.controls.dialog?.message)
    }
}
