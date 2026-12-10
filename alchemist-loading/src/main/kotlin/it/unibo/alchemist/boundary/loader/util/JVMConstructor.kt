/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.loader.util

import kotlin.reflect.KClass
import org.danilopianini.jirf.Factory
import org.danilopianini.jirf.InstancingImpossibleException
import org.slf4j.LoggerFactory

/**
 * A constructor for a JVM class of type [typeName].
 */
internal sealed class JVMConstructor(val typeName: String) {
    /**
     * Whether any parameter has been provided, regardless of the target type.
     */
    protected abstract val hasParameters: Boolean

    /**
     * Provided a JIRF [factory], builds an instance of the requested type [T] or fails gracefully,
     * returning a [Result<T>].
     */
    inline fun <reified T : Any> buildOrFind(factory: Factory): Result<T> = buildOrFind(T::class.java, factory)

    /**
     * Provided a JIRF [factory], builds an instance of the requested [type] T or fails gracefully,
     * returning a [Result<T>].
     */
    fun <T : Any> buildOrFind(type: Class<out T>, factory: Factory): Result<T> {
        val typeSearch = TypeSearch(typeName, type)
        val perfectMatches = typeSearch.perfectMatches
        return when (perfectMatches.size) {
            0 -> {
                val subOptimalMatches = typeSearch.subOptimalMatches
                when (subOptimalMatches.size) {
                    0 -> Result.failure(
                        IllegalStateException(
                            """
                            |No valid match for type $typeName among subtypes of ${type.simpleName}.
                            |Valid subtypes are: ${typeSearch.subTypes.map { it.simpleName }}
                            """.trimMargin(),
                        ),
                    )
                    1 -> Result.success(newInstance(subOptimalMatches.first().kotlin, factory)).also {
                        logger.warn(
                            "{} has been selected even though it is not a perfect match for {}",
                            subOptimalMatches.first().name,
                            typeName,
                        )
                    }
                    else -> Result.failure(
                        IllegalStateException(
                            "Multiple matches for $typeName as subtype of ${type.simpleName}: " +
                                "${perfectMatches.map { it.name }}. Disambiguation is required.",
                        ),
                    )
                }
            }
            1 -> runCatching { newInstance(perfectMatches.first().kotlin, factory) }
            else ->
                Result.failure(
                    IllegalStateException("Multiple perfect matches for $typeName: ${perfectMatches.map { it.name }}"),
                )
        }
    }

    /**
     * Builds an instance of [target], a class with constructors, with the parameters provided.
     */
    protected abstract fun <T : Any> instantiate(target: KClass<T>, factory: Factory): T

    /**
     * Why [target] could not be built from this specification: each of the [attempts] that failed,
     * described by what it tried, with its chain of causes, and the objects of the context.
     */
    protected fun failure(
        target: KClass<*>,
        factory: Factory,
        attempts: Map<String, Throwable>,
    ): IllegalArgumentException {
        val implicits = when {
            factory.singletonObjects.isEmpty() -> "|No singleton objects available in the context"
            else ->
                """
                |Implicitly available singleton objects in the context: ${
                    factory.singletonObjects.map { (type, it) -> "|  * $it # associated to type ${type.simpleName}" }
                        .joinToString(prefix = "\n", separator = ";\n", postfix = ".")
                }
                """.trim()
        }
        val summary = attempts.entries.withIndex().joinToString(separator = "\n") { (index, attempt) ->
            val causes = generateSequence(attempt.value) { it.cause }.withIndex().joinToString("\n") { (depth, cause) ->
                "|    failure message ${depth + 1} of ${cause::class.simpleName}: ${cause.shortMessage()}"
            }
            "| ${index + 1}. ${attempt.key} failed with exception(s):\n$causes"
        }
        val message = """
            |Could not create $this, requested as instance of ${target.simpleName}.
            $implicits
            |Failure list analysis:
            $summary
        """.trimMargin().trim()
        return IllegalArgumentException("Illegal Alchemist specification: $message").apply {
            attempts.values.forEach(::addSuppressed)
        }
    }

    // Objects have no constructor to call: their only instance is the one to use.
    private fun <T : Any> newInstance(target: KClass<T>, factory: Factory): T = target.objectInstance
        ?.also { require(!hasParameters) { "${target.simpleName} is an object, so it takes no parameters" } }
        ?: instantiate(target, factory)

    private fun Throwable.shortMessage(): String = takeIf { it is InstancingImpossibleException }
        ?.message
        ?.replace("it.unibo.alchemist.model.interfaces.", "")
        ?.replace("it.unibo.alchemist.boundary.", "i.u.a.b.")
        ?.replace("it.unibo.alchemist.model.", "i.u.a.m.")
        ?.replace("it.unibo.alchemist.", "i.u.a.")
        ?.replace("java.lang.", "")
        ?.replace("kotlin.", "")
        ?: message
        ?: "No message"

    private companion object {
        @JvmStatic
        private val logger = LoggerFactory.getLogger(JVMConstructor::class.java)
    }
}
