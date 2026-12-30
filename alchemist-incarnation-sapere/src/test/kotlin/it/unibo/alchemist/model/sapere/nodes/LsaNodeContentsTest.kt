/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.sapere.nodes

import arrow.core.Option
import arrow.core.none
import arrow.core.some
import it.unibo.alchemist.model.Molecule
import it.unibo.alchemist.model.environments.Continuous2DEnvironment
import it.unibo.alchemist.model.incarnations.SAPEREIncarnation
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.model.sapere.ILsaMolecule
import it.unibo.alchemist.model.sapere.molecules.LsaMolecule
import kotlin.test.Test
import kotlin.test.assertEquals

class LsaNodeContentsTest {
    private val node = LsaNode(Continuous2DEnvironment(SAPEREIncarnation<Euclidean2DPosition>()))
    private val molecule = LsaMolecule("grad, 1")

    private fun count(contents: Map<Molecule, List<ILsaMolecule>>): Map<Molecule, Any?> =
        contents.mapValues { (_, value) -> value.single().getArg(0).rootNodeData }

    @Test
    fun `subscribers of the observable contents receive the molecule counts`() {
        val received = mutableListOf<Map<Molecule, Any?>>()
        node.contents.onChange(notifyOnRegistration = false) { received += count(it) }
        node.addLsa(molecule)
        node.addLsa(molecule)
        node.removeOneMatchedLsa(molecule)
        node.removeOneMatchedLsa(molecule)
        assertEquals(
            listOf<Map<Molecule, Any?>>(
                mapOf(molecule to 1.0),
                mapOf(molecule to 2.0),
                mapOf(molecule to 1.0),
                emptyMap(),
            ),
            received,
        )
    }

    @Test
    fun `the concentration of an LSA is present only if the node contains a matching LSA`() {
        val received = mutableListOf<Option<List<ILsaMolecule>>>()
        node.concentrationOf(molecule).onChange(notifyOnRegistration = true) { received += it }
        assertEquals(none(), node[molecule])
        node.addLsa(molecule)
        assertEquals(listOf<ILsaMolecule>(molecule).some(), node[molecule])
        node.removeOneMatchedLsa(molecule)
        assertEquals(listOf(none(), listOf<ILsaMolecule>(molecule).some(), none()), received)
    }

    @Test
    fun `observers of the molecule count read a node already updated`() {
        val other = LsaMolecule("other, 2")
        val received = mutableListOf<Triple<Int, Int, Int>>()
        node.moleculeCount.onChange(notifyOnRegistration = false) { count ->
            received += Triple(count, node.lsaSpace.size, node.matching(molecule).size)
        }
        node.addLsa(molecule)
        node.addLsa(molecule)
        node.addLsa(other)
        node.removeOneMatchedLsa(molecule)
        node.removeAllConcentrationOf(molecule as Molecule)
        assertEquals(
            listOf(Triple(1, 1, 1), Triple(2, 2, 2), Triple(3, 3, 2), Triple(2, 2, 1), Triple(1, 1, 0)),
            received,
        )
    }

    @Test
    fun `removing a molecule through the node API removes every copy from the LSA space`() {
        val other = LsaMolecule("other, 2")
        node.addLsa(molecule)
        node.addLsa(molecule)
        node.addLsa(other)
        node.removeAllConcentrationOf(molecule as Molecule)
        assertEquals(listOf<ILsaMolecule>(other), node.lsaSpace)
        assertEquals(mapOf<Molecule, Any?>(other to 1.0), count(node.contents.current))
        node.addLsa(molecule)
        assertEquals(mapOf<Molecule, Any?>(other to 1.0, molecule to 1.0), count(node.contents.current))
    }
}
