plugins {
    alias(libs.plugins.kotlin.jvm)
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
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