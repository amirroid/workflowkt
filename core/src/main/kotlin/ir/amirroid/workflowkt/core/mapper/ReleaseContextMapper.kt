package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.ReleaseContext
import ir.amirroid.workflowkt.models.Release
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class ReleaseContextMapper : ActionContextMapper<ReleaseContext> {
    override val eventName: String = GithubEventNames.RELEASE

    override fun map(values: JsonObject): ReleaseContext {
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val sender = values.requiredObject<User>(GithubEventKeys.SENDER)
        val release = values.requiredObject<Release>(GithubEventKeys.RELEASE)
        val action = values.requiredString(GithubEventKeys.ACTION)

        return ReleaseContext(
            action = action,
            release = release,
            sender = sender,
            repository = repository
        )
    }
}