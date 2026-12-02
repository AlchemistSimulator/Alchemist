/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui

import it.unibo.alchemist.boundary.composeui.model.InspectorState.NodeGroup
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.node
import it.unibo.alchemist.boundary.composeui.util.TestSnapshots.stateOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SceneReactionsTest {
    @Test
    fun `a group inspector carries the reactions of each node`() {
        val state = stateOf(node(1, 0.0, 0.0, reactions = listOf("fresh")), node(2, 1.0, 1.0))
        val inspector = assertIs<NodeGroup>(state.withSelection(listOf(1, 2)).inspector)
        assertEquals(mapOf(1 to listOf("fresh"), 2 to null), inspector.reactionsByNode)
    }
}
