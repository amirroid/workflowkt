plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.workflowkt)
    application
}

dependencies {
    implementation(project(":core"))


    implementation(libs.okhttp)
}

workflowkt {
    registerAction(
        "print_helloworld",
        "ir.amirroid.workflowkt.samples.PrintHelloWorldGithubAction"
    )
    registerAction(
        "auto_label",
        "ir.amirroid.workflowkt.samples.AutoLabelIssueAction"
    )
    registerAction(
        "code_quality",
        "ir.amirroid.workflowkt.samples.CodeQualityCheckAction"
    )
    registerAction(
        "validate_commits",
        "ir.amirroid.workflowkt.samples.ValidateCommitsAction"
    )
    registerAction(
        "notify_create",
        "ir.amirroid.workflowkt.samples.NotifyOnCreateAction"
    )
    registerAction(
        "run_tests",
        "ir.amirroid.workflowkt.samples.RunTestsAndNotifyWithEmail"
    )
}

application {
    mainClass = "ir.amirroid.workflowkt.sample.AppKt"
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}