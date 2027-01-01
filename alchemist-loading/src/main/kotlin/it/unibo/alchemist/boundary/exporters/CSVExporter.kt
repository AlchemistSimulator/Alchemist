/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.exporters

import it.unibo.alchemist.boundary.extractors.AbstractDoubleExtractor
import it.unibo.alchemist.model.Environment
import it.unibo.alchemist.model.Position
import it.unibo.alchemist.model.Reaction
import it.unibo.alchemist.model.Time
import it.unibo.alchemist.model.times.DoubleTime
import it.unibo.alchemist.util.BugReporting
import java.io.File
import java.io.PrintStream
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SortedMap
import java.util.TimeZone
import kotlin.io.path.absolutePathString
import kotlin.io.path.createTempDirectory
import kotlin.reflect.KClass
import kotlin.reflect.full.isSuperclassOf
import org.slf4j.LoggerFactory

/**
 * Writes data provided by a number of extractors to a CSV file. The CSV uses '#' as the comment character.
 *
 * @param T the concentration type
 * @param P the position type
 * @property fileNameRoot the starting name of the file to export data to
 * @property interval the sampling time; defaults to [AbstractExporter.DEFAULT_INTERVAL]
 * @property decimalPlacesCount the maximum number of digits after the decimal point (default: 3).
 * Values with more decimal places are rounded, the others are written as they are.
 * It applies to every exported column, after the formatting performed by the extractors.
 * It differs from the precision of an extractor (see [AbstractDoubleExtractor]), which counts significant digits:
 * decimal places do not depend on the magnitude of the value, hence small values may be rounded to zero.
 * @property exportPath the directory to write exported files (temporary folder is used when omitted)
 * @property appendTime if true a timestamp is appended to the file name to avoid overwriting
 * @property fileExtension the extension for the exported files (default: 'csv')
 */
class CSVExporter<T, P : Position<P>> @JvmOverloads constructor(
    private val fileNameRoot: String = "",
    val interval: Double = DEFAULT_INTERVAL,
    val decimalPlacesCount: Int = 3,
    val exportPath: String = createTempDirectory("alchemist-export").absolutePathString()
        .also { logger.warn("No output folder specified but export required. Alchemist will export data in $it") },
    val fileExtension: String = "csv",
    private val appendTime: Boolean = false,
) : AbstractExporter<T, P>(interval) {

    private lateinit var outputPrintStream: PrintStream

    init {
        require(decimalPlacesCount >= 0) {
            "The number of decimal places must not be negative, but it was $decimalPlacesCount"
        }
    }

    override fun setup(environment: Environment<T, P>) {
        if (!File(exportPath).exists()) {
            File(exportPath).mkdirs()
        }
        val path = if (exportPath.endsWith(File.separator)) exportPath else "${exportPath}${File.separator}"
        val time = if (appendTime) "${System.currentTimeMillis()}" else ""
        val filePrefix = listOf(fileNameRoot, variablesDescriptor, time)
            .filter(String::isNotBlank)
            .joinToString(separator = "_")
        require(filePrefix.isNotEmpty()) {
            "No fileNameRoot provided for exporting data, no variables in the environment, and timestamp unset:" +
                "the file name would be empty. Please provide a file name."
        }
        outputPrintStream = PrintStream("$path$filePrefix.$fileExtension", Charsets.UTF_8.name())
        with(outputPrintStream) {
            println(SEPARATOR)
            print("# Alchemist log file - simulation started at: ")
            print(now())
            println(" #")
            println(SEPARATOR)
            println('#')
            print("# ")
            println(verboseVariablesDescriptor)
            println('#')
            println("# The columns have the following meaning: ")
            print("# ")
            dataExtractors.flatMap { it.columnNames }.forEach {
                print(it)
                print(" ")
            }
            outputPrintStream.println()
        }
        exportData(environment, null, DoubleTime(), 0)
    }

    override fun exportData(environment: Environment<T, P>, reaction: Reaction<T>?, time: Time, step: Long) {
        val line: String = dataExtractors.joinToString(separator = " ") { extractor ->
            val data = extractor.extractDataAsText(environment, reaction, time, step)
            val names = extractor.columnNames
            when {
                data.size <= 1 -> roundValues(data.values).joinToString(" ")
                // Labels and keys match
                data.size == names.size && data.keys.containsAll(names) ->
                    roundValues(
                        names.map { name ->
                            requireNotNull(data[name]) {
                                BugReporting.reportBug(
                                    "Bug in ${this::class.simpleName}",
                                    mapOf("key" to name, "data" to data),
                                )
                            }
                        },
                    ).joinToString(" ")
                // If the labels do not match keys, require predictable iteration order
                else -> {
                    require(data.hasPredictableIteration) {
                        BugReporting.reportBug(
                            """
                                Extractor "${extractor::class.simpleName}" is likely bugged:
                                1. the set of labels $names does not match the keys ${data.keys}, but iteration may fail as
                                2. it returned a map with non-predictable iteration order of type ${data::class.simpleName}"
                            """.trimIndent(),
                        )
                    }
                    roundValues(data.values).joinToString(" ")
                }
            }
        }
        outputPrintStream.println(line)
    }

    override fun close(environment: Environment<T, P>, time: Time, step: Long) {
        with(outputPrintStream) {
            println(SEPARATOR)
            print("# End of data export. Simulation finished at: ")
            print(now())
            println(" #")
            println(SEPARATOR)
            close()
        }
    }

    private fun roundValues(values: Collection<String>): List<String> = values.map { raw ->
        raw.toBigDecimalOrNull()
            ?.takeIf { it.scale() > decimalPlacesCount }
            ?.setScale(decimalPlacesCount, RoundingMode.HALF_UP)
            ?.toPlainString()
            ?: raw
    }

    private companion object {
        /**
         * Character used to separate comments from data on export files.
         */
        private const val SEPARATOR = "#####################################################################"

        private val logger = LoggerFactory.getLogger(CSVExporter::class.java)

        private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mmZ", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        private fun now(): String = dateFormat.format(Date())

        /**
         * Types listed here are supported as featuring a predictable iteration order.
         * New types that feature such support should be allow-listed here.
         */
        private val mapsWithPredictableIteration: List<KClass<out Map<*, *>>> = listOf(
            LinkedHashMap::class,
            SortedMap::class,
        )

        private val Map<String, Any>.hasPredictableIteration get() = mapsWithPredictableIteration.any { kclass ->
            kclass.isSuperclassOf(this::class)
        }
    }
}
