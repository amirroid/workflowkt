package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.ActionContext
import kotlinx.serialization.json.JsonObject

interface ActionContextMapper<C : ActionContext> {
    val eventName: String
    fun map(values: JsonObject): C
}