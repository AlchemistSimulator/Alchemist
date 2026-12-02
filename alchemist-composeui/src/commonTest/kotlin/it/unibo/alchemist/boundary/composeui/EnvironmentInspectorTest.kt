/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.model.AlchemistUiState
import it.unibo.alchemist.boundary.composeui.model.InspectorState.Environment
import it.unibo.alchemist.boundary.composeui.model.InspectorState.SingleNode
import it.unibo.alchemist.boundary.composeui.util.TestControllers.catchUp
import it.unibo.alchemist.boundary.composeui.util.TestControllers.syncedDemo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest

class EnvironmentInspectorTest {
    @Test
    fun `the environment inspector shows while no node is selected, with the reactions it asks for`() = runTest {
        val controller = syncedDemo()
        controller.edits.selection.toggleEnvironment()
        catchUp()
        assertEquals(Environment(persistentListOf()), controller.store.state.inspector)
        controller.edits.selection.select(listOf(1))
        catchUp()
        assertIs<SingleNode>(controller.store.state.inspector)
        assertNull(controller.store.state.snapshot?.environment?.reactions)
        controller.edits.selection.clear()
        catchUp()
        assertIs<Environment>(controller.store.state.inspector)
    }

    @Test
    fun `the environment button switches from the selected nodes to the environment, and back to nothing`() = runTest {
        val controller = syncedDemo()
        controller.edits.selection.select(listOf(1, 2))
        catchUp()
        controller.edits.selection.toggleEnvironment()
        catchUp()
        assertEquals(emptyList(), controller.store.state.selectedNodeIds)
        assertIs<Environment>(controller.store.state.inspector)
        controller.edits.selection.toggleEnvironment()
        catchUp()
        assertNull(controller.store.state.inspector)
        assertFalse(controller.store.state.environmentOpen)
    }

    @Test
    fun `dismissing the environment inspector closes it`() {
        val open = AlchemistUiState().withEnvironmentToggled()
        assertIs<Environment>(open.inspector)
        val dismissed = open.withInspectorDismissed()
        assertNull(dismissed.inspector)
        assertFalse(dismissed.environmentOpen)
    }
}
