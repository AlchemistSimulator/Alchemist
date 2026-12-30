/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.test

import it.unibo.alchemist.boundary.OutputMonitor
import it.unibo.alchemist.core.Simulation
import it.unibo.alchemist.model.Action
import it.unibo.alchemist.model.Capability
import it.unibo.alchemist.model.Condition
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.NetworkModel
import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.Reaction
import it.unibo.alchemist.model.Time
import it.unibo.alchemist.model.TimeDistributedReaction
import it.unibo.alchemist.model.TimeDistribution
import it.unibo.alchemist.test.AlchemistTesting.runInCurrentThread
import it.unibo.alchemist.util.KClasses.nonNullSimpleName
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.TimeUnit
import kotlin.test.assertContentEquals
import org.junit.jupiter.api.Assertions.assertEquals

private fun <T> Iterable<T>.ebeEquals(other: Iterable<T>, elementComparator: (T, T) -> Unit) {
    val thisList = this.toList()
    val otherList = other.toList()
    assertEquals(otherList.size, thisList.size)
    otherList.zip(thisList).forEach { [expected, actual] ->
        elementComparator(expected, actual)
    }
}

infix fun Condition<*>.shouldEqual(other: Condition<*>) {
    assertEquals(other::class, this::class, "Condition types don't match")
    assertEquals(other.isValid.current, isValid.current, "Condition validity doesn't match")
}

infix fun Action<*>.shouldEqual(other: Action<*>) {
    assertEquals(other::class, this::class, "Action types don't match")
}

infix fun TimeDistribution<*>.shouldEqual(other: TimeDistribution<*>) {
    assertEquals(other::class, this::class, "TimeDistribution types don't match")
}

infix fun Reaction<*>.shouldEqual(other: Reaction<*>) {
    assertEquals(other::class, this::class, "Actionable types don't match")
    assertEquals(other.nextOccurrence.current, nextOccurrence.current)
    if (this is TimeDistributedReaction<*> && other is TimeDistributedReaction<*>) {
        assertEquals(other.meanDelay, meanDelay)
        timeDistribution shouldEqual other.timeDistribution
    }
    conditions.ebeEquals(other.conditions) { expected, actual -> actual shouldEqual expected }
    actions.ebeEquals(other.actions) { expected, actual -> actual shouldEqual expected }
}

infix fun Capability<*>.shouldEqual(other: Capability<*>) {
    assertEquals(other::class, this::class, "Capability types don't match")
}

infix fun Node<*>.shouldEqual(other: Node<*>) {
    assertEquals(other.id, id)
    assertEquals(other.currentMoleculeCount, currentMoleculeCount)
    assertEquals(other.contents.current, contents.current)
    assertEquals(other.properties.size, properties.size)
    properties.ebeEquals(other.properties) { expected, actual -> actual shouldEqual expected }
    reactions.current.ebeEquals(other.reactions.current) { expected, actual -> actual shouldEqual expected }
}

infix fun NetworkModel<*>.shouldEqual(other: NetworkModel<*>) {
    assertEquals(other::class, this::class, "NetworkModel types don't match")
}

infix fun <T, P : Position<P>> Environment<T, P>.shouldEqual(other: Environment<T, P>) {
    assertEquals(other::class, this::class, "Environment types don't match")
    assertContentEquals(other.size, size, "Environment sizes don't match")
    assertContentEquals(other.sizeInDistanceUnits, sizeInDistanceUnits)
    assertEquals(other.incarnation::class, incarnation::class)
    assertEquals(other.dimensions, dimensions)
    assertEquals(other.isTerminated, isTerminated)
    assertContentEquals(other.sizeInDistanceUnits, sizeInDistanceUnits)
    networkModel shouldEqual other.networkModel
    val positions = nodes.current.sortedBy { it.id }.map { currentPositionOf(it) }
    val otherPositions = other.nodes.current.sortedBy { it.id }.map(other::currentPositionOf)
    positions.ebeEquals(otherPositions) { expected, actual -> assertEquals(expected, actual) }
    nodes.current.ebeEquals(other.nodes.current) { expected, actual ->
        actual shouldEqual expected
    }
    reactions.current.ebeEquals(other.reactions.current) { expected, actual -> actual shouldEqual expected }
    layers.toList().sortedBy { [molecule, _] -> molecule.toString() }.ebeEquals(
        other.layers.toList().sortedBy { [molecule, _] -> molecule.toString() },
    ) { [expectedFirst, expectedSecond], (val first, val second) ->
        assertEquals(expectedFirst, first, "Layer molecules don't match")
        positions.forEach { position ->
            assertEquals(
                expectedSecond.currentValueAt(position),
                second.currentValueAt(position),
                "Layer values at position $position don't match",
            )
        }
    }
}

fun <T, P : Position<P>> Simulation<T, P>.equalsForSteps(other: Simulation<T, P>, steps: Long) {
    assertEquals(other::class, this::class, "Simulation types don't match")
    outputMonitors.sortedBy { it::class.nonNullSimpleName }
        .ebeEquals(other.outputMonitors.sortedBy { it::class.nonNullSimpleName }) { expected, actual ->
            assertEquals(expected::class, actual::class, "OutputMonitor types don't match")
        }
    val expectedThread = Thread(null, other, "Alchemist-Test-Expected")
    val actualThread = Thread.currentThread()
    val syncMonitor = object : OutputMonitor<T, P> {
        val barrier = CyclicBarrier(2)
        override fun stepDone(environment: Environment<T, P>, reaction: Reaction<T>?, time: Time, step: Long) {
            barrier.await(1, TimeUnit.SECONDS)
            if (barrier.isBroken) {
                error("Barrier broken while waiting for step $step to complete")
            }
            if (Thread.currentThread() == actualThread) {
                assertEquals(other.currentTime, this@equalsForSteps.currentTime)
                assertEquals(other.step, this@equalsForSteps.step)
                this@equalsForSteps.environment shouldEqual other.environment
            }
            if (environment.simulation.step >= steps) {
                environment.simulation.terminate()
            }
            barrier.await(1, TimeUnit.SECONDS)
        }
    }
    addOutputMonitor(syncMonitor)
    other.addOutputMonitor(syncMonitor)
    expectedThread.start()
    other.play()
    runInCurrentThread()
    error.onSome { throw it }
    other.error.onSome { throw it }
}
