/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

import Libs.alchemist
import Libs.incarnation
import it.unibo.alchemist.build.devServer
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("kotlin-multiplatform-convention")
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    compilerOptions {
        // Each platform offers its discoverers in an actual object.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        devServer()
    }

    jvm {
        // The snapshot renderer, apart from the tests, so that changing them does not render the snapshots again.
        compilations.create("snapshots") {
            associateWith(this@jvm.compilations.getByName("main"))
            defaultSourceSet.dependencies {
                implementation(alchemist("kotlinscript"))
                implementation(alchemist("loading"))
                implementation(incarnation("protelis"))
            }
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                // The effects written by users implement types that use these.
                api(alchemist("immutable-model-view"))
                api(libs.bundles.compose)
                api(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.collections.immutable)
                implementation(libs.kotlinx.io.core)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.kotlin.coroutines.test)
            }
        }
        jvmMain {
            dependencies {
                implementation(alchemist("euclidean-geometry"))
                implementation(alchemist("implementationbase"))
                implementation(libs.kotlin.coroutines.swing)
                implementation(libs.kotlin.reflect)
                implementation(libs.resourceloader)
                implementation(libs.slf4j)
            }
        }
        jvmTest {
            dependencies {
                implementation(libs.compose.ui.test)
                implementation(alchemist("kotlinscript"))
                implementation(alchemist("loading"))
                implementation(alchemist("test"))
                implementation(incarnation("protelis"))
                implementation(incarnation("sapere"))
            }
        }
    }
}

composeCompiler {
    /*
     * When a composable's parameters haven't changed, Compose can skip redrawing it,
     * but only if it knows the parameter types are "stable" (immutable).
     * The snapshots never change, but their module has no Compose compiler to tell.
     * The stability file tells the Compose compiler to treat every class in
     * the packages listed there (the alchemist immutable views over the model) are stable.
     */
    stabilityConfigurationFiles.add(layout.projectDirectory.file("compose-stability.conf"))
}

compose.resources {
    packageOfResClass = "it.unibo.alchemist.boundary.composeui.resources"
}

val renderSnapshots = tasks.register<JavaExec>("renderSnapshots") {
    group = "verification"
    description = "Renders the UI offscreen on the scenarios in src/jvmSnapshots/scenarios"
    val renderer = kotlin.jvm().compilations.getByName("snapshots")
    val scenarios = layout.projectDirectory.dir("src/jvmSnapshots/scenarios")
    val snapshots = layout.buildDirectory.dir("ui-snapshots")
    classpath(listOfNotNull(renderer.output.allOutputs, renderer.runtimeDependencyFiles))
    mainClass = "it.unibo.alchemist.boundary.composeui.snapshots.SnapshotRendererKt"
    systemProperty("java.awt.headless", "true")
    inputs.dir(scenarios)
    outputs.dir(snapshots)
    argumentProviders += CommandLineArgumentProvider {
        listOf(scenarios.asFile.absolutePath, snapshots.get().asFile.absolutePath)
    }
}

val runScenario = tasks.register<JavaExec>("runScenario") {
    group = "application"
    description = "Opens the desktop UI on -Pscenario=<file>, relative to the repository root; " +
        "without it, on the gradient scenario of the tests"
    val testCompilation = kotlin.jvm().compilations.getByName("test")
    val repository = rootProject.layout.projectDirectory
    val scenario = providers.gradleProperty("scenario")
        .map { repository.file(it).asFile }
        .orElse(layout.projectDirectory.file("src/jvmTest/resources/composeui-gradient.alchemist.kts").asFile)
    classpath(listOfNotNull(testCompilation.output.allOutputs, testCompilation.runtimeDependencyFiles))
    mainClass = "it.unibo.alchemist.boundary.composeui.live.LiveRunKt"
    argumentProviders += CommandLineArgumentProvider { listOf(scenario.get().absolutePath) }
}

publishing.publications.withType<MavenPublication>().configureEach {
    pom {
        developers {
            developer {
                name.set("Tommaso Bailetti")
                email.set("tommaso.bailetti@studio.unibo.it")
            }
        }
    }
}
