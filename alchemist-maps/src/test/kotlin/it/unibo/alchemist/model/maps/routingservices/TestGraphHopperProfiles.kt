/*
 * Copyright (C) 2010-2027, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.model.maps.routingservices

import it.unibo.alchemist.model.maps.positions.LatLongPosition
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TestGraphHopperProfiles {
    private val service = GraphHopperRoutingService(
        checkNotNull(javaClass.classLoader.getResource("maps/cesena.pbf")),
    )
    private val start = LatLongPosition(44.1391, 12.2431)
    private val end = LatLongPosition(44.1475, 12.2360)

    @Test
    fun `every profile should find the closest allowed point`() = forEachProfile { options ->
        assertNotNull(service.allowedPointClosestTo(start, options), "No allowed point for ${options.profile.name}")
    }

    @Test
    fun `every profile should compute routes`() = forEachProfile { options ->
        val route = service.route(start, end, options)
        assertTrue(route.size() > 2, "No route along the streets for ${options.profile.name}")
        assertTrue(route.length() >= start.distanceTo(end), "Route too short for ${options.profile.name}")
    }

    private fun forEachProfile(check: (GraphHopperOptions) -> Unit) = GraphHopperOptions.allProfiles
        .map { GraphHopperOptions.optionsFor(profile = it.name) }
        .forEach(check)
}
