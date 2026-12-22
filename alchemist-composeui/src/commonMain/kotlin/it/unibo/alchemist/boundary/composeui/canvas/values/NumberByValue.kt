/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import androidx.compose.ui.unit.Density
import it.unibo.alchemist.boundary.composeui.canvas.CornerDrawing
import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.EffectParameter
import it.unibo.alchemist.boundary.composeui.canvas.ScreenScene
import it.unibo.alchemist.boundary.modelview.NodeSnapshot
import kotlinx.serialization.Serializable

/**
 * A number, such as a size or an angle: a [fixed] one, or, [byValue], from [lowest] for the lowest values
 * to [highest] for the highest, [reversed] if asked.
 *
 * @property fixed the number, when not by value.
 * @property byValue whether the number follows a value.
 * @property lowest the number of the lowest values.
 * @property highest the number of the highest values.
 * @property reversed whether the lowest values take the number of the highest, and the other way around.
 * @property value the value the number follows, and its key.
 */
@Serializable
data class NumberByValue(
    val fixed: Float,
    override val byValue: Boolean = false,
    val lowest: Float = fixed,
    val highest: Float = fixed,
    val reversed: Boolean = false,
    override val value: ValueSource = ValueSource(),
) : FollowsValue {
    /** The largest number this can give. */
    val largest: Float get() = if (byValue) maxOf(lowest, highest) else fixed

    /** The number of a value at [fraction] of the way from the lowest (0) to the highest (1). */
    fun at(fraction: Float): Float = when {
        byValue -> lowest + (highest - lowest) * (if (reversed) 1 - fraction else fraction)
        else -> fixed
    }

    /** The number of [node]; `null` if by value, but [node] has no value. */
    fun of(node: NodeSnapshot): Float? = fractionOf(node)?.let(::at)

    /** This number, with the range of its value fit to the values of [nodes]. */
    fun fittedTo(nodes: List<NodeSnapshot>): NumberByValue = copy(value = fittedValue(nodes))

    /**
     * The settings, named after [label], with sliders over [range], numbers within [bounds], changed through [set].
     */
    fun parameters(
        label: String,
        range: ClosedFloatingPointRange<Float>,
        bounds: ClosedFloatingPointRange<Float>,
        set: (NumberByValue) -> Effect,
    ): List<EffectParameter> = buildList {
        add(EffectParameter.Toggle("$label by value", byValue) { set(copy(byValue = it)) })
        if (byValue) {
            add(EffectParameter.Number("$label, lowest", lowest, range, bounds) { set(copy(lowest = it)) })
            add(EffectParameter.Number("$label, highest", highest, range, bounds) { set(copy(highest = it)) })
            add(EffectParameter.Toggle("Reverse ${label.lowercase()}", reversed) { set(copy(reversed = it)) })
            addAll(value.parameters(label) { set(copy(value = it)) })
        } else {
            add(EffectParameter.Number(label, fixed, range, bounds) { set(copy(fixed = it)) })
        }
    }

    /**
     * The key of the value, named after [label], with [opacity]: each value as tall as its number, compared with
     * the largest, in the color of the text; `null` if not by value, or hidden.
     */
    fun Density.keyDrawing(scene: ScreenScene, opacity: Float, label: String): CornerDrawing? =
        takeIf { byValue }?.run {
            val tallest = maxOf(largest, Float.MIN_VALUE)
            with(value.key) { drawing(scene, opacity, label, value, { textColor }) { at(it) / tallest } }
        }
}
