/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * How effect configurations are written and read.
 */
internal object EffectFormats {
    /** JSON, with each effect and group tagged by its `type`. */
    val json: Json = Json {
        serializersModule = SerializersModule {
            polymorphic(Effect::class) {
                subclass(Backdrop::class)
                subclass(Grid::class)
                subclass(PlainLinks::class)
                subclass(PlainNodes::class)
                subclass(ScaleBar::class)
            }
            polymorphic(EffectGroup::class) {
                subclass(SimpleEffectGroup::class)
            }
        }
    }
}
