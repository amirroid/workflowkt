package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.utils.getValueAs
import ir.amirroid.workflowkt.utils.getValueAsNullable

class PullRequestActionContextMapper : ActionContextMapper<PullRequestContext> {
    override val eventName: String
        get() = "pull_request"

    override fun map(values: Map<String, Any?>): PullRequestContext {
        return PullRequestContext(
            repository = values.getValueAs<String>("repository"),
            actor = values.getValueAs<String>("actor"),
            eventName = eventName,
            prNumber = values.getValueAs<Int>("prNumber"),
            sourceBranch = values.getValueAs<String>("sourceBranch"),
            targetBranch = values.getValueAs<String>("targetBranch"),
            title = values.getValueAs<String>("title"),
            body = values.getValueAsNullable("body"),
            merged = values.getValueAsNullable("merged"),
            labels = values.getValueAs("labels", emptyList())
        )
    }
}