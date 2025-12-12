package ir.amirroid.workflowkt.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register

class WorkflowKtPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension = target.extensions.create(
            EXTENSION_NAME,
            WorkflowKtExtension::class.java
        )

        target.afterEvaluate {
            tasks.register<WorkflowKtRunTask>(TASK_NAME) {
                dependsOn("classes")

                actions.set(extension.getRegisteredActions())

                val sourceSets = project.extensions.getByType<SourceSetContainer>()
                val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).get()

                runtimeClasspath.from(
                    mainSourceSet.output,  // Includes both classes and resources
                    mainSourceSet.runtimeClasspath
                )

                group = "WorkflowKt"
                description = "Runs a GithubAction by key"
            }
        }
    }

    companion object {
        const val EXTENSION_NAME = "workflowkt"
        const val TASK_NAME = "runWorkflowKt"
        const val GITHUB_ACTION_CLASS = "ir.amirroid.workflowkt.GithubAction"
    }
}