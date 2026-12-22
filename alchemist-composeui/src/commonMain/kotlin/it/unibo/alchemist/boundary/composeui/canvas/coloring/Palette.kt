/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.coloring

import androidx.compose.ui.graphics.Color
import it.unibo.alchemist.boundary.composeui.discovery.Discoverable
import it.unibo.alchemist.boundary.composeui.discovery.DiscoverableKind
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** How values are colored, from the lowest to the highest. */
interface Palette : Discoverable {
    /** Whether the colors depend on those of the lowest and highest values, which the user then picks. */
    val usesEnds: Boolean

    /** The color [fraction] of the way from the lowest values (0), colored [start], to the highest (1), [end]. */
    fun at(fraction: Float, start: Color, end: Color): Color

    /** How palettes are discovered. */
    companion object {
        /** The palettes, written in files as the color modes and the color maps. */
        val KIND: DiscoverableKind<Palette> = DiscoverableKind(
            Palette::class,
            SerializersModule {
                polymorphic(Palette::class) {
                    subclass(Blend::class, Blend.serializer())
                    subclass(Brightness::class, Brightness.serializer())
                    subclass(ColorMap::class, ColorMap.serializer())
                    subclass(Hue::class, Hue.serializer())
                }
            },
        )
    }
}
