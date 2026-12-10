/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

package it.unibo.alchemist.boundary.loader.util

import it.unibo.alchemist.util.BugReporting
import it.unibo.alchemist.util.ClassPathScanner
import java.lang.reflect.Constructor
import java.lang.reflect.Modifier
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.jvmErasure
import org.danilopianini.jirf.CreationResult
import org.danilopianini.jirf.Factory
import org.slf4j.LoggerFactory

/**
 * A [JVMConstructor] whose [parameters] are an ordered list (common case for any JVM language).
 * JIRF picks the constructor, filling in the objects of the context and converting the parameters.
 */
internal class OrderedParametersConstructor(type: String, val parameters: List<*> = emptyList<Any?>()) :
    JVMConstructor(type) {
    override val hasParameters: Boolean = parameters.isNotEmpty()

    override fun <T : Any> instantiate(target: KClass<T>, factory: Factory): T {
        /*
         * preprocess parameters:
         *
         * 1. take all constructors with at least the number of parameters passed
         * 2. find the constructor parameter receiving each provided one
         * 3. find the KClass of such parameter
         * 4. find the subclasses of that class, and see if any matches the provided type
         * 5. if so, build the parameter
         */
        logger.debug("Building a {} with {}", target.simpleName, parameters)
        val compatibleConstructors by lazy {
            target.constructors.filter { it.valueParameters.size >= parameters.size }
        }
        val built = parameters.mapIndexed { index, parameter ->
            if (parameter is JVMConstructor) { // We need to build the parameter first
                buildNested(parameter, index, compatibleConstructors, factory)
            } else {
                parameter
            }
        }
        val creationResult = factory.build(target.java, built)
        return creationResult.createdObject
            .orElseThrow {
                val attempts = creationResult.exceptions.mapKeys { (constructor, _) ->
                    "Constructor ${constructor.shorterToString()}"
                }
                failure(target, factory, attempts)
            }
            .also { creationResult.logErrors { message, arguments -> logger.warn(message, *arguments) } }
    }

    override fun toString(): String = "$typeName${parameters.joinToString(prefix = "(", postfix = ")")}"

    /**
     * Builds the [nested] object provided as the [index]-th of the [parameters],
     * as an instance of the type that the [candidates] constructors expect for it.
     *
     * @throws IllegalStateException if no constructor can receive it, if its type is ambiguous,
     * or if different constructors lead to different instances.
     */
    private fun buildNested(nested: JVMConstructor, index: Int, candidates: List<KFunction<*>>, jirf: Factory): Any {
        val indicesInConstructors = candidates.map { constructor ->
            // The parameters provided are the last ones of the constructor, as the first ones are usually implicit
            (constructor.valueParameters.lastIndex - parameters.lastIndex + index) to constructor
        }
        val possibleMappings = indicesInConstructors.flatMap { (mappedIndex, constructor) ->
            val potentialType = constructor.valueParameters[mappedIndex]
            val potentialJavaType = potentialType.type.jvmErasure.java
            val subtypes = ClassPathScanner.subTypesOf(potentialJavaType) + when {
                Modifier.isAbstract(potentialJavaType.modifiers) -> emptyList()
                else -> listOf(potentialJavaType)
            }
            // final types are their own only subtype: distinct()/Set prevents counting them twice
            val distinctSubtypes = subtypes.toSet()
            val compatibleSubtypes = distinctSubtypes.filter { subtype ->
                val subtypeName = if (nested.typeName.contains('.')) subtype.name else subtype.simpleName
                nested.typeName == subtypeName
            }
            when {
                compatibleSubtypes.isEmpty() -> {
                    logger.warn(
                        "Constructor {} discarded as {} is incompatible with parameter #{}:{}",
                        constructor,
                        nested,
                        mappedIndex,
                        potentialType.type,
                    )
                    emptyList()
                }
                compatibleSubtypes.size > 1 -> {
                    error(
                        "Ambiguous mapping: $compatibleSubtypes all match " +
                            "the requested type ${nested.typeName} " +
                            "for parameter #$mappedIndex:$potentialType of $constructor",
                    )
                }
                else -> {
                    val maybeParameter = nested.buildOrFind(compatibleSubtypes.first(), jirf)
                    listOf(maybeParameter.getOrThrow())
                }
            }
            // remove duplicates
        }.toSet()
        /*
         * possibleMappings contains the possible instances that can be used as parameter.
         * If none has been produced, no way has been found to build the parameter.
         * If one has been produced, it is used.
         * If more than one has been produced, different constructors may have produced different objects.
         * Typically, the latter case is due to a bad implementation of equals() and hashCode()
         * in the parameter class, so that two objects created with the same specification are not equal.
         *
         * The last case is reported as an error, as objects built with
         * the same procedure and parameters should
         * be equal in general. However, this may change in the future.
         */
        return when (possibleMappings.size) {
            0 -> error("Could not build parameter #$index defined as $nested")
            1 -> possibleMappings.first()
            else ->
                error(
                    """
                    Parameter #$index '$nested' produced ${possibleMappings.size} different instances:
                    $possibleMappings
                    A likely cause is that ${nested.typeName} does not implement equals() and hashCode() properly
                    """.trimIndent(),
                )
        }
    }

    private fun CreationResult<*>.logErrors(logger: (String, Array<Any?>) -> Unit) {
        for ((constructor, exception) in exceptions) {
            val extractMessages = generateSequence<Pair<Throwable?, String?>>(
                exception to exception.message,
            ) { (outer, _) ->
                outer?.cause to outer?.cause?.message
            }
            val errorMessages = extractMessages.takeWhile { it.first != null }
                .filter { !it.second.isNullOrBlank() }
                .map { (first, second) ->
                    checkNotNull(first) {
                        BugReporting.reportBug(
                            "Bug in ${JVMConstructor::class.qualifiedName}",
                            mapOf(
                                "first" to first,
                                "second" to second,
                                "constructor" to constructor,
                                "creation result" to this,
                            ),
                        )
                    }
                    "${first::class.simpleName}: $second"
                }.toList()
            logger(
                "Constructor {} failed for {} ",
                arrayOf(
                    constructor.shorterToString(),
                    if (errorMessages.isEmpty()) "unknown reasons" else "the following reasons:",
                ),
            )
            errorMessages.reversed().forEach { logger("  - $it", emptyArray()) }
        }
    }

    private companion object {
        @JvmStatic
        private val logger = LoggerFactory.getLogger(OrderedParametersConstructor::class.java)

        private fun Constructor<*>.shorterToString() =
            declaringClass.simpleName + parameterTypes.joinToString(prefix = "(", postfix = ")") { it.simpleName }
    }
}
