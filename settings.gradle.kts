enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven("https://en-mirror.ir")
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://en-mirror.ir")
        mavenCentral()
        google()
    }
}

rootProject.name = "workflowkt"

include("sample")
include("core")
includeBuild("gradle-plugin")