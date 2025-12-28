package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.CreateContext
import ir.amirroid.workflowkt.models.PusherType
import ir.amirroid.workflowkt.models.RefType
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.extensions.findString
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class CreateContextMapper : ActionContextMapper<CreateContext> {
    override val eventName: String = GithubEventNames.CREATE

    override fun map(values: JsonObject): CreateContext {
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)
        val description = values.findString(GithubEventKeys.DESCRIPTION)
        val refType = RefType.from(values.requiredString(GithubEventKeys.REF_TYPE))
        val pusherType = PusherType.from(values.requiredString(GithubEventKeys.PUSHER_TYPE))
        val ref = values.requiredString(GithubEventKeys.REFERENCE)
        val masterBranch = values.requiredString(GithubEventKeys.MASTER_BRANCH)


        return CreateContext(
            repository = repository,
            masterBranch = masterBranch,
            ref = ref,
            pusherType = pusherType,
            refType = refType,
            description = description
        )
    }
}