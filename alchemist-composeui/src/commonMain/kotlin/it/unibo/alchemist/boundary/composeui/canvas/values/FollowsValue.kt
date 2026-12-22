/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.values

import it.unibo.alchemist.boundary.modelview.NodeRequest
import it.unibo.alchemist.boundary.modelview.NodeSnapshot

/**
 * A setting that can follow a [value] read from each node, [byValue], with a key of its own.
 */
interface FollowsValue {
    /** Whether the setting follows the [value]. */
    val byValue: Boolean

    /** The value the setting follows, if [byValue], and its key. */
    val value: ValueSource

    /** What each node must carry for this setting. */
    val nodeRequest: NodeRequest get() = if (byValue) value.nodeRequest else NodeRequest()

    /**
     * Where the value of [node] falls between the lowest (0) and the highest (1); 0 if not [byValue],
     * and `null` if [byValue], but [node] has no value.
     */
    fun fractionOf(node: NodeSnapshot): Float? = if (byValue) value.of(node)?.let(value::fractionOf) else 0f

    /** The value, with its range fit to the values of [nodes], if [byValue]. */
    fun fittedValue(nodes: List<NodeSnapshot>): ValueSource =
        if (byValue) value.fittedTo(nodes.mapNotNull(value::of)) else value
}
