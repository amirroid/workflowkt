package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.WorkflowDispatchContext
import ir.amirroid.workflowkt.context.WorkflowDispatchInputs
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.extensions.findObject
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class WorkflowDispatchContextMapper : ActionContextMapper<WorkflowDispatchContext> {
    override val eventName: String = GithubEventNames.WORKFLOW_DISPATCH

    override fun map(values: JsonObject): WorkflowDispatchContext {
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val sender = values.requiredObject<User>(GithubEventKeys.SENDER)
        val inputs = values.findObject<WorkflowDispatchInputs>(GithubEventKeys.INPUTS)
        val workflow = values.requiredString(GithubEventKeys.WORKFLOW)
        val reference = values.requiredString(GithubEventKeys.REFERENCE)

        return WorkflowDispatchContext(
            inputs = inputs,
            ref = reference,
            sender = sender,
            repository = repository,
            workflow = workflow
        )
    }
}