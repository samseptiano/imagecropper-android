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

rootProject.name = "ImageCropper"
val jitpackEnv: String? = System.getenv("JITPACK")
if (jitpackEnv.isNullOrEmpty() || !jitpackEnv.toBoolean()) {
    include(":app")
}
include(":imagecropper")
