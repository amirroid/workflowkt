enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven("https://en-mirror.ir")
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://en-mirror.ir")
    }
}

rootProject.name = "workflowkt"
include("app")