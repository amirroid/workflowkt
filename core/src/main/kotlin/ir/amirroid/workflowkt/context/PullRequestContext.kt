package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.PullRequest
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User

data class PullRequestContext(
    override val repository: Repository,
    val pullRequest: PullRequest,
    val sender: User,
    val action: String,
    val after: String?,
    val before: String?,
    val number: Int
) : ActionContext