package ir.amirroid.workflowkt.context

import ir.amirroid.workflowkt.models.Release
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User

data class ReleaseContext(
    val action: String,
    val release: Release,
    val sender: User,
    override val repository: Repository
) : ActionContext