/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

/**
 * Where an effect is: the index of its [group] in the configuration, and its index in the group, [effect].
 * As a destination, [effect] is where it goes, before the effect now there; the size of the group appends it.
 */
internal data class EffectPlace(val group: Int, val effect: Int)
