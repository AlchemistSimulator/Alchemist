/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.util

import it.unibo.alchemist.boundary.composeui.canvas.effectcatalog.EffectCatalog
import it.unibo.alchemist.boundary.composeui.canvas.effects.Backdrop
import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import it.unibo.alchemist.boundary.composeui.canvas.effects.PlainLinks
import it.unibo.alchemist.boundary.composeui.canvas.effects.ScaleBar
import it.unibo.alchemist.boundary.composeui.canvas.effects.Trajectories

/** Catalogs for the tests, which do not depend on what the platform discovers. */
internal object TestCatalogs {
    /** The effects of this module, in the order of their file. */
    val BUILT_IN = EffectCatalog(listOf(Backdrop(), Grid(), PlainLinks(), Nodes(), ScaleBar(), Trajectories()))
}
