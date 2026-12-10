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
        providers.gradleProperty("purehubAndroidxNativeRepo").orNull?.let { nativeRepo ->
            exclusiveContent {
                forRepository { maven(url = uri(nativeRepo)) }
                filter {
                    includeVersion("androidx.camera", "camera-core", "1.5.0")
                    includeVersion("androidx.graphics", "graphics-path", "1.0.1")
                    includeVersion("androidx.datastore", "datastore-core-android", "1.1.7")
                }
            }
        }
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "PureHub"
include(":app")
