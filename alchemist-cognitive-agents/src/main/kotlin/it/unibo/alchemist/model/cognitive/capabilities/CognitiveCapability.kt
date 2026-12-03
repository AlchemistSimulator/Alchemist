/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

import it.unibo.alchemist.model.Capability
import it.unibo.alchemist.model.Molecule
import it.unibo.alchemist.model.Node.Companion.capability
import it.unibo.alchemist.model.Node.Companion.capabilityOrNull
import it.unibo.alchemist.model.cognitive.CognitiveModel

/**
 * Cognitive capability attached to a node.
 *
 * @param T the concentration type of the environment.
 */
interface CognitiveCapability<T> : Capability<T> {
    /**
     * The molecule used to signal danger in the environment, if any.
     */
    val danger: Molecule?

    /**
     * The pedestrian's cognitive model.
     */
    val cognitiveModel: CognitiveModel

    /**
     * The cognitive models of people considered influential for this pedestrian.
     *
     * @return a list of [CognitiveModel] instances representing influential people.
     */
    fun influentialPeople(): List<CognitiveModel> = node
        .capability<T, PerceptiveCapability<T>>()
        .senses
        .flatMap { it.value.influentialNodes() }
        .mapNotNull { it.capabilityOrNull<T, CognitiveCapability<T>>() }
        .map { it.cognitiveModel }
}
