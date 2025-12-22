package ir.amirroid.workflowkt.core

import ir.amirroid.workflowkt.context.ActionContext
import ir.amirroid.workflowkt.core.mapper.ActionContextMapper
import ir.amirroid.workflowkt.core.mapper.DefaultActionContextMappers

class CompositeActionContextFactory(
    private val mappers: List<ActionContextMapper<*>> = DefaultActionContextMappers.all
) : ActionContextFactory {

    override fun fromValues(values: Map<String, Any?>): ActionContext {
        val eventName = values["event_name"] as String
        return mappers.first { it.eventName == eventName }.map(values)
    }
}