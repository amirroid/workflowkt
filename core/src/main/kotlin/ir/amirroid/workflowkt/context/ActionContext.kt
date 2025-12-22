package ir.amirroid.workflowkt.context

sealed interface ActionContext {
    val repository: String
    val actor: String
    val eventName: String
}
