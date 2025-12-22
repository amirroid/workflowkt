package ir.amirroid.workflowkt.core

import ir.amirroid.workflowkt.context.ActionContext

interface ActionContextFactory {
    fun fromValues(values: Map<String, Any?>): ActionContext
}
