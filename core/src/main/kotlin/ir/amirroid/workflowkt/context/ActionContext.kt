package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Repository

sealed interface ActionContext {
    val repository: Repository
}
