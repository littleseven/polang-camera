pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PolangCamera"
include(":core")
include(":androidApp")
include(":engines:beauty-api")
include(":engines:beauty-engine")
include(":engines:mnn-core")
