package ir.amirroid.workflowkt

import ir.amirroid.workflowkt.context.ActionContext
import ir.amirroid.workflowkt.environment.GithubEnvironment

/**
 * Represents a generic executable GitHub Action.
 *
 * Implementations of this interface can be triggered by GitHub events whose
 * data is represented by the following [ActionContext] types:
 * - [ir.amirroid.workflowkt.context.IssueContext]
 * - [ir.amirroid.workflowkt.context.ScheduleContext]
 * - [ir.amirroid.workflowkt.context.PullRequestContext]
 * - [ir.amirroid.workflowkt.context.WorkflowDispatchContext]
 * - [ir.amirroid.workflowkt.context.PushContext]
 * - [ir.amirroid.workflowkt.context.ReleaseContext]
 * - [ir.amirroid.workflowkt.context.CreateContext]
 *
 * @param C The type of [ActionContext] required by this action.
 */
interface GithubAction<C : ActionContext> {

    /**
     * Executes the action using the provided context and GitHub environment.
     *
     * @param context The action-specific context derived from the GitHub event.
     * @param environment The GitHub Actions runtime environment variables.
     * @return [ActionResult] describing the execution outcome.
     */
    fun run(context: C, environment: GithubEnvironment): ActionResult
}