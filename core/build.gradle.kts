plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinx.serialization)
    `maven-publish`
    signing
    alias(libs.plugins.nexus.publishing)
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
                url.set("https://github.com/amirroid/WorkflowKt")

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
                    connection.set("scm:git:git://github.com/amirroid/WorkflowKt.git")
                    developerConnection.set("scm:git:ssh://github.com:amirroid/WorkflowKt.git")
                    url.set("https://github.com/amirroid/WorkflowKt")
                }
            }
        }
    }
}

signing {
    val signingKey = System.getenv("GPG_SIGNING_KEY")
    val signingPassword = System.getenv("GPG_SIGNING_PASSWORD")

    if (signingKey != null && signingPassword != null) {
        useInMemoryPgpKeys(signingKey, signingPassword)
    }

    sign(publishing.publications["maven"])
}



nexusPublishing {
    repositories {
        sonatype {
            nexusUrl.set(uri("https://s01.oss.sonatype.org/service/local/"))
            snapshotRepositoryUrl.set(uri("https://s01.oss.sonatype.org/content/repositories/snapshots/"))

            username.set(System.getenv("OSSRH_USERNAME"))
            password.set(System.getenv("OSSRH_PASSWORD"))
        }
    }
}