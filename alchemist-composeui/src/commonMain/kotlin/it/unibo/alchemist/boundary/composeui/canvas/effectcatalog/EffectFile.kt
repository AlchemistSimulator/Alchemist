/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.effectcatalog

import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import kotlinx.serialization.Serializable

/**
 * An [EffectConfiguration] as saved, with the [version] of the format, so that older files can still be read.
 *
 * @property version the version of the format the file was written in.
 * @property groups the groups, in drawing order.
 */
@Serializable
internal data class EffectFile(val version: Int, val groups: List<SimpleEffectGroup>) {
    /** The configuration saved, if this file is in a format that can be read. */
    fun toConfiguration(): EffectConfiguration {
        require(version in 1..VERSION) {
            "The effects are saved in version $version of the format, but only versions up to $VERSION can be read"
        }
        return EffectConfiguration(groups)
    }

    companion object {
        /** The version of the format written. */
        const val VERSION = 1

        /** [configuration], to be saved in the current format. */
        fun of(configuration: EffectConfiguration): EffectFile = EffectFile(
            VERSION,
            configuration.groups.map { SimpleEffectGroup(it.name, it.effects, it.enabled, it.opacity) },
        )
    }
}
