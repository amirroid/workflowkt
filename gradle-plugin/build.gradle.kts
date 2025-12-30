plugins {
    alias(libs.plugins.kotlin.jvm)
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
    signing
    alias(libs.plugins.nexus.publishing)
}

version = rootProject.version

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

java {
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        withType<MavenPublication> {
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

    sign(publishing.publications)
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