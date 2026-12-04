/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.effect

/**
 * Something drawn over what comes before it, named, and shown or hidden: an effect, or a group of effects.
 * Changing it gives another [L].
 */
internal interface Stackable<out L : Stackable<L>> {
    /** Whether it is drawn. */
    val enabled: Boolean

    /** The name shown to the user. */
    val name: String

    /** This item, [enabled] or not. */
    fun withEnabled(enabled: Boolean): L

    /** This item, named [name]. */
    fun withName(name: String): L
}
