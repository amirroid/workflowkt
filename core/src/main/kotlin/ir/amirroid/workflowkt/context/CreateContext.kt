package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.PusherType
import ir.amirroid.workflowkt.models.RefType
import ir.amirroid.workflowkt.models.Repository

data class CreateContext(
    val description: String?,
    val masterBranch: String,
    val pusherType: PusherType,
    val ref: String,
    val refType: RefType,
    override val repository: Repository
) : ActionContext
