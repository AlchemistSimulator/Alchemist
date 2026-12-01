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

plugins {
    id("kotlin-multiplatform-convention")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(libs.kotlinx.serialization.json)
                api(libs.kotlinx.serialization.protobuf)
            }
        }
        jvmMain {
            dependencies {
                api(libs.kotlin.coroutines.core)
                implementation(libs.noncrypto.hash)
            }
        }
        jvmTest {
            dependencies {
                implementation(alchemist("euclidean-geometry"))
                implementation(alchemist("loading"))
                implementation(alchemist("test"))
                implementation(incarnation("protelis"))
            }
        }
    }
}
