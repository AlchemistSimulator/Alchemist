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
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.valueParameters
import kotlin.reflect.jvm.jvmErasure
import net.pearx.kasechange.splitToWords
import org.danilopianini.jirf.Factory
import org.slf4j.LoggerFactory

/**
 * A [JVMConstructor] whose parameters are named, and hence stored in a [parametersMap]
 * (no pure Java class works with named parameters now, Kotlin-only).
 * Each name goes to the parameter called the same, ignoring case and word separators;
 * the parameters not named take their default value, or the object of the context of their type.
 */
internal class NamedParametersConstructor(
    type: String,
    val parametersMap: Map<*, *> = emptyMap<Any?, Any?>(),
) : JVMConstructor(type) {
    override val hasParameters: Boolean = parametersMap.isNotEmpty()

    private val providedNames = parametersMap.keys.map { it.toString() }

    override fun <T : Any> instantiate(target: KClass<T>, factory: Factory): T {
        // Provided names that could be interpreted as more than one parameter of the same constructor
        // Alchemist supports also kebab-case, so my-parameter, myParameter, and MyParameter cannot be told apart
        val ambiguousNames: Map<String, Set<String?>> = providedNames.associateWith { providedName ->
            target.constructors.flatMap { constructor ->
                constructor.valueParameters
                    .filter { it.name.couldBeInterpretedAs(providedName) }
                    .takeIf { it.size > 1 }
                    .orEmpty()
            }.map { it.name }.toSet()
        }.filterValues { it.isNotEmpty() }
        require(ambiguousNames.isEmpty()) {
            """
            |Ambiguous named parameters for ${target.simpleName}: ${
                ambiguousNames.entries.joinToString { (provided, names) -> "'$provided' could be any of $names" }
            }.
            |Parameter names are matched ignoring case and word separators (camelCase, snake_case, kebab-case, ...),
            |so parameters whose names differ only in case or separators cannot be told apart by name.
            |Either rename the parameters of ${target.qualifiedName} so that their names differ in their words,
            |or build the simulation with the Kotlin DSL.
            """.trimMargin()
        }
        val attempts = target.constructors.associateWith { bind(it, factory) }
        val bindings = attempts.values.mapNotNull { it.getOrNull() }
        /*
         * As Kotlin does with overloads, prefer the constructors taking the names as they are,
         * then those converting fewer values, then those filling in fewer default values.
         */
        val preferred = bindings.filter { it.exact }.ifEmpty { bindings }
            .fewest { it.conversions }
            .fewest { it.defaults }
        if (preferred.isEmpty()) {
            val reasons = attempts.mapNotNull { (constructor, binding) ->
                binding.exceptionOrNull()?.let { constructor.valueParameters.namedParametersDescriptor() to it }
            }
            throw failure(target, factory, reasons.toMap())
        }
        require(preferred.size == 1) {
            """
            |Ambiguous constructors resolution for ${target.simpleName} with named parameters $providedNames.
            |${ preferred.joinToString("\n|") {
                "Match: ${it.constructor.valueParameters.namedParametersDescriptor()}"
            } }
            |Available constructors have the following *named* parameters:
            """.trimMargin() + target.constructors.description()
        }
        val binding = preferred.single()
        if (!binding.exact) {
            logger.warn(
                "Alchemist had to replace some parameter names to match the constructor signature of {}: {}",
                target.simpleName,
                binding.names.entries.associate { (parameter, name) -> name to parameter.name },
            )
        }
        logger.debug("Building a {} with {}", target.simpleName, parametersMap)
        return runCatching { binding.constructor.callBy(binding.arguments) }.getOrElse { problem ->
            val constructor = binding.constructor.valueParameters.namedParametersDescriptor()
            throw failure(target, factory, mapOf(constructor to problem))
        }
    }

    override fun toString(): String = "$typeName($parametersMap)"

    /**
     * How [constructor] takes the parameters provided, if it takes all of them, each as a value of the type of its
     * parameter, and leaves out only optional parameters and the objects of the context; otherwise, why it does not.
     */
    private fun <T> bind(constructor: KFunction<T>, factory: Factory): Result<Binding<T>> {
        val names: Map<KParameter, String> = buildMap {
            for (parameter in constructor.valueParameters) {
                providedNames.firstOrNull { parameter.name.couldBeInterpretedAs(it) }?.let { put(parameter, it) }
            }
        }
        val unknown = providedNames - names.values.toSet()
        val missing = constructor.valueParameters.filterNot { it in names || it.isOptional || it.isImplicitIn(factory) }
        return runCatching {
            require(unknown.isEmpty()) { "It has no parameter named like $unknown" }
            require(missing.isEmpty()) { "It needs ${missing.map { it.name }}, which are not provided" }
            val conversions = names.count { (parameter, name) -> parameter.needsConverting(parametersMap[name]) }
            Binding(constructor, names, arguments(constructor, names, factory), conversions)
        }
    }

    /**
     * The arguments of [constructor]: the parameters provided, by their [names], built or converted for the type of
     * their parameter, and the objects of the context for the parameters not provided and not optional.
     */
    private fun arguments(
        constructor: KFunction<*>,
        names: Map<KParameter, String>,
        factory: Factory,
    ): Map<KParameter, Any?> = constructor.valueParameters
        .filter { it in names || !it.isOptional }
        .associateWith { parameter ->
            val type = parameter.type.jvmErasure
            when (val name = names[parameter]) {
                null -> factory.singletonObjects[type.java]
                else -> {
                    val value = parametersMap[name]
                    when {
                        value is JVMConstructor -> value.buildOrFind(type.java, factory).getOrElse { problem ->
                            throw IllegalArgumentException("Could not build '${parameter.name}' from $value", problem)
                        }
                        value == null || type.isInstance(value) -> value
                        // Conversions may be registered for primitive types, or for their wrappers
                        else -> listOf(type.java, type.javaObjectType)
                            .firstNotNullOfOrNull { factory.convert(it, value).orElse(null) }
                            ?: throw IllegalArgumentException(
                                "Could not convert $value into a ${type.simpleName} for '${parameter.name}'",
                            )
                    }
                }
            }
        }

    private fun Collection<KFunction<*>>.description() = joinToString(prefix = "\n- ", separator = "\n- ") {
        it.valueParameters.namedParametersDescriptor()
    }

    private fun List<String>.allLowerCase() = map { it.lowercase() }

    private fun String?.couldBeInterpretedAs(name: String?): Boolean =
        equals(name, ignoreCase = true) || this?.splitToWords()?.allLowerCase() == name?.splitToWords()?.allLowerCase()

    private fun KParameter.isImplicitIn(factory: Factory): Boolean = type.jvmErasure.java in factory.singletonObjects

    private fun KParameter.needsConverting(value: Any?): Boolean =
        value != null && value !is JVMConstructor && !type.jvmErasure.isInstance(value)

    /** The elements with the lowest [count]: all of them, if they tie. */
    private fun <T> List<T>.fewest(count: (T) -> Int): List<T> {
        val lowest = minOfOrNull(count)
        return filter { count(it) == lowest }
    }

    private fun Collection<KParameter>.namedParametersDescriptor() = "$size-ary constructor: " +
        filter { it.name != null }.joinToString {
            "${it.name}:${it.type.jvmErasure.simpleName}${if (it.isOptional) "<optional>" else "" }"
        }

    /**
     * How [constructor] takes the parameters provided: each parameter in [names] receives the one with that name,
     * and the [arguments] are ready for the constructor, after converting [conversions] of the values provided.
     */
    private class Binding<T>(
        val constructor: KFunction<T>,
        val names: Map<KParameter, String>,
        val arguments: Map<KParameter, Any?>,
        val conversions: Int,
    ) {
        /** How many optional parameters take their default value. */
        val defaults: Int = constructor.valueParameters.count { it.isOptional && it !in names }

        /** Whether every name provided is the name of its parameter, with no replacement. */
        val exact: Boolean = names.all { (parameter, name) -> parameter.name == name }
    }

    private companion object {
        @JvmStatic
        private val logger = LoggerFactory.getLogger(NamedParametersConstructor::class.java)
    }
}
