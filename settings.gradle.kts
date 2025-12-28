enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven("https://en-mirror.ir")
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://en-mirror.ir")
        mavenLocal()
        mavenCentral()
        google()
    }
}

rootProject.name = "workflowkt"

include("core")
include("sample")
includeBuild("gradle-plugin")