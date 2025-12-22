package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.ActionResult
import ir.amirroid.workflowkt.GithubAction
import ir.amirroid.workflowkt.context.IssueContext

class PrintHelloWorldGithubAction : GithubAction<IssueContext> {
    override fun run(context: IssueContext): ActionResult {
        println("Hello World!")
        println("Title: ${context.title}; Issue number: ${context.issueNumber}")

        return ActionResult.Success
    }
}