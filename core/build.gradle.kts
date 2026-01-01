import com.vanniktech.maven.publish.KotlinJvm

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.maven.publish)
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(kotlin("test"))
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

group = rootProject.group
version = libs.versions.workflowkt.get()


mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(
        groupId = group.toString(),
        artifactId = "workflowkt-core",
        version = version.toString()
    )

    configure(KotlinJvm())

    pom {
        name.set("WorkflowKt")
        description.set("A Kotlin DSL for creating GitHub Actions workflows")
        url.set("https://github.com/amirroid/workflowkt")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("https://opensource.org/licenses/MIT")
            }
        }

        developers {
            developer {
                id.set("amirroid")
                name.set("Amirreza Gholami")
                email.set("amirrezagholamiir@gmail.com")
            }
        }

        scm {
            connection.set("scm:git:git://github.com/amirroid/workflowkt.git")
            developerConnection.set("scm:git:ssh://github.com:amirroid/workflowkt.git")
            url.set("https://github.com/amirroid/workflowkt")
        }
    }
}