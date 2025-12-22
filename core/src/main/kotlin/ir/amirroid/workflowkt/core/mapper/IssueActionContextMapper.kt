package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.utils.getValueAs

class IssueActionContextMapper : ActionContextMapper<IssueContext> {
    override val eventName: String
        get() = "issues"

    override fun map(values: Map<String, Any?>): IssueContext {
        return IssueContext(
            repository = values.getValueAs<String>("repository"),
            actor = values.getValueAs<String>("actor"),
            eventName = eventName,
            issueNumber = values.getValueAs<Int>("issueNumber"),
            title = values.getValueAs<String>("title"),
            body = values["body"] as? String, // nullable
            labels = values.getValueAs<List<String>>("labels", emptyList())
        )
    }
}