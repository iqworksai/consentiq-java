import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar

plugins {
    `java-library`
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.spotless)
}

val sdkVersion = property("VERSION_NAME") as String

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.jackson.databind)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes(
            "Automatic-Module-Name" to "ai.iqworks.consentiq",
            "Implementation-Title" to "consentiq-java",
            "Implementation-Version" to sdkVersion,
        )
    }
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addBooleanOption("Xdoclint:all,-missing", true)
    }
}

tasks.test {
    useJUnitPlatform()
    val vectors = providers.environmentVariable("CONSENTIQ_SDK_VECTORS")
        .orElse(layout.projectDirectory.file("consentiq-sdk-tests/vectors/vectors.json").asFile.absolutePath)
    systemProperty("consentiq.vectors", vectors.get())
    systemProperty("consentiq.version", sdkVersion)
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    addTestListener(
        object : TestListener {
            override fun beforeSuite(suite: TestDescriptor) {}

            override fun beforeTest(testDescriptor: TestDescriptor) {}

            override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {}

            override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                val label = when {
                    suite.parent == null -> "All tests"
                    suite.name.endsWith("ConformanceTest") -> "Conformance vectors"
                    else -> return
                }
                println(
                    "$label: ${result.testCount} run, ${result.successfulTestCount} passed, " +
                        "${result.failedTestCount} failed, ${result.skippedTestCount} skipped",
                )
            }
        },
    )
}

spotless {
    isEnforceCheck = false
    java {
        target("src/**/*.java")
        targetExclude("src/main/java/ai/iqworks/consentiq/generated/**")
        palantirJavaFormat(libs.versions.palantirJavaFormat.get())
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = true))
    pom {
        name.set("ConsentIQ Java SDK")
        description.set(
            "Server-side Java SDK for ConsentIQ consent management (DPDP, GDPR, PDPL): record and check consent, " +
                "send inbound events and verify webhooks.",
        )
        url.set("https://github.com/iqworksai/consentiq-java")
        inceptionYear.set("2026")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("iqworks")
                name.set("IQWorks")
                email.set("engineering@iqworks.ai")
            }
        }
        scm {
            url.set("https://github.com/iqworksai/consentiq-java")
            connection.set("scm:git:git://github.com/iqworksai/consentiq-java.git")
            developerConnection.set("scm:git:ssh://git@github.com/iqworksai/consentiq-java.git")
        }
    }
}
