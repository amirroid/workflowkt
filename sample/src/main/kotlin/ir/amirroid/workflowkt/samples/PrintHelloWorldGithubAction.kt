package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.PullRequestContext

class PrintHelloWorldGithubAction : GithubAction<PullRequestContext> {
    override fun run(context: PullRequestContext): ActionResult {
        println("Hello World!")

        return ActionResult.Success
    }
}