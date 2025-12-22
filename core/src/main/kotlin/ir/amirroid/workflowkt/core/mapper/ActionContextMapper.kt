package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.ActionContext

interface ActionContextMapper<C : ActionContext> {
    val eventName: String
    fun map(values: Map<String, Any?>): C
}