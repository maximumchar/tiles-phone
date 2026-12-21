pluginManagement {
    repositories {
        google()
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

rootProject.name = "Tiles"

include(
    ":design",
    ":launcher",
    ":app"
    // Phase 3+ modules to add next:
    // ":ui-model", ":interpreter", ":recipes", ":bridge", ":a11y-engine", ":ime"
)
