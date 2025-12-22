package ir.amirroid.workflowkt

sealed interface ActionResult {
    data object Success : ActionResult
    data class Failure(val reason: String? = null) : ActionResult
}
