plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "mangkal-lima"

include(":api")
project(":api").projectDir = file("apps/api")
