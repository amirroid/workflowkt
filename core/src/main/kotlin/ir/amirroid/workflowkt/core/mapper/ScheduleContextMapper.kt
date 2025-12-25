package ir.amirroid.workflowkt.core.mapper

import ir.amirroid.workflowkt.context.ScheduleContext
import ir.amirroid.workflowkt.models.Repository
import ir.amirroid.workflowkt.utils.EventNames
import ir.amirroid.workflowkt.utils.JsonKeys
import ir.amirroid.workflowkt.utils.extensions.requiredObject
import ir.amirroid.workflowkt.utils.extensions.requiredString
import kotlinx.serialization.json.JsonObject

class ScheduleContextMapper : ActionContextMapper<ScheduleContext> {
    override val eventName: String = EventNames.SCHEDULE

    override fun map(values: JsonObject): ScheduleContext {
        val schedule = values.requiredString(JsonKeys.SCHEDULE)
        val workflow = values.requiredString(JsonKeys.WORKFLOW)
        val repository = values.requiredObject<Repository>(JsonKeys.REPOSITORY)

        return ScheduleContext(
            repository = repository,
            schedule = schedule,
            workflow = workflow
        )
    }
}