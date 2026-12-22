/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.modelview.ConcentrationSnapshot
import it.unibo.alchemist.boundary.modelview.MoleculeRequest
import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import it.unibo.alchemist.boundary.modelview.PropertyRequest
import kotlinx.serialization.Serializable

/**
 * A number read from each node, and where it falls between a minimum and a maximum,
 * for the effects that color, size or turn what they draw by it, with a [key] showing it.
 *
 * @property molecule the name of the molecule; none if empty.
 * @property property what the incarnation reads from the molecule; its concentration if empty.
 * @property scale how the values between [min] and [max] are spread.
 * @property automaticRange whether [min] and [max] are the lowest and highest finite values of the nodes shown.
 * @property min the lowest value, unless the range is automatic.
 * @property max the highest value, unless the range is automatic.
 * @property key the key of the value.
 */
@Serializable
data class ValueSource(
    val molecule: String = "",
    val property: String = "",
    val scale: ValueScale = ValueScale.LINEAR,
    val automaticRange: Boolean = true,
    val min: Float = 0f,
    val max: Float = 1f,
    val key: ValueKey = ValueKey(),
) {
    /** The name of what is read, as the keys show it. */
    val label: String get() = if (property.isEmpty()) molecule else "$molecule: $property"

    /** What each node must carry to read the value. */
    val nodeRequest: NodeRequest
        get() = when {
            molecule.isEmpty() -> NodeRequest()
            property.isEmpty() -> NodeRequest(molecules = MoleculeRequest.Only(setOf(molecule)))
            else -> NodeRequest(properties = setOf(PropertyRequest(molecule, property)))
        }

    /** The settings, those of the key included, named after [label], changed through [set]. */
    fun parameters(label: String, set: (ValueSource) -> Effect): List<EffectParameter> = buildList {
        add(EffectParameter.Molecule("$label molecule", molecule) { set(copy(molecule = it)) })
        add(EffectParameter.Text("$label property", property) { set(copy(property = it)) })
        add(
            EffectParameter.Choice("$label scale", scale.ordinal, ValueScale.entries.map { it.label }) {
                set(copy(scale = ValueScale.entries[it]))
            },
        )
        add(EffectParameter.Toggle("$label automatic range", automaticRange) { set(copy(automaticRange = it)) })
        if (!automaticRange) {
            add(EffectParameter.Number("$label minimum", min, VALUES, EVERY_VALUE) { set(copy(min = it)) })
            add(EffectParameter.Number("$label maximum", max, VALUES, EVERY_VALUE) { set(copy(max = it)) })
        }
        addAll(key.parameters(label) { set(copy(key = it)) })
    }

    /**
     * This value with its range fit to [values], if automatic; infinite values, such as those of gradients
     * not reached yet, are left out, as they would leave no room for the others.
     */
    fun fittedTo(values: List<Double>): ValueSource {
        val finite = values.takeIf { automaticRange }.orEmpty().filter(Double::isFinite)
        return when {
            finite.isEmpty() -> this
            else -> copy(min = finite.min().toFloat(), max = finite.max().toFloat())
        }
    }

    /** Where [value] falls between [min] (0) and [max] (1), spread by the [scale]. */
    fun fractionOf(value: Double): Float = scale.fraction(value, min.toDouble(), max.toDouble()).toFloat()

    /** The value in [node]; `null` if it has no number for it, or no molecule is chosen. True counts as 1. */
    fun of(node: NodeSnapshot): Double? = when {
        molecule.isEmpty() -> null
        property.isEmpty() ->
            node.molecules
                ?.firstOrNull { it.name == molecule }
                ?.concentration
                ?.let { concentration ->
                    when (concentration) {
                        is ConcentrationSnapshot.Numeric -> concentration.value
                        is ConcentrationSnapshot.Flag -> if (concentration.value) 1.0 else 0.0
                        else -> null
                    }
                }
        else -> node.properties?.firstOrNull { it.molecule == molecule && it.property == property }?.value
    }?.takeUnless(Double::isNaN)

    // Not private: kotlinx.serialization keeps the serializer of the class in its companion object.

    /** The limits of the settings. */
    companion object {
        private val EVERY_VALUE = -Float.MAX_VALUE..Float.MAX_VALUE
        private val VALUES = 0f..100f
    }
}
