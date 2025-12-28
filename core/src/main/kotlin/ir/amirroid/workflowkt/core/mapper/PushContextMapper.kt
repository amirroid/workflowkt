package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.PushContext
import ir.amirroid.workflowkt.models.Commit
import ir.amirroid.workflowkt.models.HeadCommit
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.models.common.Actor
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.extensions.findObject
import ir.amirroid.workflowkt.utils.extensions.findString
import ir.amirroid.workflowkt.utils.extensions.requiredBoolean
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class PushContextMapper : ActionContextMapper<PushContext> {
    override val eventName: String = GithubEventNames.PUSH

    override fun map(values: JsonObject): PushContext {
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val sender = values.requiredObject<User>(GithubEventKeys.SENDER)
        val pusher = values.requiredObject<Actor>(GithubEventKeys.PUSHER)

        val ref = values.requiredString(GithubEventKeys.REFERENCE)
        val baseRef = values.findString(GithubEventKeys.BASE_REF)

        val before = values.requiredString(GithubEventKeys.BEFORE)
        val after = values.requiredString(GithubEventKeys.AFTER)
        val compare = values.requiredString(GithubEventKeys.COMPARE)

        val created = values.requiredBoolean(GithubEventKeys.CREATED)
        val deleted = values.requiredBoolean(GithubEventKeys.DELETED)
        val forced = values.requiredBoolean(GithubEventKeys.FORCED)

        val headCommit = values.findObject<HeadCommit>(GithubEventKeys.HEAD_COMMIT)
        val commits = values.requiredObject<List<Commit>>(GithubEventKeys.COMMITS)

        return PushContext(
            ref = ref,
            baseRef = baseRef,
            before = before,
            after = after,
            compare = compare,
            created = created,
            deleted = deleted,
            forced = forced,
            headCommit = headCommit,
            commits = commits,
            pusher = pusher,
            sender = sender,
            repository = repository
        )
    }
}