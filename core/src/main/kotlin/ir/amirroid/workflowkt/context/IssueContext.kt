package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Issue
import ir.amirroid.workflowkt.models.Repository

data class IssueContext(
    override val repository: Repository,
    val issue: Issue
) : ActionContext