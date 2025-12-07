package ir.amirroid.workflowkt.plugin

import org.gradle.api.DefaultTask
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import javax.inject.Inject


open class WorkflowKtTask @Inject constructor(objects: ObjectFactory) : DefaultTask() {

    @get:Input
    val actions: MapProperty<String, String> =
        objects.mapProperty(String::class.java, String::class.java)

    @TaskAction
    fun run() {
        actions.get().forEach { (key, implClass) ->
        }
    }
}