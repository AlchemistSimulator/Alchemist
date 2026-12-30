/*
 * Copyright (C) 2010-2026, Danilo Pianini and contributors
 * listed, for each module, in the respective subproject's build.gradle.kts file.
 *
 * This file is part of Alchemist, and is distributed under the terms of the
 * GNU General Public License, with a linking exception,
 * as described in the file LICENSE in the Alchemist distribution's top directory.
 */

plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    implementation(libs.dokka.gradle.plugin)
    implementation(libs.gson)
    implementation(libs.java.quality.assurance.plugin)
    implementation(libs.jgit)
    implementation(libs.kotest.plugin)
    implementation(libs.kotlin.jvm.plugin)
    implementation(libs.kotlin.multiplatform.plugin)
    implementation(libs.kotlin.power.assert.plugin)
    implementation(libs.kotlin.quality.assurance.plugin)
    implementation(libs.ksp.plugin)
    implementation(libs.publish.on.central.plugin)
}
