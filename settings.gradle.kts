pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Café POS"
include(":app")

include(":core:model")
include(":core:database")
include(":core:network")
include(":core:common")

include(":domain:validation")
include(":domain:pricing")
include(":domain:payment")
include(":domain:orders")
include(":domain:sales")

include(":data:repository")
include(":data:sync")

include(":feature:catalog")
include(":feature:order")
include(":feature:payment")
include(":feature:sales")
