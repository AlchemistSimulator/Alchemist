/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import it.unibo.alchemist.boundary.composeui.resources.Res
import kotlinx.serialization.json.Json

/**
 * The color maps the effects offer, read from [RESOURCE] among the resources of the UI:
 * a JSON list of maps, each with its `name` and its `stops`, as `#RRGGBB` or `#RRGGBBAA`.
 * A map added there is offered with no change to the code.
 */
object ColorMaps {
    /** Where the maps are, among the resources of the UI. */
    const val RESOURCE = "files/color-maps.json"

    /** The maps read so far: none until [load] is done. Drawing reads them, so it is drawn again once loaded. */
    var all: List<ColorMap> by mutableStateOf(emptyList())
        private set

    /** Reads the maps from the resources, once. */
    suspend fun load() {
        if (all.isEmpty()) {
            all = read(Res.readBytes(RESOURCE).decodeToString())
        }
    }

    /** The map called [name]; `null` if there is none, or the maps are not loaded yet. */
    fun named(name: String): ColorMap? = all.firstOrNull { it.name == name }

    /** The maps written in [text], a JSON list. */
    fun read(text: String): List<ColorMap> = Json.decodeFromString(text)
}
