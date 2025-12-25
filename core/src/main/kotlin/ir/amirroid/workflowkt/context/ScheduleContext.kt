package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Repository

data class ScheduleContext(
    override val repository: Repository,
    val schedule: String,
    val workflow: String
) : ActionContext