package ir.amirroid.workflowkt.core

import ir.amirroid.workflowkt.context.ActionContext
import ir.amirroid.workflowkt.core.mapper.ActionContextMapper
import ir.amirroid.workflowkt.core.mapper.DefaultActionContextMappers
import ir.amirroid.workflowkt.enviroment.WorkflowKtEnvironment
import kotlinx.serialization.json.JsonObject

class CompositeActionContextFactory(
    private val mappers: List<ActionContextMapper<*>> = DefaultActionContextMappers.all
) : ActionContextFactory {

    override fun fromValues(eventName: String, events: String): ActionContext {
        val values = WorkflowKtEnvironment.json.decodeFromString<JsonObject>(events)

        return mappers.first { it.eventName == eventName }.map(values = values)
    }
}