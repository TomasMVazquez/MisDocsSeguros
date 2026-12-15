pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Downloads JDK 21 (toolchain) from foojay when the machine/CI lacks it (HU-3).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "MisDocsSeguros"

include(":core:domain")
include(":core:data")
include(":core:ui")
include(":core:security")
include(":feature:library:domain")
include(":feature:library:data")
include(":feature:library:presentation")
include(":app")
