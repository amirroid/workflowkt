import com.vanniktech.maven.publish.GradlePlugin
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.maven.publish)
    `kotlin-dsl`
    `java-gradle-plugin`
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions {
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    }
}

group = "ir.amirroid.workflowkt"
version = libs.versions.workflowkt.get()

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

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    configure(GradlePlugin(JavadocJar.Javadoc(), SourcesJar.Sources()))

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