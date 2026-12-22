/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.discovery

import it.unibo.alchemist.util.ClassPathScanner
import java.lang.reflect.Modifier
import org.slf4j.LoggerFactory

/**
 * Discovers the public subtypes of a kind on the classpath: each `object`, and an instance of each class made without
 * arguments.
 */
object ClassPathDiscoverer : Discoverer {
    private val logger = LoggerFactory.getLogger(ClassPathDiscoverer::class.java)

    override fun <T : Discoverable> discover(kind: DiscoverableKind<T>): List<T> =
        ClassPathScanner.subTypesOf(kind.type.java)
            .filter { Modifier.isPublic(it.modifiers) }
            .sortedBy { it.name }
            .mapNotNull { instanceOf(it, kind) }

    private fun <T : Discoverable> instanceOf(subtype: Class<out T>, kind: DiscoverableKind<T>): T? {
        val made = subtype.kotlin.objectInstance ?: subtype.constructors.find { it.parameterCount == 0 }?.newInstance()
        if (made == null) {
            logger.debug("{} is not discovered as a {}, as it needs arguments", subtype.name, kind.type.java.name)
        }
        return made?.let(kind.type.java::cast)
    }
}
