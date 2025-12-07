enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven("https://en-mirror.ir")
        gradlePluginPortal()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://en-mirror.ir")
        google()
    }

    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}