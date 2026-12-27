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
import com.github.spotbugs.snom.SpotBugsTask
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import de.aaschmid.gradle.plugins.cpd.Cpd
import dev.detekt.gradle.Detekt
import io.ktor.util.reflect.typeInfo
import it.unibo.alchemist.build.id
import it.unibo.alchemist.build.isInCI
import it.unibo.alchemist.build.isMac
import it.unibo.alchemist.build.isWindows
import java.net.InetSocketAddress
import kotlinx.coroutines.runBlocking
import org.danilopianini.centralpublisher.impl.models.DeploymentResponseFiles
import org.danilopianini.gradle.mavencentral.portal.PublishPortalDeployment
import org.gradle.api.internal.ConventionTask
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.dokka.gradle.tasks.DokkaBaseTask

plugins {
    id("kotlin-jvm-convention")
    alias(libs.plugins.gitSemVer)
    alias(libs.plugins.multiJvmTesting)
    alias(libs.plugins.taskTree)
    alias(libs.plugins.hugo)
}

val minJavaVersion = property("minJavaVersion").toString()

tasks.withType<UpdateDaemonJvm>().configureEach {
    languageVersion = JavaLanguageVersion.of(minJavaVersion)
}

allprojects {

    with(rootProject.libs.plugins) {
        apply(plugin = gitSemVer.id)
        apply(plugin = multiJvmTesting.id)
        apply(plugin = taskTree.id)
    }

    multiJvm {
        jvmVersionForCompilation.set(minJavaVersion.toInt())
        maximumSupportedJvmVersion.set(latestJava)
        if (isInCI && (isWindows || isMac)) {
            /*
             * Reduce time in CI by running on fewer JVMs on slower or more limited instances.
             */
            testByDefaultWith(latestJava)
        }
    }

    repositories {
        google()
        mavenCentral()
    }

    // TEST AND COVERAGE

    tasks.withType<Test>().configureEach {
        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = TestExceptionFormat.FULL
        }
        useJUnitPlatform()
        maxHeapSize = "1g"
        "alchemist.engine".let { property ->
            System.getProperty(property)?.let { systemProperty(property, it) }
        }
    }

    tasks.withType<SpotBugsTask>().configureEach {
        reports {
            create("html") { enabled = true }
        }
    }

    // STATIC ANALYSIS

    tasks.withType<Detekt>().configureEach {
        exclude { fileTree ->
            val absolutePath = fileTree.file.absolutePath
            listOf("build", "generated")
                .map { "${File.separator}$it${File.separator}" }
                .any { it in absolutePath }
        }
    }

    // QUICK CHECK

    tasks.register("quickCheck") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Runs the static analysis, and the JVM tests on a single JVM, skipping JS tests and packaging."
        dependsOn(tasks.withType<Checkstyle>())
        dependsOn(tasks.withType<Cpd>())
        dependsOn(tasks.withType<Detekt>())
        dependsOn(tasks.withType<SpotBugsTask>())
        /*
         * These tasks are selected by name, as their types do not fit:
         * - ktlintCheck: KtLintCheckTask only collects the style violations, without failing.
         *   The build is failed by GenerateReportsTask, but its instances include those that also format the code;
         * - spotlessCheck: Spotless is applied in a single module, its types are not visible from this script;
         * - test and jvmTest: selecting by type would also include the tests on the other JVMs.
         */
        dependsOn(tasks.named { it in setOf("jvmTest", "ktlintCheck", "spotlessCheck", "test") })
    }

    // PUBLISHING

    tasks.withType<Javadoc>().configureEach {
        // Disable Javadoc, use Dokka.
        enabled = false
    }

    group = "it.unibo.alchemist"
}

/*
 * Root project additional configuration
 */
evaluationDependsOnChildren()

val dokkaGlobalClasspath = configurations.create("dokkaGlobalClasspath") {
    // Dokka's bundled compiler cannot read the metadata of standard libraries newer than the Kotlin version in use
    resolutionStrategy.force(libs.kotlin.stdlib)
}
dependencies {
    // Depend on subprojects whose presence is necessary to run
    listOf("api", "engine", "loading").forEach { api(alchemist(it)) } // Execution requirements
    with(libs.apache.commons) {
        implementation(io)
        implementation(lang3)
    }
    implementation(libs.kotlin.cli)
    implementation(libs.guava)
    implementation(libs.logback)
    testRuntimeOnly(incarnation("protelis"))
    testRuntimeOnly(incarnation("sapere"))
    testRuntimeOnly(incarnation("biochemistry"))
    testRuntimeOnly(alchemist("cognitive-agents"))
    testRuntimeOnly(alchemist("physics"))
    dokkaGlobalClasspath(alchemist("full"))
}

val checkMavenCentralPortalPluginClasspath = tasks.register("checkMavenCentralPortalPluginClasspath") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Checks that the Maven Central Portal publishing plugin can upload to a local fake endpoint " +
        "and decode the deployment status it returns."
    val outputFile = layout.buildDirectory.file("reports/checkMavenCentralPortalPluginClasspath/result.txt")
    inputs.property("publishOnCentralPluginVersion", libs.versions.publish.on.central)
    outputs.file(outputFile)
    doLast {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/v1/publisher/upload") { exchange ->
            exchange.use {
                check(exchange.requestMethod == "POST") {
                    "Expected POST to ${exchange.requestURI}, received ${exchange.requestMethod}"
                }
                exchange.requestBody.use { it.readBytes() }
                exchange.respond(201, "local-deployment-id")
            }
        }
        /*
         * Decoding the status response exercises kotlinx-serialization, whose version on the build classpath
         * must be at least the one the plugin was compiled against, or releasing fails after uploading.
         */
        server.createContext("/api/v1/publisher/status") { exchange ->
            exchange.use {
                exchange.respond(
                    200,
                    """
                    {
                        "deploymentId": "local-deployment-id",
                        "deploymentName": "local",
                        "deploymentState": "VALIDATED",
                        "deploymentType": "BUNDLE",
                        "createTimestamp": 1.0,
                        "purls": ["pkg:maven/local/local@1"],
                        "errors": {"common": []},
                        "deployedComponentVersions": [{"name": "local", "path": "local/local/1", "errors": []}]
                    }
                    """.trimIndent(),
                    contentType = "application/json",
                )
            }
        }
        server.start()
        try {
            val localPortal = "http://127.0.0.1:${server.address.port}/"
            val bundle = temporaryDir.resolve("maven-central-portal-bundle.zip").apply {
                parentFile.mkdirs()
                writeBytes(byteArrayOf(0x50, 0x4b, 0x05, 0x06, 0, 0, 0, 0))
            }
            val deployment = PublishPortalDeployment(
                project = project,
                baseUrl = localPortal,
                user = providers.provider { "local-user" },
                password = providers.provider { "local-password" },
                zipTask = tasks.named<ConventionTask>("zipMavenCentralPortalPublication"),
            )
            val deploymentId = runBlocking {
                deployment.upload(bundle, releaseAfterUpload = false)
            }
            check(deploymentId == "local-deployment-id") {
                "Unexpected local Maven Central Portal deployment id: $deploymentId"
            }
            val status = runBlocking {
                deployment.client.apiV1PublisherStatusPost(deploymentId)
                    .typedBody<DeploymentResponseFiles>(typeInfo<DeploymentResponseFiles>())
            }
            check(status.deploymentState == DeploymentResponseFiles.DeploymentState.VALIDATED) {
                "Unexpected local Maven Central Portal deployment status: $status"
            }
            outputFile.get().asFile.apply {
                parentFile.mkdirs()
                writeText(deploymentId)
            }
        } finally {
            server.stop(0)
        }
    }
}

tasks.check {
    dependsOn(checkMavenCentralPortalPluginClasspath)
}

tasks.matching { it.name == "kotlinStoreYarnLock" }.configureEach {
    dependsOn(rootProject.tasks.named("kotlinUpgradeYarnLock"))
}

tasks.matching { it.name == "kotlinWasmStoreYarnLock" }.configureEach {
    dependsOn(rootProject.tasks.named("kotlinWasmUpgradeYarnLock"))
}

dokka {
    dokkaSourceSets.register("alldocs") {
        val submodules = checkNotNull(project.rootDir.listFiles { it.name.startsWith("alchemist-") })
        val allSourceDirs = submodules.asSequence()
            .map { it.resolve("src") }
            .onEach { check(it.isDirectory) { "Expected a directory, found a file: ${it.absolutePath}" } }
            .flatMap { sourceFolder ->
                sourceFolder.listFiles { it.name.contains("main", ignoreCase = true) }.orEmpty().asSequence()
            }.onEach { check(it.isDirectory) }
            .flatMap { sourceSetFolder ->
                sourceSetFolder.listFiles { it.name in listOf("java", "kotlin") }.orEmpty().asSequence()
            }.toList()
        sourceRoots.setFrom(allSourceDirs)
        classpath.from(dokkaGlobalClasspath)
    }
}

// WEBSITE

val websiteDir = rootProject.layout.buildDirectory.map { it.dir("website").asFile }.get()

hugo {
    version = Regex("gohugoio/hugo@v([\\.\\-\\+\\w]+)").find(file("deps-utils/action.yml").readText())!!
        .groups[1]!!
        .value
}

fun Project.dokkaCopyTask(destination: String): Copy.() -> Unit = {
    group = JavaBasePlugin.DOCUMENTATION_GROUP
    description =
        "Copies the Dokka HTML documentation of the ${this@dokkaCopyTask.displayName} into the website under " +
        "reference/$destination."
    dependsOn(tasks.withType<DokkaBaseTask>())
    dependsOn(rootProject.tasks.hugoBuild)
    from(dokka.dokkaPublications.html.get().outputDirectory)
    into(File(websiteDir, "reference/$destination"))
}

val copyGlobalDokkaInTheWebsite = tasks.register<Copy>("copyGlobalDokkaInTheWebsite", dokkaCopyTask("kdoc"))
val copyModuleDokkaInTheWebsite =
    tasks.register<Copy>("copyModuleDokkaInTheWebsite", alchemist("full").dokkaCopyTask("kdoc-modules"))

tasks.hugoBuild.configure {
    outputDirectory = websiteDir
    finalizedBy(copyGlobalDokkaInTheWebsite, copyModuleDokkaInTheWebsite)
}

val performWebsiteStringReplacements = tasks.register("performWebsiteStringReplacements") {
    group = JavaBasePlugin.DOCUMENTATION_GROUP
    description = "Replaces the placeholders in the HTML pages of the generated website."
    dependsOn(copyGlobalDokkaInTheWebsite, copyModuleDokkaInTheWebsite)
    doLast {
        val index = File(websiteDir, "index.html")
        require(index.exists()) {
            "file ${index.absolutePath} has been deleted."
        }
        val websiteReplacements = file("site/replacements").readLines().map { it.split("->") }.map { it[0] to it[1] }
        val replacements: List<Pair<String, String>> =
            websiteReplacements + ("!development preview!" to project.version.toString())
        index.parentFile.walkTopDown()
            .filter { it.isFile && it.extension.matches(Regex("html?", RegexOption.IGNORE_CASE)) }
            .forEach { page ->
                val initialContents = page.readText()
                var text = initialContents
                for ((toreplace, replacement) in replacements) {
                    text = text.replace(toreplace, replacement)
                }
                if (initialContents != text) {
                    page.writeText(text)
                }
            }
    }
}

tasks.hugoBuild.configure {
    finalizedBy(performWebsiteStringReplacements)
}

private fun HttpExchange.respond(statusCode: Int, body: String, contentType: String = "text/plain") {
    val response = body.toByteArray()
    responseHeaders.add("Content-Type", "$contentType; charset=utf-8")
    sendResponseHeaders(statusCode, response.size.toLong())
    responseBody.use { it.write(response) }
}
