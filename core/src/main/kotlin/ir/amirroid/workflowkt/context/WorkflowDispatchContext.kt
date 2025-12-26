package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User

data class WorkflowDispatchContext(
    val inputs: WorkflowDispatchInputs?,
    val ref: String,
    val sender: User,
    val workflow: String,
    override val repository: Repository
) : ActionContext

typealias WorkflowDispatchInputs = Map<String, String>