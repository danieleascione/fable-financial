plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
    application
}

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
}

application {
    mainClass = "io.golden.finance.MainKt"
}

dependencies {
    implementation(platform("io.ktor:ktor-bom:3.2.3"))
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-cio")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("io.ktor:ktor-server-status-pages")
    implementation("io.ktor:ktor-server-cors")
    implementation("org.slf4j:slf4j-simple:2.0.16")
}

testing {
    suites {
        // Unit and adapter tests: fast, isolated, drive the design (TDD).
        val test by getting(JvmTestSuite::class) {
            useJUnitJupiter("5.14.4")
            dependencies {
                implementation("org.assertj:assertj-core:3.27.3")
                implementation("io.ktor:ktor-server-test-host")
            }
        }

        // Acceptance tests: executable specifications in business language.
        // They reach the system only through DSL -> protocol driver (real HTTP),
        // never through domain classes.
        val acceptanceTest by registering(JvmTestSuite::class) {
            useJUnitJupiter("5.14.4")
            dependencies {
                implementation(project())
                implementation("org.assertj:assertj-core:3.27.3")
                implementation(platform("io.ktor:ktor-bom:3.2.3"))
                implementation("io.ktor:ktor-server-test-host")
                implementation("io.ktor:ktor-client-content-negotiation")
                implementation("io.ktor:ktor-serialization-kotlinx-json")
            }
            targets.all {
                testTask.configure {
                    shouldRunAfter(test)
                }
            }
        }
    }
}

tasks.named("check") {
    dependsOn(testing.suites.named("acceptanceTest"))
}
