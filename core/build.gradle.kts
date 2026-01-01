import org.jreleaser.model.Active
import org.jreleaser.model.Signing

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
        author("amirroid")
        name = "WorkflowKt"
        version = rootProject.version.toString()
        description = "A Kotlin DSL for creating GitHub Actions workflows"
        license = "MIT License"
        links.homepage = "https://github.com/amirroid/workflowkt"
        links.vcsBrowser = "https://github.com/amirroid/workflowkt"
    }

    release {
        github {
            skipTag = true
            sign = true
            branch = "main"
            branchPush = "main"
            overwrite = true
        }
    }

    signing {
        active = Active.ALWAYS
        pgp {
            armored = true
            verify = true
            mode = Signing.Mode.MEMORY

            passphrase = System.getenv("JRELEASER_GPG_PASSPHRASE")
            publicKey = System.getenv("JRELEASER_GPG_PUBLIC_KEY")
            secretKey = System.getenv("JRELEASER_GPG_SECRET_KEY")
        }
    }

    deploy {
        maven {
            mavenCentral.create("sonatype") {
                active = Active.ALWAYS
                url = "https://central.sonatype.com/api/v1/publisher"
                stagingRepository(layout.buildDirectory.dir("staging-deploy").get().toString())
                setAuthorization("Basic")
                applyMavenCentralRules = false
                sign = true
                checksums = true
                sourceJar = true
                javadocJar = true
                retryDelay = 60
            }
        }
    }
}