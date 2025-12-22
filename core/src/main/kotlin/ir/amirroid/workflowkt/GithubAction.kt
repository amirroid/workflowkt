package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.context.ActionContext

interface GithubAction<C : ActionContext> {
    fun run(context: C): ActionResult
}