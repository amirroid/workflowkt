package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.models.Changes
import ir.amirroid.workflowkt.models.Issue
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.EventNames
import ir.amirroid.workflowkt.utils.JsonKeys
import ir.amirroid.workflowkt.utils.extensions.findObject
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

class IssueContextMapper : ActionContextMapper<IssueContext> {
    override val eventName: String = EventNames.ISSUES

    override fun map(values: JsonObject): IssueContext {
        val issue = values.requiredObject<Issue>(JsonKeys.ISSUE)
        val changes = values.findObject<Changes>(JsonKeys.CHANGES) ?: emptyMap()
        val repository = values.requiredObject<Repository>(JsonKeys.REPOSITORY)
        val action = values.requiredString(JsonKeys.ACTION)
        val sender = values.requiredObject<User>(JsonKeys.SENDER)

        return IssueContext(
            repository = repository,
            changes = changes,
            issue = issue,
            sender = sender,
            action = action,
        )
    }
}