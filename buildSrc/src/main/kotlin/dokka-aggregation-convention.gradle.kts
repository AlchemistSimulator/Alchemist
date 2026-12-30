/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

import Libs.alchemist
import it.unibo.alchemist.build.catalog
import org.jetbrains.dokka.gradle.engine.parameters.KotlinPlatform
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/*
 * Documents the sources of all the subprojects in a single publication, with a source set for each platform,
 * as Dokka can resolve the sources of a platform only with the libraries of that platform.
 */
plugins {
    id("dokka-convention")
}

val `kotlin-stdlib` by catalog
val `spotbugs-annotations` by catalog

val dokkaGlobalClasspath = configurations.create("dokkaGlobalClasspath") {
    // Dokka's bundled compiler cannot read the metadata of standard libraries newer than the Kotlin version in use
    resolutionStrategy.force(`kotlin-stdlib`)
}

dependencies {
    dokkaGlobalClasspath(alchemist("full"))
    dokkaGlobalClasspath(`spotbugs-annotations`)
}

fun Project.sourceDirectories(vararg sourceSets: String): List<File> = sourceSets
    .flatMap { listOf("src/$it/java", "src/$it/kotlin") }
    .map(::file)
    .filter(File::isDirectory)

fun Project.compilationClasspath(target: String): FileCollection =
    extensions.getByType<KotlinMultiplatformExtension>().targets.getByName(target).compilations.getByName("main").let {
        // The output of the module itself provides the declarations of its common sources
        it.compileDependencyFiles + it.output.allOutputs
    }

dokka {
    dokkaSourceSets.register("jvm") {
        sourceRoots.from(subprojects.map { it.sourceDirectories("main", "commonMain", "jvmMain") })
        classpath.from(dokkaGlobalClasspath)
    }
    mapOf("js" to KotlinPlatform.JS, "wasmJs" to KotlinPlatform.WasmJs).forEach { (target, platform) ->
        dokkaSourceSets.register(target) {
            analysisPlatform = platform
            subprojects.forEach { module ->
                val sources = module.sourceDirectories("${target}Main")
                if (sources.isNotEmpty()) {
                    sourceRoots.from(sources)
                    // Lazy, as this convention is applied before the subprojects are configured
                    classpath.from({ module.compilationClasspath(target) })
                }
            }
        }
    }
}
