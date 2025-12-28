package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.IssueContext
import ir.amirroid.workflowkt.models.Changes
import ir.amirroid.workflowkt.models.Issue
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.extensions.findObject
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class IssueContextMapper : ActionContextMapper<IssueContext> {
    override val eventName: String = GithubEventNames.ISSUES

    override fun map(values: JsonObject): IssueContext {
        val issue = values.requiredObject<Issue>(GithubEventKeys.ISSUE)
        val changes = values.findObject<Changes>(GithubEventKeys.CHANGES) ?: emptyMap()
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val action = values.requiredString(GithubEventKeys.ACTION)
        val sender = values.requiredObject<User>(GithubEventKeys.SENDER)

        return IssueContext(
            repository = repository,
            changes = changes,
            issue = issue,
            sender = sender,
            action = action,
        )
    }
}