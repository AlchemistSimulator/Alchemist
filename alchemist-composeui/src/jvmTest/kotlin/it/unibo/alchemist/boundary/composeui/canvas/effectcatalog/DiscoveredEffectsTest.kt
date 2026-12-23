/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */
package it.unibo.alchemist.boundary.composeui.canvas.effectcatalog

import it.unibo.alchemist.boundary.composeui.canvas.effects.Grid
import it.unibo.alchemist.boundary.composeui.canvas.grouping.EffectConfiguration
import it.unibo.alchemist.boundary.composeui.canvas.grouping.SimpleEffectGroup
import it.unibo.alchemist.boundary.composeui.custom.Halo
import it.unibo.alchemist.boundary.composeui.custom.Unmade
import it.unibo.alchemist.boundary.composeui.util.TestCatalogs
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DiscoveredEffectsTest {
    private val catalog = EffectCatalog.DISCOVERED

    @Test
    fun `the effects on the classpath are offered after the built-in ones, if they can be made without arguments`() {
        val types = catalog.effects.map { it::class }
        val builtIn = TestCatalogs.BUILT_IN.effects
        assertEquals(builtIn, catalog.effects.take(builtIn.size))
        assertContains(types, Halo::class)
        assertFalse(Unmade::class in types)
        assertEquals(types.distinct(), types)
    }

    @Test
    fun `the effects found are saved and read back with the built-in ones`() {
        val effects = EffectConfiguration(listOf(SimpleEffectGroup("Mine", listOf(Grid(), Halo(radius = 3f)))))
        assertEquals(effects, catalog.read(catalog.write(effects)))
    }
}
