package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.context.ActionContext
import ir.amirroid.workflowkt.environment.GithubEnvironment

interface GithubAction<C : ActionContext> {
    fun run(context: C, environment: GithubEnvironment): ActionResult
}