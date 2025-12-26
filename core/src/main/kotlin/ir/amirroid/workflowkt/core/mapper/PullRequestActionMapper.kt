package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.PullRequestContext
import ir.amirroid.workflowkt.models.PullRequest
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.extensions.requiredInt
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

class PullRequestActionMapper : ActionContextMapper<PullRequestContext> {
    override val eventName: String = GithubEventNames.PULL_REQUEST

    override fun map(values: JsonObject): PullRequestContext {
        val pullRequest = values.requiredObject<PullRequest>(GithubEventKeys.PULL_REQUEST)
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val sender = values.requiredObject<User>(GithubEventKeys.SENDER)
        val number = values.requiredInt(GithubEventKeys.NUMBER)
        val after = values.requiredString(GithubEventKeys.AFTER)
        val before = values.requiredString(GithubEventKeys.BEFORE)
        val action = values.requiredString(GithubEventKeys.ACTION)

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