package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.models.PullRequest
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.EventNames
import ir.amirroid.workflowkt.utils.JsonKeys
import ir.amirroid.workflowkt.utils.extensions.requiredInt
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

class PullRequestActionMapper : ActionContextMapper<PullRequestContext> {
    override val eventName: String = EventNames.PULL_REQUEST

    override fun map(values: JsonObject): PullRequestContext {
        val pullRequest = values.requiredObject<PullRequest>(JsonKeys.PULL_REQUEST)
        val repository = values.requiredObject<Repository>(JsonKeys.REPOSITORY)
        val sender = values.requiredObject<User>(JsonKeys.SENDER)
        val number = values.requiredInt(JsonKeys.NUMBER)
        val after = values.requiredString(JsonKeys.AFTER)
        val before = values.requiredString(JsonKeys.BEFORE)
        val action = values.requiredString(JsonKeys.ACTION)

        return PullRequestContext(
            pullRequest = pullRequest,
            repository = repository,
            number = number,
            after = after,
            before = before,
            action = action,
            sender = sender
        )
    }
}