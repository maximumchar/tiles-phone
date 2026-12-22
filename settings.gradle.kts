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
        maven("https://api.xposed.info/")
    }
}

rootProject.name = "Tiles"

include(
    ":design",
    ":launcher",
    ":app",
    ":overlay-framework",
    ":overlay-systemui",
    ":system-hooks"
    // Phase 3+ modules to add next:
    // ":ui-model", ":interpreter", ":recipes", ":bridge", ":a11y-engine", ":ime"
)
