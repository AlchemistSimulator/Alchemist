/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * Round lengths, 1, 2 or 5 times a power of ten, for scales and grids.
 */
internal object RoundLengths {
    private val STEPS = listOf(1.0, 2.0, 5.0, 10.0)

    /** The shortest round length not shorter than [length]; `null` if [length] is not positive. */
    fun atLeast(length: Double): Double? = candidates(length)?.first { it >= length }

    /** The longest round length not longer than [length]; `null` if [length] is not positive. */
    fun atMost(length: Double): Double? = candidates(length)?.last { it <= length }

    /** The indices of the multiples of [step] from [min] to [max]: 0 is the origin. */
    fun multiples(step: Double, min: Double, max: Double): LongRange =
        ceil(min / step).toLong()..floor(max / step).toLong()

    private fun candidates(length: Double): List<Double>? = length
        .takeIf { it > 0.0 && it.isFinite() }
        ?.let { 10.0.pow(floor(log10(it))) }
        ?.let { magnitude -> STEPS.map { it * magnitude } }
}
