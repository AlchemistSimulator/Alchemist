/*
 * Copyright (C) 2010-2022, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.test

import it.unibo.alchemist.boundary.exporters.CSVExporter
import it.unibo.alchemist.boundary.exporters.GlobalExporter
import it.unibo.alchemist.model.positions.Euclidean2DPosition
import it.unibo.alchemist.test.AlchemistTesting.loadAlchemist
import it.unibo.alchemist.test.AlchemistTesting.runInCurrentThread
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TestCSVExporter {
    @Test
    fun `column order should replicate`() {
        val exporter = exportersOf("testCSVExportColumnAlignment.yml").first()
        val firstDataLine = exporter.dataFile("column-alignment")
            .readLines()
            .dropWhile { "d c b a" !in it } // remove the lines before the column names
            .drop(1) // not interested in the column names
            .first()
        assertContains(firstDataLine, "0 1 2 3")
    }

    @Test
    fun `decimals should have limited length`() {
        val exporters = exportersOf("testCSVExporter.yml")
        assertEquals(2, exporters.size)
        val precision2 = """(0\.0*\d\d|\d\.0*\d|\d\.\d|\d\d)(e(-|\+)\d+)?"""
        val lineRegex = Regex("""^$precision2(\s($precision2))+$""")
        val dataLines = exporters[1].dataFile("fixed-decimals_").dataLines()
        assertTrue(dataLines.isNotEmpty())
        dataLines.forEach { assertTrue(lineRegex.matches(it), "Unexpected number format in: $it") }
    }

    @Test
    fun `every column should be rounded independently`() {
        val exporter = exportersOf("testCSVExporterMultipleColumns.yml").first()
        val firstDataLine = exporter.dataFile("multiple-columns").dataLines().first()
        assertEquals(listOf("0.0", "1.23", "2.35", "3.0", "4.57"), firstDataLine.split(" "))
    }

    @Test
    fun `header should list the variables with their values`() {
        val fileContents = exportersOf("testCSVExporter.yml").first().dataFile("00-testing_csv_export_").readText()
        assertContains(fileContents, Regex("""([^\s=,]+)\s*=\s*([^,\s]+)"""))
    }

    @Test
    fun `negative numbers of decimal places should be rejected`() {
        val error = assertFailsWith<IllegalArgumentException> {
            CSVExporter<Any, Euclidean2DPosition>("negative", decimalPlacesCount = -1, exportPath = "unused")
        }
        assertContains(assertNotNull(error.message), "-1")
    }

    private fun exportersOf(simulationFile: String): List<CSVExporter<Any, Euclidean2DPosition>> {
        val simulation = loadAlchemist<Any, Euclidean2DPosition>(simulationFile)
        simulation.runInCurrentThread()
        return simulation.outputMonitors
            .filterIsInstance<GlobalExporter<Any, Euclidean2DPosition>>()
            .single()
            .exporters
            .filterIsInstance<CSVExporter<Any, Euclidean2DPosition>>()
    }

    private fun CSVExporter<*, *>.dataFile(prefix: String): File = assertNotNull(
        File(exportPath).listFiles()?.find { it.name.startsWith(prefix) && it.extension == fileExtension },
        "No file with prefix $prefix in $exportPath",
    )

    private fun File.dataLines(): List<String> = readLines().filter { it.isNotBlank() && !it.startsWith("#") }
}
