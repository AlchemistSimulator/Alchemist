/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.modelview.util

import it.unibo.alchemist.boundary.kotlindsl.environment
import it.unibo.alchemist.boundary.kotlindsl.simulation2D
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.SupportedIncarnations
import it.unibo.alchemist.model.deployments.point
import it.unibo.alchemist.model.networks.connectWithinDistance
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.model.reactions.genericReaction
import it.unibo.alchemist.model.timedistributions.DiracComb
import it.unibo.alchemist.test.environmentTestReaction

/** Scenarios for the tests. */
internal object Scenarios {
    /**
     * Three nodes at (0, 0), (1, 0) and (5, 5), the first two linked, the first holding `x` = 3.0;
     * each with one reaction every time unit, and the environment with one every two.
     */
    fun threeNodes(): Environment<Any, Euclidean2DPosition> =
        simulation2D(SupportedIncarnations.get<Any, Euclidean2DPosition>("protelis").orElseThrow()) {
            environment {
                networkModel(connectWithinDistance(1.5))
                globalProgram(DiracComb(2.0), environmentTestReaction(DiracComb(2.0)))
                deployments {
                    listOf(0.0 to 0.0, 1.0 to 0.0, 5.0 to 5.0).forEachIndexed { index, (x, y) ->
                        deploy(point(x, y)) {
                            if (index == 0) {
                                contents { "x"(3.0) }
                            }
                            withTimeDistribution(DiracComb<Any>(1.0)) {
                                program(genericReaction())
                            }
                        }
                    }
                }
            }
        }.getDefault<Any, Euclidean2DPosition>().environment
}
