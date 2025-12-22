plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.workflowkt)
    application
}

dependencies {
    implementation(libs.workflowkt.core)
}

workflowkt {
    registerAction(
        "print_helloworld",
        "ir.amirroid.workflowkt.samples.PrintHelloWorldGithubAction"
    )
}

application {
    mainClass = "ir.amirroid.workflowkt.sample.AppKt"
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}