package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Changes
import ir.amirroid.workflowkt.models.Issue
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User

data class IssueContext(
    override val repository: Repository,
    val issue: Issue,
    val action: String,
    val sender: User,
    val changes: Changes = emptyMap()
) : ActionContext