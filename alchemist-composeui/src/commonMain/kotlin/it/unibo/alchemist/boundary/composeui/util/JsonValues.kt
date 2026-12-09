/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Values as JSON. */
internal object JsonValues {
    /**
     * [value] as JSON, as simulation files and Kotlin give it: maps, lists, strings, numbers, booleans and `null`.
     * It fails on anything else.
     */
    fun of(value: Any?): JsonElement = when (value) {
        null -> JsonNull
        is JsonElement -> value
        is String -> JsonPrimitive(value)
        is Number -> JsonPrimitive(value)
        is Boolean -> JsonPrimitive(value)
        is Map<*, *> -> JsonObject(value.entries.associate { (key, item) -> key.toString() to of(item) })
        is Iterable<*> -> JsonArray(value.map(::of))
        is Array<*> -> JsonArray(value.map(::of))
        else -> throw IllegalArgumentException("$value is not a map, list, string, number, boolean or null")
    }
}
