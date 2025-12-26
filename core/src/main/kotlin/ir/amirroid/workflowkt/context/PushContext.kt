package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Commit
import ir.amirroid.workflowkt.models.HeadCommit
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.Actor
import ir.amirroid.workflowkt.models.common.User

data class PushContext(
    val ref: String,
    val baseRef: String?,
    val before: String,
    val after: String,
    val compare: String,
    val created: Boolean,
    val deleted: Boolean,
    val forced: Boolean,
    val headCommit: HeadCommit?,
    val commits: List<Commit>,
    val pusher: Actor,
    val sender: User,
    override val repository: Repository
) : ActionContext