package ir.amirroid.workflowkt.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register

internal class WorkflowKtPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension = target.extensions.create(
            EXTENSION_NAME,
            WorkflowKtExtension::class.java
        )

        target.afterEvaluate {
            tasks.register<WorkflowKtRunTask>(TASK_NAME) {
                configureTask(project = this@afterEvaluate, extension = extension, testMode = false)
            }
            tasks.register<WorkflowKtRunTask>(TEST_TASK_NAME) {
                configureTask(project = this@afterEvaluate, extension = extension, testMode = true)
            }
        }
    }

    private fun WorkflowKtRunTask.configureTask(
        project: Project,
        extension: WorkflowKtExtension,
        testMode: Boolean
    ) {
        // First step: compile classes
        dependsOn("classes")

        actions.set(extension.getRegisteredActions())

        val testEnvironmentPath = extension.testEnvironmentFile ?: runCatching {
            project.rootProject.file(DEFAULT_TEST_PROPERTIES).takeIf { it.exists() }
        }.getOrNull()
        testWorkflowProperties.set(testEnvironmentPath)

        testModeProperty.set(testMode)

        val sourceSets = project.extensions.getByType<SourceSetContainer>()
        val mainSourceSet = sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).get()

        runtimeClasspath.from(
            mainSourceSet.output,  // Includes both classes and resources
            mainSourceSet.runtimeClasspath
        )

        group = "WorkflowKt"
        description = if (testMode) {
            "Tests a GithubAction by key"
        } else {
            "Runs a GithubAction by key"
        }
    }

    companion object {
        const val EXTENSION_NAME = "workflowkt"
        const val TASK_NAME = "runWorkflowKt"
        const val TEST_TASK_NAME = "testWorkflowKt"
        const val DEFAULT_TEST_PROPERTIES = "workflowkt.properties"
    }
}