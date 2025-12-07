package ir.amirroid.workflowkt.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

class WorkflowKtPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension = WorkflowKtExtension()

        target.extensions.add(EXTENSION_NAME, extension)
        target.tasks.register<WorkflowKtTask>(TASK_NAME).configure {
            this.actions.set(extension.actions)
        }
    }

    companion object {
        const val EXTENSION_NAME = "workflowkt"
        const val TASK_NAME = "runWorkflowKt"
    }
}