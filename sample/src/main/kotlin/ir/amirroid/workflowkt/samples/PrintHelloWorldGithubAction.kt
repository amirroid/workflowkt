package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.environment.GithubEnvironment

class PrintHelloWorldGithubAction : GithubAction<IssueContext> {
    override fun run(context: IssueContext, environment: GithubEnvironment): ActionResult {
        println(environment.require("CUSTOM_PARAM"))
        println(environment.toMap())
        println(context.sender.login)

        return ActionResult.Success()
    }
}