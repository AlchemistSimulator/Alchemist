/*
 * Copyright (C) 2010-2023, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.biochemistry

import it.unibo.alchemist.model.positions.Euclidean2DPosition

/**
 * A node's capability to behave as a cell with a circular area.
 */
interface CircularCellCapability : CellCapability<Euclidean2DPosition> {
    /**
     * The diameter of the cell.
     */
    val diameter: Double

    /**
     * The radius of the cell.
     */
    val radius: Double get() = diameter / 2
}
