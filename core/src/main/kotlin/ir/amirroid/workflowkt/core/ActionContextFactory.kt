package ir.amirroid.workflowkt.core

import ir.amirroid.workflowkt.context.ActionContext

internal interface ActionContextFactory {
    fun fromValues(eventName: String, events: String): ActionContext
}