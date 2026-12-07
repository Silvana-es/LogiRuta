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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LogiRuta"

// Estructura del repositorio descrita en el reporte (seccion 7):
// apps/cliente y apps/conductor, mas un modulo comun (core).
include(":core")
include(":apps:cliente")
include(":apps:conductor")
