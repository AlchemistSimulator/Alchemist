/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A concentration: its text, plus its structure for numbers, booleans, collections and maps,
 * so that it can be used without parsing.
 * Items of collections and entries of maps are concentrations too.
 * Edits go back as text, parsed by the simulation.
 */
@Serializable
sealed interface ConcentrationSnapshot {
    /** The concentration as text. */
    val text: String

    /**
     * A number.
     *
     * @property value the number.
     * @property text the number as the simulation writes it, such as `3` for an integer.
     */
    @Serializable
    @SerialName("number")
    data class Numeric(
        val value: Double,
        override val text: String,
    ) : ConcentrationSnapshot

    /**
     * A boolean.
     *
     * @property value the boolean.
     */
    @Serializable
    @SerialName("boolean")
    data class Flag(
        val value: Boolean,
    ) : ConcentrationSnapshot {
        override val text: String get() = value.toString()
    }

    /**
     * Anything else, as text.
     *
     * @property text the concentration as text.
     */
    @Serializable
    @SerialName("text")
    data class Text(
        override val text: String,
    ) : ConcentrationSnapshot

    /**
     * A collection, such as a list, a set, a tuple, or an array.
     *
     * @property items the items.
     * @property unique whether it is a set.
     */
    @Serializable
    @SerialName("items")
    data class Items(
        val items: List<ConcentrationSnapshot>,
        val unique: Boolean = false,
    ) : ConcentrationSnapshot {
        override val text: String
            get() = items.joinToString(prefix = "[", postfix = "]", transform = ConcentrationSnapshot::text)
    }

    /**
     * A map.
     *
     * @property entries the entries.
     */
    @Serializable
    @SerialName("entries")
    data class Entries(
        val entries: List<Entry>,
    ) : ConcentrationSnapshot {
        override val text: String
            get() = entries.joinToString(prefix = "{", postfix = "}") { "${it.key.text}=${it.value.text}" }
    }

    /**
     * An entry of a map.
     *
     * @property key the key.
     * @property value the value.
     */
    @Serializable
    data class Entry(
        val key: ConcentrationSnapshot,
        val value: ConcentrationSnapshot,
    )

    /** Builds concentrations. */
    companion object {
        /** Shown in place of a collection holding itself, directly or not. */
        const val CYCLE = "(cycle)"

        /**
         * [concentration] as a [ConcentrationSnapshot].
         * Maps, iterables and arrays become [Entries] and [Items]; other values that are not numbers or booleans,
         * such as Scala collections, become [Text].
         */
        fun of(concentration: Any?): ConcentrationSnapshot = of(concentration, emptyList())

        private fun of(concentration: Any?, enclosing: List<Any>): ConcentrationSnapshot {
            val items = concentration.itemsOrNull()
            val inside = enclosing + listOfNotNull(concentration)
            return when {
                enclosing.any { it === concentration } -> Text(CYCLE)
                concentration is Number -> Numeric(concentration.toDouble(), concentration.toString())
                concentration is Boolean -> Flag(concentration)
                concentration is Map<*, *> -> Entries(
                    concentration.entries.map { (key, value) -> Entry(of(key, inside), of(value, inside)) },
                )
                items != null -> Items(items.map { of(it, inside) }, unique = concentration is Set<*>)
                else -> Text(concentration.toString())
            }
        }

        private fun Any?.itemsOrNull(): Iterable<*>? = when (this) {
            is Iterable<*> -> this
            is Array<*> -> asList()
            is IntArray -> asList()
            is LongArray -> asList()
            is DoubleArray -> asList()
            is FloatArray -> asList()
            is ShortArray -> asList()
            is ByteArray -> asList()
            is CharArray -> asList()
            is BooleanArray -> asList()
            else -> null
        }
    }
}
