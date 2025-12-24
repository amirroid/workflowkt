package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.PullRequest
import ir.amirroid.workflowkt.models.Repository

data class PullRequestContext(
    override val repository: Repository,
    val pullRequest: PullRequest,
) : ActionContext