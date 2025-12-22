plugins {
    alias(libs.plugins.kotlin.jvm)
    `kotlin-dsl`
    `java-gradle-plugin`
}

dependencies {
    implementation(libs.workflowkt.core)
}

gradlePlugin {
    plugins {
        create("workflowkt") {
            id = "ir.amirroid.workflowkt"
            implementationClass = "ir.amirroid.workflowkt.plugin.WorkflowKtPlugin"
            displayName = "WorkflowKt"
            tags = listOf("kotlin", "github", "workflow")
        }
    }
}