/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.canvas.dsl

import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration

/**
 * Groups of effects described in Kotlin, such as the `effects` of a `ComposeMonitor`.
 *
 * ```kotlin
 * effectGroups {
 *     group("Night") {
 *         +Backdrop(top = Color.Black, bottom = Color.Black)
 *         +Nodes(color = ColorByValue(Color.Cyan))
 *     }
 * }
 * ```
 */
class EffectGroups internal constructor(internal val configuration: EffectConfiguration)

/** The groups described by [build], drawn in the order they are written. */
fun effectGroups(build: EffectGroupsScope.() -> Unit): EffectGroups =
    EffectGroups(EffectConfiguration(EffectGroupsScope().apply(build).groups.toList()))
