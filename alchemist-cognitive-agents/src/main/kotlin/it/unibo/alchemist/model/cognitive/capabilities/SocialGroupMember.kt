/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.cognitive.capabilities

import it.unibo.alchemist.model.Node
import it.unibo.alchemist.model.capabilities.AbstractCapability
import it.unibo.alchemist.model.cognitive.Group
import it.unibo.alchemist.model.cognitive.groups.Alone
import it.unibo.alchemist.model.cognitive.groups.GenericGroup
import it.unibo.alchemist.util.KClasses.nonNullSimpleName

/**
 * A pedestrian belonging to a [group], [Alone] by default.
 */
data class SocialGroupMember<T>
@JvmOverloads
constructor(
    override val node: Node<T>,
    override val group: Group<T> = Alone(node),
) : AbstractCapability<T>(node),
    Social<T> {
    override fun cloneOnNewNode(node: Node<T>) = SocialGroupMember(node, GenericGroup(listOf(node)))

    override fun toString(): String = "${super.toString()}[group=${group::class.nonNullSimpleName}, size=${group.size}]"
}
