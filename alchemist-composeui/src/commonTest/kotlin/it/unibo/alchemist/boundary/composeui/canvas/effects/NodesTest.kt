/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effects

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import it.unibo.alchemist.boundary.composeui.canvas.values.ColorByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.NumberByValue
import it.unibo.alchemist.boundary.composeui.canvas.values.ValueSource
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.MoleculeSnapshot
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.PropertyRequest
import it.unibo.alchemist.boundary.modelview.PropertySnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NodesTest {
    private val range = ValueSource(molecule = "distance", automaticRange = false, min = 0f, max = 10f)

    private val colored = Nodes(
        color = ColorByValue(
            Color.Gray,
            byValue = true,
            palette = "Blend",
            start = Color.Blue,
            end = Color.Red,
            value = range,
        ),
    )

    @Test
    fun `the nodes carry the molecule or the property chosen once something follows it, and nothing otherwise`() {
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("distance"))), colored.nodeRequest)
        assertEquals(
            NodeRequest(properties = setOf(PropertyRequest("distance", "<value> * 2"))),
            colored.withColorValue(range.copy(property = "<value> * 2")).nodeRequest,
        )
        assertEquals(NodeRequest(), Nodes(color = ColorByValue(Color.Gray, value = range)).nodeRequest)
        assertEquals(NodeRequest(), colored.withColorValue(range.copy(molecule = "")).nodeRequest)
    }

    @Test
    fun `each setting follows a value of its own`() {
        val speed = ValueSource(molecule = "speed")
        val both = colored.copy(radius = NumberByValue(1f, byValue = true, lowest = 2f, highest = 10f, value = speed))
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("distance", "speed"))), both.nodeRequest)
        val node = node(numeric(5.0))
        assertEquals(lerp(Color.Blue, Color.Red, 0.5f), both.color.of(node))
        assertNull(both.radius.of(node), "the node has no speed")
    }

    @Test
    fun `values go from the start color to the end one, stop at the ends, and can be reversed`() {
        assertEquals(Color.Blue, colorOf(colored, 0.0))
        assertEquals(lerp(Color.Blue, Color.Red, 0.25f), colorOf(colored, 2.5))
        assertEquals(Color.Red, colorOf(colored, 10.0))
        assertEquals(Color.Blue, colorOf(colored, -3.0))
        assertEquals(Color.Red, colorOf(colored, 42.0))
        assertEquals(Color.Red, colorOf(colored.copy(color = colored.color.copy(reversed = true)), 0.0))
    }

    @Test
    fun `true and false count as one and zero`() {
        val flags = colored.withColorValue(range.copy(max = 1f)).color
        assertEquals(1f, flags.fractionOf(node(ConcentrationSnapshot.Flag(true))))
        assertEquals(0f, flags.fractionOf(node(ConcentrationSnapshot.Flag(false))))
    }

    @Test
    fun `once something follows the value, nodes without a number for it are not drawn`() {
        assertNull(colored.color.of(node(ConcentrationSnapshot.Text("far"))))
        assertNull(colored.color.of(node(numeric(Double.NaN))))
        assertNull(colored.color.of(NodeSnapshot(id = 0, coordinates = listOf(0.0, 0.0))))
        assertNull(colored.withColorValue(range.copy(molecule = "other")).color.of(node(numeric(1.0))))
        val unmeasured = NodeSnapshot(id = 0, coordinates = listOf(0.0, 0.0))
        assertEquals(Nodes().color.fixed, Nodes().color.of(unmeasured))
    }

    @Test
    fun `with a property, the value is the number the incarnation read, not the concentration`() {
        val read = range.copy(property = "<value> * 2")
        val withProperty = node(numeric(1.0))
            .copy(properties = listOf(PropertySnapshot("distance", "<value> * 2", 5.0)))
        assertEquals(5.0, read.of(withProperty))
        assertNull(read.of(node(numeric(1.0))))
        assertNull(read.of(withProperty.copy(properties = listOf(PropertySnapshot("distance", "other", 5.0)))))
    }

    @Test
    fun `the value can set the size, the color, the rotation, or any of them, each reversible`() {
        val sized = NumberByValue(1f, byValue = true, lowest = 2f, highest = 10f, value = range)
        assertEquals(4f, sized.of(node(numeric(2.5))))
        assertEquals(8f, sized.copy(reversed = true).of(node(numeric(2.5))))
        val turned = NumberByValue(0f, byValue = true, lowest = 0f, highest = 360f, value = range)
        assertEquals(90f, turned.of(node(numeric(2.5))))
        assertEquals(1f, sized.copy(byValue = false).of(node(numeric(2.5))))
    }

    @Test
    fun `each value and its key are offered under the setting that follows it, and only while it does`() {
        val plain = Nodes().parameters.map { it.label }
        assertEquals(listOf("Shape", "Color by value", "Color", "Size by value", "Size"), plain.take(5))
        assertFalse(plain.any { "molecule" in it || "key" in it })
        val sized = colored.copy(radius = colored.radius.copy(byValue = true))
        val labels = sized.parameters.map { it.label }
        val colorValue = listOf("Color molecule", "Color property", "Color scale", "Color automatic range", "Color key")
        assertTrue((colorValue + listOf("Size molecule", "Size key", "Color map", "Color start")).all { it in labels })
        assertTrue(labels.indexOf("Color molecule") < labels.indexOf("Size by value"))
        val unsized = sized.copy(radius = sized.radius.copy(byValue = false))
            .parameters
            .map { it.label }
        assertFalse("Size molecule" in unsized || "Size key" in unsized)
        assertTrue("Color molecule" in unsized)
    }

    @Test
    fun `the rotation is offered, keyed and read only for shapes that look different when turned`() {
        val turned = Nodes(rotation = NumberByValue(0f, byValue = true, lowest = 0f, highest = 360f, value = range))
        val disc = turned.parameters.map { it.label }
        assertFalse(disc.any { it.startsWith("Rotation") })
        assertEquals(NodeRequest(), turned.nodeRequest)
        val square = turned.copy(shape = NodeShape.SQUARE)
        assertTrue("Rotation by value" in square.parameters.map { it.label })
        assertEquals(NodeRequest(molecules = MoleculeRequest.Only(setOf("distance"))), square.nodeRequest)
    }

    @Test
    fun `the range is set by hand or follows the finite values shown`() {
        val automatic = colored.withColorValue(range.copy(automaticRange = true))
        val values = listOf(4.0, Double.POSITIVE_INFINITY, -2.0, Double.NaN).map { node(numeric(it)) }
        val fitted = automatic.withColorValue(automatic.color.value.copy(min = -2f, max = 4f))
        assertEquals(fitted, automatic.fittedTo(values))
        assertEquals(colored, colored.fittedTo(values))
        assertEquals(automatic, automatic.fittedTo(listOf(node(numeric(Double.POSITIVE_INFINITY)))))
        assertEquals(Nodes(), Nodes().fittedTo(values))
    }

    private fun Nodes.withColorValue(value: ValueSource) = copy(color = color.copy(value = value))

    private fun colorOf(nodes: Nodes, value: Double): Color = checkNotNull(nodes.color.of(node(numeric(value))))

    private fun numeric(value: Double) = ConcentrationSnapshot.Numeric(value, value.toString())

    private fun node(concentration: ConcentrationSnapshot) = NodeSnapshot(
        id = 0,
        coordinates = listOf(0.0, 0.0),
        molecules = listOf(MoleculeSnapshot("distance", concentration, "Double")),
    )
}
