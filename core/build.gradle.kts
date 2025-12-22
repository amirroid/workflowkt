plugins {
    alias(libs.plugins.kotlin.jvm)
    `maven-publish`
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = rootProject.group.toString()
            artifactId = "core"
            version = rootProject.version.toString()
        }
    }
}