/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.composeui.canvas.grouping

import it.unibo.alchemist.boundary.composeui.canvas.Effect
import it.unibo.alchemist.boundary.composeui.canvas.effects.Nodes
import kotlin.test.Test
import kotlin.test.assertEquals

class StackingTest {
    private val a = Nodes(name = "a")
    private val b = Nodes(name = "b")
    private val c = Nodes(name = "c")
    private val one = SimpleEffectGroup("one", listOf(a, b))
    private val two = SimpleEffectGroup("two", listOf(c))
    private val effects = EffectConfiguration(listOf(one, two))

    @Test
    fun `an effect moves before the one where it goes, in its group or in another`() {
        val elsewhere = EffectStacking.moved(effects, at(0, 0), at(1, 0), copy = false)
        assertEquals(listOf(listOf(b), listOf(a, c)), effectsOf(elsewhere))
        val later = EffectStacking.moved(effects, at(0, 0), at(0, 2), copy = false)
        assertEquals(listOf(listOf(b, a), listOf(c)), effectsOf(later))
        assertEquals(effects, EffectStacking.moved(effects, at(0, 0), at(0, 1), copy = false))
    }

    @Test
    fun `a copied effect stays where it was too`() {
        val elsewhere = EffectStacking.moved(effects, at(0, 0), at(1, 1), copy = true)
        assertEquals(listOf(listOf(a, b), listOf(c, a)), effectsOf(elsewhere))
        val here = EffectStacking.moved(effects, at(0, 0), at(0, 0), copy = true)
        assertEquals(listOf(listOf(a, a, b), listOf(c)), effectsOf(here))
    }

    @Test
    fun `groups are added, moved, copied, shifted and removed like effects`() {
        val three = SimpleEffectGroup("three", emptyList())
        assertEquals(listOf(one, two, three), GroupStacking.added(effects, three, 2).groups)
        assertEquals(listOf(two, one), GroupStacking.moved(effects, 0, 2, copy = false).groups)
        assertEquals(listOf(one, two, one), GroupStacking.moved(effects, 0, 2, copy = true).groups)
        assertEquals(listOf(two, one), GroupStacking.shifted(effects, 0, up = true).groups)
        assertEquals(effects, GroupStacking.shifted(effects, 1, up = true))
        assertEquals(listOf(two), GroupStacking.removed(effects, 0).groups)
    }

    @Test
    fun `effects are added, shifted and removed within their group`() {
        assertEquals(listOf(listOf(a, b, c), listOf(c)), effectsOf(EffectStacking.added(effects, c, at(0, 2))))
        assertEquals(listOf(listOf(b, a), listOf(c)), effectsOf(EffectStacking.shifted(effects, at(0, 1), up = false)))
        assertEquals(effects, EffectStacking.shifted(effects, at(0, 1), up = true))
        assertEquals(listOf(listOf(a), listOf(c)), effectsOf(EffectStacking.removed(effects, at(0, 1))))
    }

    @Test
    fun `items are renamed, and shown or hidden`() {
        assertEquals("ONE", GroupStacking.renamed(effects, 0, "ONE").groups[0].name)
        assertEquals(false, GroupStacking.toggled(effects, 1).groups[1].enabled)
        assertEquals("C", EffectStacking.renamed(effects, at(1, 0), "C").groups[1].effects[0].name)
        assertEquals(false, EffectStacking.toggled(effects, at(1, 0)).groups[1].effects[0].enabled)
    }

    private companion object {
        fun at(group: Int, effect: Int) = EffectPlace(group, effect)

        fun effectsOf(effects: EffectConfiguration): List<List<Effect>> = effects.groups.map { it.effects }
    }
}
