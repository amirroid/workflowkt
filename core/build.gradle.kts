plugins {
    alias(libs.plugins.kotlin.jvm)
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}
