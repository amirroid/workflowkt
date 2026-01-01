plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.jreleaser)
    `maven-publish`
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
version = rootProject.version

java {
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])

            artifactId = "workflowkt-core"

            pom {
                name.set("WorkflowKt")
                description.set("A Kotlin DSL for creating GitHub Actions workflows")
                url.set("https://github.com/amirroid/workflowkt")

                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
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
    }
}


jreleaser {
    project {
        name = "WorkflowKt"
        version = rootProject.version.toString()
        description = "A Kotlin DSL for creating GitHub Actions workflows"
        license = "MIT License"
        links.homepage = "https://github.com/amirroid/workflowkt"
        links.vcsBrowser = "https://github.com/amirroid/workflowkt"
    }

    signing {
        active.set(org.jreleaser.model.Active.ALWAYS)
    }

    deploy {
        maven {
            mavenCentral {
                active.set(org.jreleaser.model.Active.ALWAYS)
            }
        }
    }
}