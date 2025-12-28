package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.ScheduleContext
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.utils.GithubEventNames
import ir.amirroid.workflowkt.utils.GithubEventKeys
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

internal class ScheduleContextMapper : ActionContextMapper<ScheduleContext> {
    override val eventName: String = GithubEventNames.SCHEDULE

    override fun map(values: JsonObject): ScheduleContext {
        val schedule = values.requiredString(GithubEventKeys.SCHEDULE)
        val workflow = values.requiredString(GithubEventKeys.WORKFLOW)
        val repository = values.requiredObject<Repository>(GithubEventKeys.REPOSITORY)

        return ScheduleContext(
            repository = repository,
            schedule = schedule,
            workflow = workflow
        )
    }
}