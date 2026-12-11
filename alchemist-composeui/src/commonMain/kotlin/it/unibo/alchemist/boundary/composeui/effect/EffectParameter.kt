/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * A setting of an effect, for the editor: its [label], its value, and the effect with the value changed.
 */
@Immutable
sealed interface EffectParameter {
    /** The name shown to the user. */
    val label: String

    /**
     * One of [options], the [selected] one; [set] gives the effect with another selected, by index.
     *
     * @property selected the index of the option chosen.
     * @property options the names of the options.
     * @property set the effect with the option at an index chosen.
     */
    class Choice(
        override val label: String,
        val selected: Int,
        val options: List<String>,
        val set: (Int) -> Effect,
    ) : EffectParameter

    /**
     * A number, usually in [range], the range of its slider; one typed beyond it widens the slider,
     * as long as it is within [bounds]. [set] gives the effect with another.
     *
     * @property value the number.
     * @property range the range of the slider.
     * @property bounds the range of the numbers allowed.
     * @property set the effect with another number.
     */
    class Number(
        override val label: String,
        val value: Float,
        val range: ClosedFloatingPointRange<Float>,
        val bounds: ClosedFloatingPointRange<Float> = 0f..Float.MAX_VALUE,
        val set: (Float) -> Effect,
    ) : EffectParameter {
        /** Limits of the numbers. */
        companion object {
            /** The numbers above zero. */
            val POSITIVE: ClosedFloatingPointRange<Float> = Float.MIN_VALUE..Float.MAX_VALUE
        }
    }

    /**
     * The name of a molecule; [set] gives the effect with another.
     *
     * @property value the name of the molecule, empty if none is chosen.
     * @property set the effect with another molecule.
     */
    class Molecule(
        override val label: String,
        val value: String,
        val set: (String) -> Effect,
    ) : EffectParameter

    /**
     * A color; [set] gives the effect with another.
     *
     * @property value the color.
     * @property set the effect with another color.
     */
    class Paint(
        override val label: String,
        val value: Color,
        val set: (Color) -> Effect,
    ) : EffectParameter

    /**
     * A text; [set] gives the effect with another.
     *
     * @property value the text.
     * @property set the effect with another text.
     */
    class Text(
        override val label: String,
        val value: String,
        val set: (String) -> Effect,
    ) : EffectParameter

    /**
     * Whether something holds; [set] gives the effect with the other value.
     *
     * @property value whether it holds.
     * @property set the effect with another value.
     */
    class Toggle(
        override val label: String,
        val value: Boolean,
        val set: (Boolean) -> Effect,
    ) : EffectParameter
}
